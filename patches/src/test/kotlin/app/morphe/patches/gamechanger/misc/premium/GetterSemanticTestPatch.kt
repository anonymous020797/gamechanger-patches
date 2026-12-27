package app.morphe.patches.gamechanger.misc.premium

import app.morphe.patcher.patch.patch

/** Test-only patch used to exercise the production getter replacement helper. */
val getterSemanticTestPatch = patch(name = "Getter semantic test") {
    execute {
        replaceFieldLoadWithConstant(
            LoggedInUserGetAccessLevelFingerprint,
            "Lcom/gc/androdyssey/models/LoggedInUser;",
            "Lcom/gc/androdyssey/models/UserAccessLevel;",
            "Lcom/gc/androdyssey/models/UserAccessLevel;",
            "PREMIUM",
            "Lcom/gc/androdyssey/models/UserAccessLevel;",
        )
    }
}
