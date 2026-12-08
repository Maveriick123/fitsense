// Capa de dominio: librería Java pura, sin Android ni dependencias externas.
plugins {
    `java-library`
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

// Tests de unidad: JUnit 4, Truth para los assertThat y Mockito para simular los puertos
dependencies {
    testImplementation(libs.junit)
    testImplementation(libs.truth)
    testImplementation(libs.mockito.core)
}
