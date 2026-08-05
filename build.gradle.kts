plugins {
    id("org.openrewrite.build.recipe-library-base") version "latest.release"
    id("org.openrewrite.build.recipe-repositories") version "latest.release"
}

group = "org.hibernate.orm"
description = "OpenRewrite recipes for Jakarta Persistence migrations."

recipeDependencies {
    parserClasspath("jakarta.persistence:jakarta.persistence-api:3.2.0")
}

dependencies {
    implementation(platform("org.openrewrite.recipe:rewrite-recipe-bom:latest.release"))

    implementation("org.openrewrite:rewrite-java")
    implementation("org.openrewrite:rewrite-xml")

    testImplementation("org.openrewrite:rewrite-test")

    testImplementation("jakarta.persistence:jakarta.persistence-api:3.2.0")

    testRuntimeOnly("org.openrewrite:rewrite-java-21")

    runtimeOnly("ch.qos.logback:logback-classic:1.5.+")
}
afterEvaluate {
    tasks.named<JavaCompile>("compileJava") {
        options.release.set(17)
    }
    tasks.named<JavaCompile>("compileTestJava") {
        options.release.set(17)
    }
}

tasks.withType<JavaCompile> {
    options.compilerArgs.add("-Arewrite.javaParserClasspathFrom=resources")
}
