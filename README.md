# rewrite-jakarta-persistence

[OpenRewrite](https://docs.openrewrite.org) recipes for migrating from Jakarta Persistence 3.2 to JPA 4.0.

## What it does

Running the umbrella recipe `org.hibernate.openrewrite.MigrateJpa3To4` applies three automated migrations:

### 1. DML named queries → named statements

`@NamedQuery` and `@NamedNativeQuery` annotations whose SQL or JPQL string is a DML statement (DELETE, UPDATE, INSERT) are renamed to the new JPA 4.0 `@NamedStatement` and `@NamedNativeStatement` annotations. The `query` attribute is renamed to `statement`. SELECT queries are left unchanged.

```java
// Before
@NamedQuery(name = "Book.deleteOld", query = "delete from Book where year < 2000")
@Entity
class Book { ... }

// After
@NamedStatement(name = "Book.deleteOld", statement = "delete from Book where year < 2000")
@Entity
class Book { ... }
```

Container annotations (`@NamedQueries`, `@NamedNativeQueries`) are handled too:
- If all entries are DML → the container wrapper is dropped and each entry becomes a standalone `@NamedStatement`.
- If entries are mixed → DML entries are extracted as sibling annotations; SELECT entries remain inside the container.
- If all entries are SELECT → nothing changes.

### 2. `persistence.xml` version bump

The `version` attribute on the `<persistence>` root element is updated from `3.0` or `3.2` to `4.0`, and `xsi:schemaLocation` is updated to point at the JPA 4.0 XSD.

```xml
<!-- Before -->
<persistence version="3.0"
             xmlns="https://jakarta.ee/xml/ns/persistence"
             xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence
                 https://jakarta.ee/xml/ns/persistence/persistence_3_0.xsd">

<!-- After -->
<persistence version="4.0"
             xmlns="https://jakarta.ee/xml/ns/persistence"
             xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence
                 https://jakarta.ee/xml/ns/persistence/persistence_4_0.xsd">
```

### 3. `EntityManager.getDelegate()` → `unwrap(Object.class)`

`getDelegate()` was deprecated in JPA 4.0 in favour of the type-safe `unwrap(Class)` method. Using `Object.class` preserves the original return type.

```java
// Before
Object delegate = em.getDelegate();

// After
Object delegate = em.unwrap(Object.class);
```

---

## Usage

### With the OpenRewrite Gradle plugin

Add to your project's `build.gradle.kts`:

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

Then run:

```bash
./gradlew rewriteRun
```

### With the OpenRewrite Maven plugin

Add to your `pom.xml`:

```xml
<build>
  <plugins>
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
  </plugins>
</build>
```

Then run:

```bash
mvn rewrite:run
```

### Run individual recipes

Each recipe can also be activated independently:

| Recipe class | What it does |
|---|---|
| `org.hibernate.openrewrite.MigrateNamedQueryToStatement` | DML `@NamedQuery` / `@NamedNativeQuery` → `@NamedStatement` / `@NamedNativeStatement` |
| `org.hibernate.openrewrite.UpdatePersistenceXmlVersion` | `persistence.xml` version `3.x` → `4.0` |
| `org.hibernate.openrewrite.MigrateEntityManagerGetDelegate` | `em.getDelegate()` → `em.unwrap(Object.class)` |

---

## Known limitations

- **Dynamic query strings** — if the `query` attribute of `@NamedQuery` is a constant reference rather than an inline string literal, the recipe cannot inspect the query text and will leave the annotation unchanged.
- **`unwrap` return type** — the replacement `unwrap(Object.class)` preserves the `Object` return type of `getDelegate()`. If the calling code immediately casts to a provider-specific type, you may want to change `Object.class` to that type for a cleaner result (e.g. `em.unwrap(org.hibernate.Session.class)`).

---

## Building from source

Requires Java 17+ and internet access to resolve OpenRewrite snapshots.

```bash
git clone https://github.com/jjennnn/rewrite-jakarta-persistence.git
cd rewrite-jakarta-persistence
./gradlew test
```

Expected output: `22 tests completed, 0 failed`.

---

## License

Apache License 2.0 — see [LICENSE](LICENSE).
