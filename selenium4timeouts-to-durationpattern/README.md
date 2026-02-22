# Selenium 3 → 4 Timeout Migration with OpenRewrite

A custom OpenRewrite recipe that migrates Selenium 3 timeout APIs (`long` + `TimeUnit`) to the Selenium 4 `Duration`-based API.

## Transformations

| Before (Selenium 3) | After (Selenium 4) |
|---|---|
| `implicitlyWait(10, TimeUnit.SECONDS)` | `implicitlyWait(Duration.ofSeconds(10))` |
| `pageLoadTimeout(30, TimeUnit.SECONDS)` | `pageLoadTimeout(Duration.ofSeconds(30))` |
| `setScriptTimeout(15, TimeUnit.SECONDS)` | `scriptTimeout(Duration.ofSeconds(15))` |
| `new WebDriverWait(driver, 10)` | `new WebDriverWait(driver, Duration.ofSeconds(10))` |

## Quick Start

```bash
# Run recipe unit tests
mvn test -Precipe-test

# Preview changes without applying
mvn install -DskipTests && mvn rewrite:dryRun

# Apply the migration
mvn install -DskipTests && mvn rewrite:run
```

## How It Works

The recipe uses a **two-tier design** to show both ways of writing OpenRewrite recipes:

**Tier 1 (YAML)** &mdash; `rewrite.yml` composes built-in and custom recipes declaratively:
- Renames `setScriptTimeout` to `scriptTimeout` via `ChangeMethodName`
- Upgrades the `selenium-java` Maven dependency from 3.x to 4.x via `UpgradeDependencyVersion`
- Delegates argument rewriting to the Tier 2 Java recipe

**Tier 2 (Java)** &mdash; `RewriteSeleniumTimeoutArguments.java` uses `JavaIsoVisitor` + `JavaTemplate` to rewrite method arguments from `(long, TimeUnit)` to `(Duration.ofSeconds(...))`. This structural transformation cannot be expressed in YAML alone.

## Project Structure

```
rewrite.yml                                ← YAML recipe definition (plugin entry point)
src/main/java/.../rewrite/
  RewriteSeleniumTimeoutArguments.java     ← Java recipe (argument rewriting)
src/main/resources/META-INF/rewrite/
  selenium.yml                             ← YAML recipe definition (test entry point)
src/test/java/.../
  SeleniumTimeoutTest.java                 ← Migration target (Selenium 3 code)
  SeleniumTimeoutRecipeTest.java           ← Recipe unit tests
```

## Prerequisites

- Java 17+
- Maven 3.8+
- Chrome (for Selenium integration tests only)
