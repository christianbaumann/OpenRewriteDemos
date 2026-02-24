# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Purpose

This is an OpenRewrite demo project containing intentional ES5 JavaScript code meant to be migrated to ES6+. The source code uses `var`, `module.exports`, and other ES5 patterns on purpose — they are the "before" state for demonstrating automated code modernization.

## Commands

- **Run project tests:** `npm test`
- **Run a single test file:** `npx jest src/counter.test.js`
- **Run recipe tests:** `cd recipe && npm test`
- **Apply recipe:** `cd recipe && npm run apply`
- **Install dependencies:** `npm install` (root) and `cd recipe && npm install` (recipe)

## Project Structure

- `src/` — ES5 source files and their Jest test files (co-located, `*.test.js` convention)
- `recipe/` — Custom OpenRewrite TypeScript recipe project
  - `recipe/src/no-var.ts` — Recipe: replaces `var` with `let`/`const` via scope analysis
  - `recipe/src/index.ts` — Recipe registry with `activate()` for CLI discovery
  - `recipe/src/run.ts` — Programmatic runner (parses JS files, applies recipe, writes output)
  - `recipe/test/no-var.test.ts` — Recipe unit tests using `RecipeSpec`
- Tests use Jest 30 with CommonJS `require()`/`module.exports`
- `talk.md` — full talk script with slides, speaker's notes, and demo instructions

## Custom Recipe

- Recipe ID: `dev.christianbaumann.NoVar`
- Uses `@openrewrite/rewrite` TypeScript framework
- Two-phase visitor: (1) collect reassigned variable names, (2) transform `var` to `let`/`const`
- Applied programmatically via `recipe/src/run.ts` — no Moderne license required

## Demo Fallback

A git stash named `ES6 migration result (demo fallback)` contains the expected post-migration state. Apply with `git stash pop` if the recipe runner is unavailable.
