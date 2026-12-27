package app.morphe.patches.gamechanger.misc.premium;

import app.morphe.patcher.Patcher;
import app.morphe.patcher.PatcherConfig;
import app.morphe.patcher.dex.NoOpDexVerifier;
import app.morphe.patcher.patch.PatchResult;
import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.MultiDexContainer;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlinx.coroutines.flow.Flow;
import kotlinx.coroutines.flow.FlowKt;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import org.junit.Assume;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Verifies that getter replacement uses the field load, not instruction zero or register zero.
 * The synthetic DEX uses the fixture APK's binary Android resources; set GAMECHANGER_APK to run it.
 */
public final class GetterSemanticRegressionTest {
    private static final String USER = "Lcom/gc/androdyssey/models/LoggedInUser;";
    private static final String LEVEL = "Lcom/gc/androdyssey/models/UserAccessLevel;";

    @Test
    public void replacesShiftedFieldLoadAndPreservesItsRegister() throws Exception {
        String fixturePath = System.getenv("GAMECHANGER_APK");
        Assume.assumeTrue("GameChanger APK fixture is required", fixturePath != null && new File(fixturePath).isFile());
        File fixture = new File(fixturePath);
        File temp = Files.createTempDirectory("getter-semantic-test").toFile();
        try {
            File input = createSyntheticApk(temp, fixture);
            File patched = applyTestPatch(input, temp);
            try {
                MultiDexContainer<?> container = DexFileFactory.loadDexContainer(
                    patched, Opcodes.getDefault()
                );
                Method getter = findGetter(container);
                List<Instruction> instructions = instructions(getter);

                assertEquals(3, instructions.size());
                assertEquals(Opcode.NOP, instructions.get(0).getOpcode());
                assertEquals(Opcode.SGET_OBJECT, instructions.get(1).getOpcode());
                assertEquals(1, ((OneRegisterInstruction) instructions.get(1)).getRegisterA());
                FieldReference constant = (FieldReference) ((ReferenceInstruction) instructions.get(1)).getReference();
                assertEquals(LEVEL, constant.getDefiningClass());
                assertEquals("PREMIUM", constant.getName());
                assertEquals(LEVEL, constant.getType());
                assertEquals(Opcode.RETURN_OBJECT, instructions.get(2).getOpcode());
                assertEquals(1, ((OneRegisterInstruction) instructions.get(2)).getRegisterA());
            } finally {
                patched.delete();
            }
        } finally {
            deleteTree(temp);
        }
    }

    private static File createSyntheticApk(File temp, File fixture) throws IOException {
        File smali = new File(temp, "smali");
        File userDir = new File(smali, "com/gc/androdyssey/models");
        assertTrue(userDir.mkdirs());
        Files.writeString(
            new File(userDir, "LoggedInUser.smali").toPath(),
            ".class public final " + USER + "\n" +
                ".super Ljava/lang/Object;\n\n" +
                ".field private final accessLevel:" + LEVEL + "\n\n" +
                ".method public constructor <init>()V\n" +
                "    .registers 1\n" +
                "    invoke-direct {p0}, Ljava/lang/Object;-><init>()V\n" +
                "    return-void\n" +
                ".end method\n\n" +
                ".method public final getAccessLevel()" + LEVEL + "\n" +
                "    .registers 3\n" +
                "    nop\n" +
                "    iget-object v1, p0, " + USER + "->accessLevel:" + LEVEL + "\n" +
                "    return-object v1\n" +
                ".end method\n"
        );
        Files.writeString(
            new File(userDir, "UserAccessLevel.smali").toPath(),
            ".class public final " + LEVEL + "\n" +
                ".super Ljava/lang/Object;\n" +
                ".field public static final PREMIUM:" + LEVEL + "\n"
        );
        File dex = new File(temp, "classes.dex");
        try {
            Class.forName("com.android.tools.smali.smali.Main")
                .getMethod("main", String[].class)
                .invoke(null, (Object) new String[]{
                    "assemble", "-o", dex.getAbsolutePath(), smali.getAbsolutePath()
                });
        } catch (ReflectiveOperationException e) {
            throw new IOException("Could not assemble synthetic DEX", e);
        }
        assertTrue(dex.isFile());

        File apk = new File(temp, "input.apk");
        try (ZipFile source = new ZipFile(fixture);
             ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(apk.toPath()))) {
            java.util.Enumeration<? extends ZipEntry> entries = source.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                String name = entry.getName();
                if (name.startsWith("classes") && name.endsWith(".dex")) continue;
                zip.putNextEntry(new ZipEntry(name));
                try (java.io.InputStream input = source.getInputStream(entry)) {
                    input.transferTo(zip);
                }
                zip.closeEntry();
            }
            zip.putNextEntry(new ZipEntry("classes.dex"));
            zip.write(Files.readAllBytes(dex.toPath()));
            zip.closeEntry();
        }
        return apk;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static File applyTestPatch(File input, File temp) throws Exception {
        File output = File.createTempFile("getter-semantic-patched-", ".apk");
        assertTrue(output.delete());
        File work = Files.createTempDirectory("getter-semantic-work").toFile();
        try {
            PatcherConfig config = new PatcherConfig(
                input,
                work,
                Collections.emptySet(),
                NoOpDexVerifier.INSTANCE,
                new File(work, "workspace"),
                null,
                true,
                null,
                Collections.emptyMap()
            );
            try (Patcher patcher = new Patcher(config)) {
                patcher.plusAssign(Collections.singleton(GetterSemanticTestPatchKt.getGetterSemanticTestPatch()));
                Flow<PatchResult> flow = patcher.invoke(p -> Unit.INSTANCE);
                List<PatchResult> results = new ArrayList<>();
                ResultContinuation continuation = new ResultContinuation();
                FlowKt.toList((Flow) flow, (List) results, (Continuation) continuation);
                if (continuation.failure != null) {
                    throw new AssertionError("Patch flow failed", continuation.failure);
                }
                if (continuation.result != null) {
                    results.clear();
                    results.addAll((List<PatchResult>) continuation.result);
                }
                assertEquals(1, results.size());
                assertNull(results.get(0).getException());
                patcher.writeApk(output);
            }
            return output;
        } finally {
            deleteTree(work);
        }
    }

    private static Method findGetter(MultiDexContainer<?> container) throws IOException {
        for (String entryName : container.getDexEntryNames()) {
            for (ClassDef classDef : container.getEntry(entryName).getDexFile().getClasses()) {
                if (!classDef.getType().equals(USER)) continue;
                for (Method method : classDef.getMethods()) {
                    if (method.getName().equals("getAccessLevel")) return method;
                }
            }
        }
        throw new AssertionError("Missing synthetic getter");
    }

    private static List<Instruction> instructions(Method method) {
        List<Instruction> result = new ArrayList<>();
        for (Instruction instruction : method.getImplementation().getInstructions()) {
            result.add(instruction);
        }
        return result;
    }

    private static void deleteTree(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) deleteTree(child);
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
