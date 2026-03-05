# JS ES5 → ES6 Migration with OpenRewrite

A custom TypeScript recipe using the `@openrewrite/rewrite` framework to replace `var` with `let`/`const` via scope analysis.

## Transformations

| Before (ES5)                    | After (ES6)            |
|---------------------------------|------------------------|
| `var x = 1;` (reassigned)       | `let x = 1;`           |
| `var y = 1;` (never reassigned) | `const y = 1;`         |
| `for (var i = 0; ...)`          | `for (let i = 0; ...)` |

## Quick Start

```bash
# Run project tests
npm install && npm test

# Run recipe tests
cd recipe && npm install && npm test

# Apply recipe
cd recipe && npm run apply
```

## How It Works

Two-phase visitor:

1. **AssignmentCollector** — walks the tree to find all reassigned variable names (assignments, compound assignments, `++`/`--`)
2. **NoVarVisitor** — visits each `VariableDeclarations`, checks for `var`, looks up the name in the reassigned set, replaces with `let` or `const`

## Project Structure

```
src/                          ← ES5 source files + Jest tests
recipe/
  src/no-var.ts               ← recipe implementation
  src/index.ts                ← recipe registry (activate())
  src/run.ts                  ← programmatic runner
  test/no-var.test.ts         ← recipe verification tests (RecipeSpec)
```

## Prerequisites

- Node.js
- npm
