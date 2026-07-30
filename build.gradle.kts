plugins {
    id("org.openrewrite.build.recipe-library-base") version "latest.release"
    id("org.openrewrite.build.recipe-repositories") version "latest.release"
}

group = "org.hibernate.orm"
description = "OpenRewrite recipes for migrating from JPA 3.2 to JPA 4.0."

recipeDependencies {
    parserClasspath("jakarta.persistence:jakarta.persistence-api:3.2.0")
}

dependencies {
    implementation(platform("org.openrewrite.recipe:rewrite-recipe-bom:latest.release"))

    implementation("org.openrewrite:rewrite-java")
    implementation("org.openrewrite:rewrite-xml")

    // Test harness — RewriteTest, java(), xml() helpers
    testImplementation("org.openrewrite:rewrite-test")

    // JPA API on the test classpath so:
    // 1. LstScratch.java and test snippets using jakarta.persistence.* compile
    // 2. OpenRewrite can type-resolve jakarta.persistence.* in before/after snippets
    testImplementation("jakarta.persistence:jakarta.persistence-api:3.2.0")

    // Java 21 parser support for test snippets
    testRuntimeOnly("org.openrewrite:rewrite-java-21")

    // Logging during test runs
    runtimeOnly("ch.qos.logback:logback-classic:1.5.+")
}

// The recipe-library-base plugin hard-codes --release 8 for compileJava.
// Override it to allow Java 17 language features (e.g. pattern matching in instanceof).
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
