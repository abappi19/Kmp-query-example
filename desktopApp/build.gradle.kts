import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(project(":shared"))

    implementation(libs.compose.ui)
    implementation(libs.kotlinx.coroutinesSwing)

    implementation(libs.compose.uiToolingPreview)
}

compose.desktop {
    application {
        mainClass = "com.github.abappi19.kmp_query_example.MainKt"

        nativeDistributions {
            // Each OS builds its own formats: a .dmg on macOS, an .msi on Windows, a .deb on Linux.
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "KMP Query"
            // Set from the release tag in CI (-PappVersion=1.2.3), see .github/workflows/release.yml.
            packageVersion = providers.gradleProperty("appVersion").getOrElse("1.0.0")
            description = "kmp-query showcase on the dummyjson API"
            vendor = "abappi19"

            macOS { bundleID = "com.github.abappi19.kmp_query_example" }
            // Lets a newer .msi upgrade an installed one instead of installing side by side.
            windows {
                upgradeUuid = "6f1d2c3e-8b7a-4f5e-9c1d-2a3b4c5d6e7f"
                menu = true
                shortcut = true
            }
            linux { packageName = "kmp-query-example" }
        }
    }
}
