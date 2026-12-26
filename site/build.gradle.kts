plugins {
    kotlin("multiplatform") version "2.4.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21"
    id("org.jetbrains.compose") version "1.13.0"
}

kotlin {
    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "ironkey.js"
            }
        }
        binaries.executable()
    }
    sourceSets {
        commonMain.dependencies {
            implementation("org.jetbrains.compose.components:components-resources:1.13.0")
        }
        wasmJsMain {
            resources.srcDir("public")
            dependencies {
                implementation("org.jetbrains.compose.material3:material3:1.13.0")
                implementation("org.jetbrains.compose.ui:ui:1.13.0")
                implementation("org.jetbrains.compose.foundation:foundation:1.13.0")
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
            }
        }
    }
}

// Reuse the actual Android vectors, Google Sans Flex variable font and README captures without committing copies.
val sharedArtwork = tasks.register<Sync>("sharedArtwork") {
    into(layout.buildDirectory.dir("sharedArtwork"))
    from("src/commonMain/composeResources")
    from("../androidApp/src/main/res/font") {
        include("google_sans_flex.ttf")
        into("font")
    }
    from("../androidApp/src/main/res/drawable") {
        include(listOf(
            "ironkey_mark", "shield", "shield_outline", "settings", "settings_outline",
            "search", "add", "close", "check", "content_copy", "lock", "wifi_off",
            "fingerprint", "download", "qr_code_scanner", "backup", "palette", "key",
            "timer", "visibility", "visibility_off", "push_pin", "no_photography",
            "import_export", "update", "contrast", "info", "license", "support_agent",
            "refresh", "sort",
        ).map { "ic_$it.xml" })
        filter { line ->
            line.replace("@android:color/white", "#FFFFFF")
                .replace("@color/splash_foreground", "#FFFFFF")
        }
        into("drawable")
    }
    from("../docs/screenshots") {
        include("*-expressive.webp")
        rename { it.replace('-', '_') }
        into("drawable")
    }
    from("../docs/screenshots") {
        include("hero.webp")
        rename { "hero_banner.webp" }
        into("drawable")
    }
}

compose.resources {
    packageOfResClass = "ironkey.resources"
    customDirectory("commonMain", layout.dir(sharedArtwork.map { it.destinationDir }))
}

tasks.named<ProcessResources>("wasmJsProcessResources") {
    from("../docs/licenses") { include("GoogleSansFlex-*") }
    from("../docs/screenshots/hero.webp")
}
