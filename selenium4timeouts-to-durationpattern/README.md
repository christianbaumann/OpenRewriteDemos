# Selenium 3 → 4 Timeout Migration with OpenRewrite

A custom two-tier recipe (YAML + Java) that migrates Selenium 3 timeout APIs (`long` + `TimeUnit`) to the Selenium 4 `Duration`-based API.

## Transformations

| Before (Selenium 3) | After (Selenium 4) |
|---|---|
| `implicitlyWait(10, TimeUnit.SECONDS)` | `implicitlyWait(Duration.ofSeconds(10))` |
| `pageLoadTimeout(30, TimeUnit.SECONDS)` | `pageLoadTimeout(Duration.ofSeconds(30))` |
| `setScriptTimeout(15, TimeUnit.SECONDS)` | `scriptTimeout(Duration.ofSeconds(15))` |
| `new WebDriverWait(driver, 10)` | `new WebDriverWait(driver, Duration.ofSeconds(10))` |

## Quick Start

```bash
# Run recipe verification tests
mvn test -Precipe-test

# Run Selenium integration tests (requires Chrome)
mvn test

# Preview changes
mvn install -DskipTests && mvn rewrite:dryRun

# Apply migration
mvn install -DskipTests && mvn rewrite:run
```

`mvn install` is required before `rewrite:run`/`rewrite:dryRun` because the plugin loads custom recipe classes from the local Maven repository.

## How It Works

Two-tier recipe design:

- **Tier 1 (YAML)** — `rewrite.yml` composes built-in and custom recipes: renames `setScriptTimeout` → `scriptTimeout`, upgrades `selenium-java` 3.x → 4.x, delegates argument rewriting to Tier 2
- **Tier 2 (Java)** — `RewriteSeleniumTimeoutArguments.java` uses `JavaIsoVisitor` + `JavaTemplate` to rewrite method arguments from `(long, TimeUnit)` to `(Duration.ofSeconds(...))`. Cannot be expressed in YAML alone.

## Project Structure

```
rewrite.yml                                ← YAML recipe (plugin entry point)
src/main/java/.../rewrite/
  RewriteSeleniumTimeoutArguments.java     ← Java recipe (argument rewriting)
src/main/resources/META-INF/rewrite/
  selenium.yml                             ← YAML recipe (test entry point)
src/test/java/.../
  SeleniumTimeoutTest.java                 ← migration target (Selenium 3 code)
  SeleniumTimeoutRecipeTest.java           ← recipe verification tests
```

## Prerequisites

- Java 17+
- Maven 3.8+
- Chrome (for Selenium integration tests only)
