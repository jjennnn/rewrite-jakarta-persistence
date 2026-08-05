# rewrite-jakarta-persistence

Automated migration recipes for upgrading from Jakarta Persistence 3.2 to JPA 4.0, built with [OpenRewrite](https://docs.openrewrite.org).

[![ci](https://github.com/jjennnn/rewrite-jakarta-persistence/actions/workflows/ci.yml/badge.svg)](https://github.com/jjennnn/rewrite-jakarta-persistence/actions/workflows/ci.yml)

## Recipes

| Recipe | Description |
|--------|-------------|
| `org.hibernate.openrewrite.MigrateJpa3To4` | Composite recipe — runs all three migrations below |
| `org.hibernate.openrewrite.MigrateNamedQueryToStatement` | Renames DML `@NamedQuery`/`@NamedNativeQuery` to `@NamedStatement`/`@NamedNativeStatement` |
| `org.hibernate.openrewrite.UpdatePersistenceXmlVersion` | Updates `persistence.xml` version and schema from 3.x to 4.0 |
| `org.hibernate.openrewrite.MigrateEntityManagerGetDelegate` | Replaces `em.getDelegate()` with `em.unwrap(Object.class)` |

## How to use

Add the OpenRewrite plugin and this library as a dependency to your project, then activate the recipe.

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

## License

Apache License 2.0 — see [LICENSE](LICENSE).
