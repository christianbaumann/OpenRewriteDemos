# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Purpose

This is an OpenRewrite demo that migrates ES5 JavaScript to ES6+ using a **custom TypeScript recipe** with the `@openrewrite/rewrite` framework. The source code uses `var` on purpose — it is the "before" state for migration.

Transformations demonstrated:
- `var x = 1;` (reassigned) → `let x = 1;`
- `var y = 1;` (never reassigned) → `const y = 1;`
- `for (var i = 0; ...)` → `for (let i = 0; ...)`

## Commands

```bash
# Run project tests
npm test

# Run a single test file
npx jest src/counter.test.js

# Run recipe tests
cd recipe && npm test

# Apply recipe
cd recipe && npm run apply

# Install dependencies
npm install                    # root
cd recipe && npm install       # recipe
```

## Architecture

### Custom TypeScript Recipe

- Recipe ID: `dev.christianbaumann.NoVar`
- Uses `@openrewrite/rewrite` TypeScript framework
- Applied programmatically via `recipe/src/run.ts` — no Moderne license required

**Two-phase visitor:**
1. `AssignmentCollector` — walks the tree to find all reassigned variable names (assignments, compound assignments, `++`/`--`)
2. `NoVarVisitor` — visits each `VariableDeclarations`, checks for `var`, looks up the name in the reassigned set, replaces with `let` or `const`

### Test Setup

- Tests use Jest 30 with CommonJS `require()`/`module.exports`
- Source tests are co-located (`*.test.js` convention)

## File Map

```
src/                                ← ES5 source files + Jest tests
recipe/
  src/no-var.ts                     ← recipe implementation (two-phase visitor)
  src/index.ts                      ← recipe registry (activate())
  src/run.ts                        ← programmatic runner
  test/no-var.test.ts               ← recipe verification tests (RecipeSpec)
```

## Demo Fallback

A git stash named `ES6 migration result (demo fallback)` contains the expected post-migration state. Apply with `git stash pop` if the recipe runner is unavailable.

## Workflow

At the end of every change or task, run `npm test`. If any tests fail, fix the issues and run `npm test` again until all tests pass.
