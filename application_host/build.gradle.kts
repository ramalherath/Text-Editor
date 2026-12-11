plugins {
    application
    antlr
    id("java_conventions")
    id("org.openjfx.javafxplugin") version "0.1.0"
}

dependencies {
    implementation(project(":application_api"))
    antlr("org.antlr:antlr4:4.13.2")
    implementation("org.antlr:antlr4-runtime:4.13.2")
    implementation(project(":date_plugin"))
    implementation(project(":find_plugin"))
    implementation("org.graalvm.polyglot:polyglot:25.1.3")
    implementation("org.graalvm.polyglot:js:25.1.3")
}

javafx {
    version = "21.0.6"
    modules("javafx.controls")
}

application {
    mainClass = "editor.Main"
}