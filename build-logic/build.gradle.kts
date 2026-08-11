plugins {
    `kotlin-dsl`
}

group = "com.andersonps.cashly.buildlogic"

dependencies {
    add("compileOnly", libs.android.gradlePlugin)
    add("compileOnly", libs.kotlin.gradlePlugin)
    add("compileOnly", libs.hilt.android.gradle.plugin)
    add("compileOnly", libs.ksp.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "cashly.android.application"
            implementationClass = "AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "cashly.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidCompose") {
            id = "cashly.android.compose"
            implementationClass = "AndroidComposeConventionPlugin"
        }
        register("androidHilt") {
            id = "cashly.android.hilt"
            implementationClass = "AndroidHiltConventionPlugin"
        }
    }
}
