extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.youclient.extension"
}

dependencies {
    // The setting classes are in the app already, added by the extension of Morphe Patches.
    compileOnly(libs.morphe.extensions.library)
}
