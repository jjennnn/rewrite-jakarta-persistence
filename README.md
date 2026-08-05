<p align="center">
  <a href="https://docs.openrewrite.org">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="https://github.com/openrewrite/rewrite/raw/main/doc/logo-oss-dark.svg">
      <source media="(prefers-color-scheme: light)" srcset="https://github.com/openrewrite/rewrite/raw/main/doc/logo-oss-light.svg">
      <img alt="OpenRewrite Logo" src="https://github.com/openrewrite/rewrite/raw/main/doc/logo-oss-light.svg" width='600px'>
    </picture>
  </a>
</p>

<div align="center">
  <h1>rewrite-jakarta-persistence</h1>
</div>

<div align="center">

[![ci](https://github.com/jjennnn/rewrite-jakarta-persistence/actions/workflows/ci.yml/badge.svg)](https://github.com/jjennnn/rewrite-jakarta-persistence/actions/workflows/ci.yml)
[![Contributing Guide](https://img.shields.io/badge/Contributing-Guide-informational)](https://github.com/openrewrite/.github/blob/main/CONTRIBUTING.md)

</div>

## What is this?

This project implements an [OpenRewrite](https://github.com/openrewrite/rewrite) module with recipes for migrating from Jakarta Persistence 3.2 to JPA 4.0 (Jakarta EE 12).

## Recipes

| Recipe | Description |
|--------|-------------|
| `org.hibernate.openrewrite.MigrateJpa3To4` | Composite recipe — runs all three migrations below |
| `org.hibernate.openrewrite.MigrateNamedQueryToStatement` | Renames DML `@NamedQuery`/`@NamedNativeQuery` to `@NamedStatement`/`@NamedNativeStatement` |
| `org.hibernate.openrewrite.UpdatePersistenceXmlVersion` | Updates `persistence.xml` version and schema from 3.x to 4.0 |
| `org.hibernate.openrewrite.MigrateEntityManagerGetDelegate` | Replaces `em.getDelegate()` with `em.unwrap(Object.class)` |

## How to use?

### Gradle

```kotlin
plugins {
    id("org.openrewrite.rewrite") version "latest.release"
}

rewrite {
    activeRecipe("org.hibernate.openrewrite.MigrateJpa3To4")
}

dependencies {
    rewrite("org.hibernate.orm:rewrite-jakarta-persistence:latest.release")
}
```

```bash
./gradlew rewriteRun
```

### Maven

```xml
<plugin>
  <groupId>org.openrewrite.maven</groupId>
  <artifactId>rewrite-maven-plugin</artifactId>
  <version>LATEST</version>
  <configuration>
    <activeRecipes>
      <recipe>org.hibernate.openrewrite.MigrateJpa3To4</recipe>
    </activeRecipes>
  </configuration>
  <dependencies>
    <dependency>
      <groupId>org.hibernate.orm</groupId>
      <artifactId>rewrite-jakarta-persistence</artifactId>
      <version>LATEST</version>
    </dependency>
  </dependencies>
</plugin>
```

```bash
mvn rewrite:run
```

## Known limitations

- **Dynamic query strings** — if the `query` attribute of `@NamedQuery` is a constant reference rather than an inline string literal, the recipe cannot inspect the query text and will leave the annotation unchanged.
- **`unwrap` return type** — `em.unwrap(Object.class)` preserves the untyped `Object` return of `getDelegate()`. If you need a provider-specific type (e.g. `Session`), update the argument manually after migration.

## Contributing

We appreciate all types of contributions. See the [contributing guide](https://github.com/openrewrite/.github/blob/main/CONTRIBUTING.md) for detailed instructions on how to get started.

## License

Apache License 2.0 — see [LICENSE](LICENSE).
