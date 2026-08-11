plugins {
    id("cashly.android.library")
    id("cashly.android.compose")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.andersonps.cashly.domain"
}

dependencies {
    implementation(project(":core"))
    implementation(libs.androidx.compose.runtime)
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.serialization.json)
    

    implementation(libs.kotlinx.coroutines.test)
    

    implementation(libs.hilt.android)
}
