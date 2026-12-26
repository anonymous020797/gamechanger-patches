package app.morphe.patches.gamechanger.misc.premium;

import app.morphe.patcher.Patcher;
import app.morphe.patcher.PatcherConfig;
import app.morphe.patcher.dex.NoOpDexVerifier;
import app.morphe.patcher.patch.Patch;
import app.morphe.patcher.patch.PatchResult;
import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.MultiDexContainer;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlinx.coroutines.flow.Flow;
import kotlinx.coroutines.flow.FlowKt;
import org.junit.Assume;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Application-level regression tests for the GameChanger God mode patch.
 *
 * <p>Set {@code GAMECHANGER_APK} to the extracted GameChanger 2026.49.0.0 APK to run them.
 * Without that fixture the tests are skipped, so ordinary patch builds remain self-contained.
 */
public final class GodModePatchRegressionTest {
    private static final String ACCESS_WALL_STATE =
        "Lcom/gc/androdyssey/ui/accesswall/AccessWallState;";
    private static final String USER_ACCESS_LEVEL =
        "Lcom/gc/androdyssey/models/UserAccessLevel;";
    private static final String STAT_ACCESS_LEVEL =
        "Lcom/gc/androdyssey/models/StatAccessLevel;";

    private static final String[][] STAFF_METHODS = {
        {"Lcom/gc/androdyssey/models/TeamAssociation;", "isStaff", "0"},
        {"Lcom/gc/androdyssey/data/models/CoregistryUser;", "getHasStaffAccess", "0"},
        {"Lcom/gc/androdyssey/models/TeamMemberKt;", "isStaff", "1"},
        {"Lcom/gc/androdyssey/ui/video/eventVideoTab/EventVideoTabComposeFragment;", "isStaff", "0"},
        {"Lcom/gc/androdyssey/ui/video/teamVideoTab/TeamVideoTabComposeFragment;", "isStaff", "0"},
    };

    @Test
    public void wallStateConstructorOverridesPreserveFieldWrites() throws Exception {
        File input = fixture();
        MultiDexContainer<?> original = DexFileFactory.loadDexContainer(input, Opcodes.getDefault());
        File output = applyPatch(input, null, null);
        try {
            MultiDexContainer<?> container = DexFileFactory.loadDexContainer(output, Opcodes.getDefault());
            Method constructor = findMethod(container, ACCESS_WALL_STATE, "<init>", 8);
            List<Instruction> instructions = instructions(constructor);

            assertFieldWrite(
                instructions, "b", USER_ACCESS_LEVEL,
                USER_ACCESS_LEVEL, "PREMIUM", Opcode.SGET_OBJECT, Opcode.IPUT_OBJECT
            );
            assertFieldWrite(
                instructions, "c", "Z",
                null, null, Opcode.CONST_4, Opcode.IPUT_BOOLEAN
            );
            assertFieldWrite(
                instructions, "e", STAT_ACCESS_LEVEL,
                STAT_ACCESS_LEVEL, "CONFIRMED_FULL", Opcode.SGET_OBJECT, Opcode.IPUT_OBJECT
            );

            // Semantic video-gate fingerprints must still find and override both gates.
            assertEarlyReturn(findMethod(container, "Lag/P1;", "c", 3), 1);
            assertEarlyReturn(findMethod(container, "LJg/p;", "a", 5), 1);

            // Ltc/H is intentionally untouched. With teamMemberFlag=true, all four methods
            // return true through their existing branches; no early-return patch is required.
            for (String methodName : new String[]{"a", "b", "c", "d"}) {
                int parameterCount = methodName.equals("a") ? 1 : 2;
                assertSameInstructions(
                    findMethod(original, "Ltc/H;", methodName, parameterCount),
                    findMethod(container, "Ltc/H;", methodName, parameterCount)
                );
            }
        } finally {
            output.delete();
        }
    }

    @Test
    public void staffAndNonFanOptionsAreIndependent() throws Exception {
        File input = fixture();
        MultiDexContainer<?> original = DexFileFactory.loadDexContainer(input, Opcodes.getDefault());

        File staffOff = applyPatch(input, false, true);
        try {
            MultiDexContainer<?> patched = DexFileFactory.loadDexContainer(staffOff, Opcodes.getDefault());
            for (String[] target : STAFF_METHODS) {
                assertSameInstructions(
                    findMethod(original, target[0], target[1], Integer.parseInt(target[2])),
                    findMethod(patched, target[0], target[1], Integer.parseInt(target[2]))
                );
            }
            assertEarlyReturn(
                findMethod(patched, "Lcom/gc/androdyssey/models/TeamAssociation;", "isFan", 0),
                0
            );
        } finally {
            staffOff.delete();
        }

        File nonFanOff = applyPatch(input, true, false);
        try {
            MultiDexContainer<?> patched = DexFileFactory.loadDexContainer(nonFanOff, Opcodes.getDefault());
            for (String[] target : STAFF_METHODS) {
                assertEarlyReturn(
                    findMethod(patched, target[0], target[1], Integer.parseInt(target[2])),
                    1
                );
            }
            assertSameInstructions(
                findMethod(original, "Lcom/gc/androdyssey/models/TeamAssociation;", "isFan", 0),
                findMethod(patched, "Lcom/gc/androdyssey/models/TeamAssociation;", "isFan", 0)
            );
        } finally {
            nonFanOff.delete();
        }
    }

    private static File fixture() {
        String path = System.getenv("GAMECHANGER_APK");
        Assume.assumeTrue(path != null && new File(path).isFile());
        return new File(path);
    }

    private static File applyPatch(File input, Boolean forceStaff, Boolean forceNonFan) throws Exception {
        File output = File.createTempFile("god-mode-regression-", ".apk");
        assertTrue(output.delete());
        File temp = Files.createTempDirectory("god-mode-regression-").toFile();
        try {
            PatcherConfig config = new PatcherConfig(
                input,
                temp,
                Collections.emptySet(),
                NoOpDexVerifier.INSTANCE,
                new File(temp, "workspace"),
                null,
                true,
                null,
                Collections.emptyMap()
            );
            try (Patcher patcher = new Patcher(config)) {
                Patch patch = GodModePatchKt.getGodModePatch();
                if (forceStaff != null) {
                    patch.getOptions().set("forceStaff", forceStaff);
                }
                if (forceNonFan != null) {
                    patch.getOptions().set("forceNonFan", forceNonFan);
                }
                patcher.plusAssign(Collections.singleton(patch));
                Flow<PatchResult> flow = patcher.invoke(p -> Unit.INSTANCE);
                List<PatchResult> results = new ArrayList<>();
                ResultContinuation continuation = new ResultContinuation();
                @SuppressWarnings({"rawtypes", "unchecked"})
                Object ignored = FlowKt.toList((Flow) flow, (List) results, (Continuation) continuation);
                if (continuation.failure != null) {
                    throw new AssertionError("Patch flow failed", continuation.failure);
                }
                if (continuation.result != null) {
                    @SuppressWarnings("unchecked")
                    List<PatchResult> completed = (List<PatchResult>) continuation.result;
                    results.clear();
                    results.addAll(completed);
                }
                assertEquals(1, results.size());
                assertNull(results.get(0).getException());
                patcher.writeApk(output);
            }
            return output;
        } finally {
            deleteTree(temp);
        }
    }

    private static Method findMethod(
        MultiDexContainer<?> container, String className, String methodName, int parameterCount
    ) throws IOException {
        for (String entryName : container.getDexEntryNames()) {
            for (ClassDef classDef : container.getEntry(entryName).getDexFile().getClasses()) {
                if (!classDef.getType().equals(className)) {
                    continue;
                }
                for (Method method : classDef.getMethods()) {
                    if (method.getName().equals(methodName)
                        && method.getParameterTypes().size() == parameterCount) {
                        return method;
                    }
                }
            }
        }
        throw new AssertionError("Missing method " + className + "->" + methodName);
    }

    private static List<Instruction> instructions(Method method) {
        List<Instruction> result = new ArrayList<>();
        for (Instruction instruction : method.getImplementation().getInstructions()) {
            result.add(instruction);
        }
        return result;
    }

    private static void assertFieldWrite(
        List<Instruction> instructions,
        String fieldName,
        String fieldType,
        String enumClass,
        String enumConstant,
        Opcode loadOpcode,
        Opcode storeOpcode
    ) {
        int writes = 0;
        for (int i = 1; i < instructions.size(); i++) {
            Instruction store = instructions.get(i);
            FieldReference storeField = fieldReference(store);
            if (store.getOpcode() != storeOpcode || storeField == null
                || !storeField.getName().equals(fieldName)
                || !storeField.getType().equals(fieldType)) {
                continue;
            }
            writes++;
            Instruction load = instructions.get(i - 1);
            assertEquals("field write must be preceded by its value load", loadOpcode, load.getOpcode());
            if (loadOpcode == Opcode.CONST_4) {
                assertTrue(load instanceof NarrowLiteralInstruction);
                assertEquals(1, ((NarrowLiteralInstruction) load).getNarrowLiteral());
            } else {
                FieldReference loadField = fieldReference(load);
                assertNotNull(loadField);
                assertEquals(enumClass, loadField.getDefiningClass());
                assertEquals(enumConstant, loadField.getName());
                assertEquals(fieldType, loadField.getType());
            }
        }
        assertEquals("expected exactly one constructor write for " + fieldName, 1, writes);
    }

    private static void assertEarlyReturn(Method method, int expected) {
        List<Instruction> instructions = instructions(method);
        assertTrue(instructions.size() >= 2);
        assertEquals(Opcode.CONST_4, instructions.get(0).getOpcode());
        assertTrue(instructions.get(0) instanceof NarrowLiteralInstruction);
        assertEquals(expected, ((NarrowLiteralInstruction) instructions.get(0)).getNarrowLiteral());
        assertEquals(Opcode.RETURN, instructions.get(1).getOpcode());
    }

    private static void assertSameInstructions(Method expected, Method actual) {
        List<Instruction> expectedInstructions = instructions(expected);
        List<Instruction> actualInstructions = instructions(actual);
        assertEquals(expectedInstructions.size(), actualInstructions.size());
        for (int i = 0; i < expectedInstructions.size(); i++) {
            assertEquals(
                "instruction " + i + " changed in " + expected.getDefiningClass() + "->" + expected.getName(),
                instructionSignature(expectedInstructions.get(i)),
                instructionSignature(actualInstructions.get(i))
            );
        }
    }

    private static String instructionSignature(Instruction instruction) {
        StringBuilder result = new StringBuilder()
            .append(instruction.getOpcode())
            .append('/')
            .append(instruction.getCodeUnits());
        if (instruction instanceof OneRegisterInstruction) {
            result.append("/a").append(((OneRegisterInstruction) instruction).getRegisterA());
        }
        if (instruction instanceof TwoRegisterInstruction) {
            result.append("/b").append(((TwoRegisterInstruction) instruction).getRegisterB());
        }
        if (instruction instanceof NarrowLiteralInstruction) {
            result.append("/literal").append(((NarrowLiteralInstruction) instruction).getNarrowLiteral());
        } else if (instruction instanceof WideLiteralInstruction) {
            result.append("/literal").append(((WideLiteralInstruction) instruction).getWideLiteral());
        }
        if (instruction instanceof ReferenceInstruction) {
            Object reference = ((ReferenceInstruction) instruction).getReference();
            if (reference instanceof FieldReference) {
                FieldReference field = (FieldReference) reference;
                result.append("/field").append(field.getDefiningClass()).append("->")
                    .append(field.getName()).append(':').append(field.getType());
            } else if (reference instanceof MethodReference) {
                MethodReference method = (MethodReference) reference;
                result.append("/method").append(method.getDefiningClass()).append("->")
                    .append(method.getName()).append(method.getParameterTypes())
                    .append(':').append(method.getReturnType());
            }
        }
        return result.toString();
    }

    private static FieldReference fieldReference(Instruction instruction) {
        if (instruction instanceof ReferenceInstruction
            && ((ReferenceInstruction) instruction).getReference() instanceof FieldReference) {
            return (FieldReference) ((ReferenceInstruction) instruction).getReference();
        }
        return null;
    }

    private static void deleteTree(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteTree(child);
                }
            }
        }
        file.delete();
    }

    private static final class ResultContinuation implements Continuation<List<PatchResult>> {
        private Object result;
        private Throwable failure;

        @Override
        public CoroutineContext getContext() {
            return EmptyCoroutineContext.INSTANCE;
        }

        @Override
        public void resumeWith(Object value) {
            if (value instanceof Throwable) {
                failure = (Throwable) value;
            } else {
                result = value;
            }
        }
    }
}
