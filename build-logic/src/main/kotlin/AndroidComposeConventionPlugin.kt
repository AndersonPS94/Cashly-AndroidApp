import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.dependencies

class AndroidComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

            extensions.findByType(ApplicationExtension::class.java)?.apply {
                buildFeatures.compose = true
            }
            extensions.findByType(LibraryExtension::class.java)?.apply {
                buildFeatures.compose = true
            }

            val libs = extensions.findByType(VersionCatalogsExtension::class.java)?.named("libs")
            if (libs != null) {
                val bom = libs.findLibrary("androidx-compose-bom")
                if (bom.isPresent) {
                    dependencies {
                        add("implementation", platform(bom.get()))
                    }
                }
            }
        }
    }
}
