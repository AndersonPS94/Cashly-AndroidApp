import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.dependencies

class AndroidHiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.google.dagger.hilt.android")
                apply("com.google.devtools.ksp")
            }

            val libs = extensions.findByType(VersionCatalogsExtension::class.java)?.named("libs")
            if (libs != null) {
                dependencies {
                    val hiltAndroid = libs.findLibrary("hilt-android")
                    val hiltCompiler = libs.findLibrary("hilt-compiler")
                    if (hiltAndroid.isPresent) {
                        add("implementation", hiltAndroid.get())
                    }
                    if (hiltCompiler.isPresent) {
                        add("ksp", hiltCompiler.get())
                    }
                }
            }
        }
    }
}
