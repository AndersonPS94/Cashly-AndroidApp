plugins {
    id("cashly.android.library")
    id("cashly.android.compose")
}

android {
    namespace = "com.andersonps.cashly.core"
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.window.size)
    api(libs.timber)
}
