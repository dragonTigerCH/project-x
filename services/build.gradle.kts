// Services parent project
// Spring Boot plugin을 비활성화 (실제 애플리케이션이 아님)

tasks.named("bootJar") {
    enabled = false
}

tasks.named("jar") {
    enabled = true
}
