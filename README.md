# OpenRewrite Demos

Conference talk demos showing OpenRewrite for automated code modernization. Each demo covers a different facet: using a built-in recipe, writing a custom Java recipe, and writing a custom TypeScript recipe.

Source files are **intentionally written in their "before" state** — they are migration targets, not broken code.

## Demos

| Demo | Stack | What it does |
|------|-------|-------------|
| [junit4-to-junit5](junit4-to-junit5/) | Maven, Java 17 | Migrates JUnit 4 → JUnit 5 using a **built-in** recipe |
| [selenium4timeouts-to-durationpattern](selenium4timeouts-to-durationpattern/) | Maven, Java 17 | Migrates Selenium 3 timeouts → Selenium 4 `Duration` API using a **custom two-tier recipe** (YAML + Java) |
| [es5-to-es6](es5-to-es6/) | npm, Node.js | Converts `var` → `let`/`const` using a **custom TypeScript recipe** |

## Quick Start

Each project is self-contained. `cd` into a demo directory and follow its README.

## License

MIT
