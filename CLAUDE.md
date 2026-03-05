# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

This repository contains three independent OpenRewrite demo projects used for conference talks. Each demo shows a different facet of OpenRewrite: using a built-in recipe, writing a custom Java recipe, and writing a custom TypeScript recipe. Source files in each demo are **intentionally written in their "before" state** — do not "fix" or modernize them unless applying a recipe.

`TALK.md` at the root contains the full presentation script with speaker notes and demo instructions. It is gitignored and only available locally.

## Demo Projects

Each project is self-contained with its own build system, dependencies, and CLAUDE.md with project-specific details.

### junit4-to-junit5 (Maven, Java 17)
Uses a **built-in** OpenRewrite recipe to migrate JUnit 4 → JUnit 5.

```bash
cd junit4-to-junit5
mvn test                          # Run JUnit 4 tests
mvn test -Precipe-test            # Run recipe verification tests
mvn test -Dtest=OrderTest         # Run a single test class
mvn rewrite:dryRun                # Preview migration (output in target/rewrite/rewrite.patch)
mvn rewrite:run                   # Apply migration
```

Note: The configured sub-recipes do **not** remove `public` modifiers from test classes/methods — that would require a separate recipe not included here.

### selenium4timeouts-to-durationpattern (Maven, Java 17)
Uses a **custom two-tier recipe** (YAML declarative + Java imperative) to migrate Selenium 3 timeout APIs to Selenium 4 `Duration`-based API.

```bash
cd selenium4timeouts-to-durationpattern
mvn test -Precipe-test                        # Recipe unit tests
mvn test                                      # Selenium integration tests (requires Chrome)
mvn test -Precipe-test -Dtest=SeleniumTimeoutRecipeTest  # Single test class
mvn install -DskipTests && mvn rewrite:dryRun # Preview changes
mvn install -DskipTests && mvn rewrite:run    # Apply migration
```

`mvn install` is required before `rewrite:run`/`rewrite:dryRun` because the plugin loads custom recipe classes from the local Maven repository. The `recipe-test` profile overrides `byte-buddy` to 1.18.3 to resolve a version conflict between Selenium 3 and AssertJ.

### es5-to-es6 (npm, Node.js)
Uses a **custom TypeScript recipe** with the `@openrewrite/rewrite` framework to replace `var` with `let`/`const`.

```bash
cd es5-to-es6
npm install && npm test               # Project tests
npx jest src/counter.test.js          # Single test file
cd recipe && npm install && npm test  # Recipe tests
cd recipe && npm run apply            # Apply recipe
```

A git stash named `ES6 migration result (demo fallback)` contains the expected post-migration state if the recipe runner is unavailable.

## Architecture Patterns

**Recipe tiers (Java projects):** Tier 1 is YAML — declarative composition of existing recipes. Tier 2 is Java — imperative `Recipe` subclass with `JavaIsoVisitor` and `JavaTemplate` for structural code changes. The Selenium demo uses both; the JUnit demo uses only a built-in recipe.

**Maven profiles:** Both Java projects use a `recipe-test` profile to isolate OpenRewrite test dependencies (`rewrite-test`, `rewrite-java-17`) from the main test classpath. Default profile runs application tests; `recipe-test` profile runs recipe verification tests.

**YAML recipe duplication (Selenium project):** The YAML recipe exists in two places — `rewrite.yml` (project root, for the maven plugin) and `src/main/resources/META-INF/rewrite/selenium.yml` (classpath, for `RewriteTest`). Both must stay in sync.

**Two-phase visitor (ES6 project):** The TypeScript recipe uses an `AssignmentCollector` (walks the tree to find reassigned variables) followed by a `NoVarVisitor` (replaces `var` with `let` or `const` based on collected data). The recipe is applied programmatically via `recipe/src/run.ts` — no Moderne license required.

**Recipe testing:** Java recipes use the `RewriteTest` interface with before/after source strings. TypeScript recipes use `RecipeSpec`. Both verify transformations without compiling the target code.
