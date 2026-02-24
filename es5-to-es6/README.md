# ES5 to ES6 — OpenRewrite Demo

Demonstrates automated `var` to `let`/`const` migration using OpenRewrite's `NoVar` recipe via the Moderne CLI.

## Before

```javascript
var count = 0;
var name = "Test";
for (var i = 0; i < 10; i++) {
    count = count + i;
}
```

## After

```javascript
let count = 0;
const name = "Test";
for (let i = 0; i < 10; i++) {
    count = count + i;
}
```

The recipe performs scope analysis: reassigned variables become `let`, constants become `const`.

## Setup

```bash
npm install
npm test
```

## Run the migration

```bash
mod build .
mod run . --recipe org.openrewrite.codemods.cleanup.javascript.NoVar
git diff
npm test
```

Requires [Moderne CLI](https://docs.moderne.io/cli) with authentication and a valid license.

## Recipe

| Field     | Value                                                    |
|-----------|----------------------------------------------------------|
| ID        | `org.openrewrite.codemods.cleanup.javascript.NoVar`      |
| Artifact  | `org.openrewrite.recipe:rewrite-codemods`                |
| Docs      | [docs.openrewrite.org](https://docs.openrewrite.org/recipes/codemods/cleanup/javascript/novar) |
