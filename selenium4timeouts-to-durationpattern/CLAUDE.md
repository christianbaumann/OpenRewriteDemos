# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Purpose

This is an OpenRewrite demo that migrates Selenium 3 timeout APIs (`long` + `TimeUnit`) to the Selenium 4 `Duration`-based API using a **custom two-tier recipe** (YAML declarative + Java imperative).

Transformations demonstrated:
- `implicitlyWait(10, TimeUnit.SECONDS)` → `implicitlyWait(Duration.ofSeconds(10))`
- `pageLoadTimeout(30, TimeUnit.SECONDS)` → `pageLoadTimeout(Duration.ofSeconds(30))`
- `setScriptTimeout(15, TimeUnit.SECONDS)` → `scriptTimeout(Duration.ofSeconds(15))`
- `new WebDriverWait(driver, 10)` → `new WebDriverWait(driver, Duration.ofSeconds(10))`

## Commands

```bash
# Run recipe verification tests
mvn test -Precipe-test

# Run Selenium integration tests (requires Chrome; uses headless mode)
mvn test

# Preview migration
mvn install -DskipTests && mvn rewrite:dryRun

# Apply migration
mvn install -DskipTests && mvn rewrite:run
```

`mvn install -DskipTests` is required before `rewrite:run`/`rewrite:dryRun` because the plugin loads custom recipe classes from the local Maven repository.

## Architecture

### Two-Tier Recipe Design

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

### Maven Profiles

- **Default** (no profile): Runs `SeleniumTimeoutTest` with Selenium 3.
- **`recipe-test`**: Adds OpenRewrite test libraries (`rewrite-test`, `rewrite-java`, `rewrite-java-17`, `rewrite-maven`); runs `SeleniumTimeoutRecipeTest`. Overrides `byte-buddy` to 1.18.3 to resolve a version conflict between Selenium 3 and AssertJ.

## File Map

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
      SeleniumTimeoutRecipeTest.java         ← recipe verification tests (RewriteTest)
pom.xml                                      ← recipe ID + dependencies + Maven profiles
```

## Workflow

At the end of every change or task, run `mvn test`. If any tests fail, fix the issues and run `mvn test` again until all tests pass.
