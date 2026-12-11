plugins {
    pmd
    java
}

tasks.named("check") {
    dependsOn(
        subprojects.map{"${it.path}:check"}
    )
}