import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.jvm.toolchain.JavaLanguageVersion

plugins {
    java
    pmd
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

pmd {
    toolVersion = "7.26.0"
    ruleSets = emptyList()
    ruleSetFiles = files(rootProject.file("saed-pmd-rules.xml"))
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(21)
}