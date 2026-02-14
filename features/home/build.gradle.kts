plugins {
    id("com.okx.buildlogic.feature")
}

android {
    namespace = "com.aidaole.okx.home"
}

dependencies {
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
