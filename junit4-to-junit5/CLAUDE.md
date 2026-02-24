# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Purpose

This is an OpenRewrite demo that migrates JUnit 4 tests to JUnit 5 using the built-in `org.openrewrite.java.testing.junit5.JUnit4to5Migration` composite recipe. The project intentionally keeps `OrderTest.java` in JUnit 4 style as the "before" state for migration.

Transformations demonstrated:
- `@Before` / `@After` → `@BeforeEach` / `@AfterEach`
- `Assert.assertEquals(msg, expected, actual)` → `Assertions.assertEquals(expected, actual, msg)`
- `@Test(expected = Foo.class)` → `assertThrows(Foo.class, () -> {...})`
- JUnit 4 imports → JUnit 5 (Jupiter) imports

The configured sub-recipes do **not** remove `public` modifiers from classes/methods — that requires a separate recipe (e.g., `TestsShouldNotBePublic`) not included here.

## Commands

```bash
# Run JUnit 4 tests (default state)
mvn test

# Run a single test class
mvn test -Dtest=OrderTest
mvn test -Precipe-test -Dtest=JUnit4to5MigrationRecipeTest

# Run recipe verification tests
mvn test -Precipe-test

# Preview migration (output: target/rewrite/rewrite.patch)
mvn rewrite:dryRun

# Apply migration
mvn rewrite:run
```

## Architecture

**Migration target** (`OrderTest.java`): A JUnit 4 test written intentionally with `@Before`/`@After`, `Assert.*`, and `@Test(expected=...)` — this is the code OpenRewrite will transform.

**Recipe verification** (`JUnit4to5MigrationRecipeTest.java`): Uses the OpenRewrite `RewriteTest` framework to unit-test specific migration recipes by providing before/after Java source strings. Requires the `recipe-test` Maven profile.

### Maven Profiles

- **Default** (no profile): Only JUnit 4 on the classpath; runs `OrderTest` with JUnit 4.
- **`recipe-test`**: Adds JUnit 5 + OpenRewrite test libraries (`rewrite-test`, `rewrite-java`, `rewrite-java-17`, `rewrite-testing-frameworks`); runs `JUnit4to5MigrationRecipeTest`.

## File Map

```
src/test/java/dev/christianbaumann/
  OrderTest.java                         ← migration target (JUnit 4 patterns)
  JUnit4to5MigrationRecipeTest.java      ← recipe verification tests (RewriteTest)
pom.xml                                  ← recipe ID + dependencies + Maven profiles
```

## Workflow

At the end of every change or task, run `mvn test`. If any tests fail, fix the issues and run `mvn test` again until all tests pass.
