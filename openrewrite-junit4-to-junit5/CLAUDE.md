# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Purpose

This is an OpenRewrite demo that migrates JUnit 4 tests to JUnit 5 using the `org.openrewrite.java.testing.junit5.JUnit4to5Migration` recipe. The project intentionally keeps `OrderTest.java` in JUnit 4 style as the "before" state for migration.

## Commands

### Run JUnit 4 tests (default state)
```
mvn test
```

### Run a single test class
```
mvn test -Dtest=OrderTest
mvn test -Precipe-test -Dtest=JUnit4to5MigrationRecipeTest
```

### Run OpenRewrite recipe verification tests
```
mvn test -Precipe-test
```

### Preview what the migration recipe would change (dry run)
```
mvn rewrite:dryRun
```
Output is written to `target/rewrite/rewrite.patch`.

### Apply the JUnit 4 → 5 migration recipe
```
mvn rewrite:run
```

## Architecture

The project has two distinct roles:

**1. Migration target** (`OrderTest.java`): A JUnit 4 test written intentionally with `@Before`/`@After`, `Assert.*`, and `@Test(expected=...)` — this is the code OpenRewrite will transform.

**2. Recipe verification** (`JUnit4to5MigrationRecipeTest.java`): Uses the OpenRewrite `RewriteTest` framework to unit-test specific migration recipes by providing before/after Java source strings. This requires the `recipe-test` Maven profile, which adds `rewrite-test`, `rewrite-java`, `rewrite-java-17`, and `rewrite-testing-frameworks` to the classpath. The configured sub-recipes do **not** remove `public` modifiers from classes/methods — that requires a separate recipe (e.g., `TestsShouldNotBePublic`) not included here.

### Maven profiles

- **Default** (no profile): Only JUnit 4 on the classpath; runs `OrderTest` with JUnit 4.
- **`recipe-test`**: Adds JUnit 5 + OpenRewrite test libraries; runs `JUnit4to5MigrationRecipeTest`.

### Key migration transformations demonstrated

| JUnit 4                                      | JUnit 5                                          |
|----------------------------------------------|--------------------------------------------------|
| `@Before`                                    | `@BeforeEach`                                    |
| `@After`                                     | `@AfterEach`                                     |
| `Assert.assertEquals(msg, expected, actual)` | `Assertions.assertEquals(expected, actual, msg)` |
| `@Test(expected = Foo.class)`                | `assertThrows(Foo.class, () -> {...})`           |
| JUnit 4 imports cleaned up                   | JUnit 5 imports added                            |
