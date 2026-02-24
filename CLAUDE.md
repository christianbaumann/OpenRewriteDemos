# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

This repository contains three independent OpenRewrite demo projects used for conference talks. Each demo shows a different facet of OpenRewrite: using a built-in recipe, writing a custom Java recipe, and writing a custom TypeScript recipe. Source files in each demo are **intentionally written in their "before" state** — do not "fix" or modernize them unless applying a recipe.

`TALK.md` at the root contains the full presentation script with speaker notes and demo instructions.

## Demo Projects

Each project is self-contained with its own build system, dependencies, and CLAUDE.md with project-specific details.

### openrewrite-junit4-to-junit5 (Maven, Java 17)
Uses a **built-in** OpenRewrite recipe to migrate JUnit 4 → JUnit 5.

```bash
cd openrewrite-junit4-to-junit5
mvn test                          # Run JUnit 4 tests
mvn test -Precipe-test            # Run recipe verification tests
mvn rewrite:dryRun                # Preview migration (output in target/rewrite/rewrite.patch)
mvn rewrite:run                   # Apply migration
```

### selenium4timeouts-to-durationpattern (Maven, Java 17)
Uses a **custom two-tier recipe** (YAML declarative + Java imperative) to migrate Selenium 3 timeout APIs to Selenium 4 `Duration`-based API.

```bash
cd selenium4timeouts-to-durationpattern
mvn test -Precipe-test                        # Recipe unit tests
mvn test                                      # Selenium integration tests (requires Chrome)
mvn install -DskipTests && mvn rewrite:dryRun # Preview changes
mvn install -DskipTests && mvn rewrite:run    # Apply migration
```

`mvn install` is required before `rewrite:run`/`rewrite:dryRun` because the plugin loads custom recipe classes from the local Maven repository.

### es5-to-es6 (npm, Node.js)
Uses a **custom TypeScript recipe** with the `@openrewrite/rewrite` framework to replace `var` with `let`/`const`.

```bash
cd es5-to-es6
npm install && npm test               # Project tests
cd recipe && npm install && npm test  # Recipe tests
cd recipe && npm run apply            # Apply recipe
```

## Architecture Patterns

**Recipe tiers (Java projects):** Tier 1 is YAML — declarative composition of existing recipes. Tier 2 is Java — imperative `Recipe` subclass with `JavaIsoVisitor` and `JavaTemplate` for structural code changes. The Selenium demo uses both; the JUnit demo uses only a built-in recipe.

**Maven profiles:** Both Java projects use a `recipe-test` profile to isolate OpenRewrite test dependencies (`rewrite-test`, `rewrite-java-17`) from the main test classpath. Default profile runs application tests; `recipe-test` profile runs recipe verification tests.

**Recipe testing:** Java recipes use the `RewriteTest` interface with before/after source strings. TypeScript recipes use `RecipeSpec`. Both verify transformations without compiling the target code.
