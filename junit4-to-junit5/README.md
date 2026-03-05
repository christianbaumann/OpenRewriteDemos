# JUnit 4 → JUnit 5 Migration with OpenRewrite

Uses the built-in `JUnit4to5Migration` composite recipe to migrate a JUnit 4 test class to JUnit 5.

## Transformations

| Before (JUnit 4)                             | After (JUnit 5)                                  |
|----------------------------------------------|--------------------------------------------------|
| `@Before` / `@After`                         | `@BeforeEach` / `@AfterEach`                     |
| `Assert.assertEquals(msg, expected, actual)` | `Assertions.assertEquals(expected, actual, msg)` |
| `@Test(expected = Foo.class)`                | `assertThrows(Foo.class, () -> {...})`           |
| JUnit 4 imports                              | JUnit 5 (Jupiter) imports                        |

## Quick Start

```bash
# Run JUnit 4 tests (before migration)
mvn test

# Run recipe verification tests
mvn test -Precipe-test

# Preview changes (output: target/rewrite/rewrite.patch)
mvn rewrite:dryRun

# Apply migration
mvn rewrite:run
```

## Project Structure

```
src/test/java/dev/christianbaumann/
  OrderTest.java                         ← migration target (JUnit 4 patterns)
  JUnit4to5MigrationRecipeTest.java      ← recipe verification tests
pom.xml                                  ← recipe config + Maven profiles
```

## Prerequisites

- Java 17+
- Maven 3.8+
