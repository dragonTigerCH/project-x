description = "User Service - 사용자 관리 및 팔로우 시스템"

dependencies {
    // Spring Boot Starters
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-actuator")

    // Metrics & Monitoring
    implementation("io.micrometer:micrometer-registry-prometheus")

    // MySQL
    runtimeOnly("com.mysql:mysql-connector-j")

    // Development
    developmentOnly("org.springframework.boot:spring-boot-devtools")

    // Test - H2 for testing
    testRuntimeOnly("com.h2database:h2")
}
