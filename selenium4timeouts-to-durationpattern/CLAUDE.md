# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Purpose

This is an OpenRewrite demo project (Demo Path B from the talk) that migrates Selenium 3 timeout APIs (using `long` + `TimeUnit`) to the Selenium 4 `Duration`-based API using a **custom two-tier recipe**.

Specific transformations demonstrated:
- `implicitlyWait(10, TimeUnit.SECONDS)` → `implicitlyWait(Duration.ofSeconds(10))`
- `pageLoadTimeout(30, TimeUnit.SECONDS)` → `pageLoadTimeout(Duration.ofSeconds(30))`
- `setScriptTimeout(15, TimeUnit.SECONDS)` → `scriptTimeout(Duration.ofSeconds(15))`
- `new WebDriverWait(driver, 10)` → `new WebDriverWait(driver, Duration.ofSeconds(10))`

## Commands

```bash
# Run OpenRewrite recipe unit tests (verifies recipe transforms code correctly)
mvn test -Precipe-test

# Run Selenium integration tests (requires Chrome; uses headless mode)
mvn test

# Preview what the recipe would change without applying
mvn install -DskipTests && mvn rewrite:dryRun

# Run the OpenRewrite migration recipe (modifies source files in-place)
mvn install -DskipTests && mvn rewrite:run
```

The `mvn install -DskipTests` step is required before `rewrite:run`/`rewrite:dryRun` because the rewrite-maven-plugin loads Java recipe classes from its own classpath. The project's compiled JAR must be installed to the local Maven repository first so the plugin can discover it via `recipeArtifactCoordinates`.

## Architecture

### Two-Tier Recipe Design

The custom recipe uses both recipe tiers to illustrate where each applies:

**Tier 1 — YAML recipe (declarative)**
`rewrite.yml` (project root, for the plugin) and `src/main/resources/META-INF/rewrite/selenium.yml` (classpath, for tests)

Composes built-in and custom recipes:
- `dev.christianbaumann.rewrite.RewriteSeleniumTimeoutArguments` — Tier 2 Java recipe for argument rewriting
- `org.openrewrite.java.ChangeMethodName` — renames `setScriptTimeout` → `scriptTimeout`
- `org.openrewrite.maven.UpgradeDependencyVersion` — upgrades `selenium-java` from 3.x to 4.x

Import management (`java.time.Duration` added, `java.util.concurrent.TimeUnit` removed) is handled by the Java recipe via `maybeAddImport`/`maybeRemoveImport`.

**Tier 2 — Java recipe (imperative)**
`src/main/java/dev/christianbaumann/rewrite/RewriteSeleniumTimeoutArguments.java`

A `Recipe` subclass with a `JavaIsoVisitor` that uses `JavaTemplate` to rewrite method-call arguments. Handles the structural change from two arguments (`long`, `TimeUnit`) to one (`Duration.ofSeconds(...)`), which cannot be expressed in YAML alone.

### Test Files

**`SeleniumTimeoutTest.java`** — The migration target. Contains real Selenium 3 API patterns (using `TimeUnit`) that `mvn rewrite:run` will transform in-place to Selenium 4 `Duration` syntax.

**`SeleniumTimeoutRecipeTest.java`** — Recipe verification tests. Uses the OpenRewrite `RewriteTest` framework to assert that the recipe correctly transforms before/after Java code snippets. These tests are only compiled/run with the `recipe-test` Maven profile because they require `rewrite-test`, `rewrite-java`, and `rewrite-java-17` dependencies. The recipe is loaded from `src/main/resources/META-INF/rewrite/selenium.yml` on the classpath.

The `recipe-test` profile also adds `rewrite-maven` (for `UpgradeDependencyVersion` recipe validation) and overrides `byte-buddy` to 1.18.3 to resolve a version conflict between Selenium 3 (which ships byte-buddy 1.8.15) and AssertJ (which requires 1.18.3+).

## Workflow

At the end of every change or task, run `mvn test`. If any tests fail, fix the issues and run `mvn test` again until all tests pass.

### File Map

```
rewrite.yml                                  ← Tier 1: YAML recipe (for rewrite-maven-plugin)
src/
  main/
    java/dev/christianbaumann/rewrite/
      RewriteSeleniumTimeoutArguments.java   ← Tier 2: Java recipe (argument rewriting)
    resources/META-INF/rewrite/
      selenium.yml                           ← Tier 1: YAML recipe (for tests, same content)
  test/
    java/dev/christianbaumann/
      SeleniumTimeoutTest.java               ← migration target (Selenium 3 patterns)
      SeleniumTimeoutRecipeTest.java         ← recipe unit tests (RewriteTest)
pom.xml                                      ← recipe ID + dependencies + recipeArtifactCoordinates
```
