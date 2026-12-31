// The code that the patches add to the app. Built to extensions/extension.mpe.

extension {
    name = "extensions/extension.mpe"
}

dependencies {
    // Only used by the compiler, for annotations such as @Nullable.
    compileOnly(libs.annotation)

}

android {
    namespace = "app.thai.extension"
}
