## [SLIDE: Title and Subtitle]

**Slide Content:**
OpenRewrite for Test Automation
The Smart Way to Modernize Your Test Code
Christian Baumann
[QR code to slides/repo]
[Event name, Date]
**Speaker's Notes:**
Today I will talk about OpenRewrite for test automation.
We will look at code refactoring.
The boring kind.
The mechanical work that consumes weeks of your time.
[Wait 3 seconds]
Hello and welcome everybody.
Thank you for being here today, and an extra thank you to the organizers for having me.

---

## [SLIDE: Messy tangled cables]

**Slide Content:**
How is your test automation journey going?
**Speaker's Notes:**
Let me ask you a question.
Have you ever opened an old test suite — maybe 30 repositories deep — looked at the code, and thought: "Nope"?
Have you postponed a framework migration because you knew it would take weeks of mechanical edits?
[Wait 4 seconds]
If that sounds familiar, you are in good company.
Most test automation engineers deal with this frustration daily.

---

## [SLIDE: Before/After Teaser]

**Slide Content:**
```java
// Before
@Test(expected = IllegalArgumentException.class)
public void testParse() { ... }

// After
@Test
void testParse() {
  assertThrows(IllegalArgumentException.class, () -> { ... });
}
```
One command. Entire repository. Zero manual edits.

**Speaker's Notes:**
Before we dive into how this works, let me show you the result.
This is a JUnit 4 test on top, and JUnit 5 on the bottom.
One command transformed every test in the repository.
No find-and-replace. No manual argument swapping.
[Wait 3 seconds]
Now let me show you how we get there.

---

## [SLIDE: Agenda roadmap]

**Slide Content:**
Agenda
[4 icons representing each section]

1. What OpenRewrite is
2. How recipes work
3. Live Demo
4. Your Monday Morning Action

**Speaker's Notes:**
Here is what I will cover.
We will review the mechanics of OpenRewrite.
We will examine how you run recipes in real build pipelines.
Then we do a live demo where you vote on the topic.
At the end, you get a concrete action for tomorrow morning.

---

## [SLIDE: Find → Rewrite → Review pipeline]

**Slide Content:**
[Visual diagram: Parse → Transform → Print]
Find → Rewrite → Review

```mermaid
graph LR
    A["📄 Source Code"] --> B["🔍 Parse"]
    B --> C["🌳 LST"]
    C --> D["⚙️ Transform"]
    D --> E["🌳 Modified LST"]
    E --> F["🖨️ Print"]
    F --> G["📄 Updated Code"]

    subgraph Find
        B
        C
    end

    subgraph Rewrite
        D
        E
    end

    subgraph Review
        F
        G
    end

    style Find fill:#e8f4f8,stroke:#2196F3,stroke-width:2px
    style Rewrite fill:#fff3e0,stroke:#FF9800,stroke-width:2px
    style Review fill:#e8f5e9,stroke:#4CAF50,stroke-width:2px

    style A fill:#f5f5f5,stroke:#333
    style G fill:#f5f5f5,stroke:#333
    style C fill:#e3f2fd,stroke:#1565C0
    style E fill:#fff8e1,stroke:#F57F17
```

```java
// Example: System.out.println → logger.info
```

**Speaker's Notes:**
OpenRewrite is an open-source refactoring engine.
You provide it with a recipe — a named set of transformation rules.
Let me walk you through the pipeline.
First, the engine **parses** your source code into a Lossless Semantic Tree.
Then it **transforms** that tree — the recipe finds matching nodes and modifies them.
For example, it finds every `System.out.println` call and replaces it with `logger.info`.
Finally, it **prints** the modified tree back to disk as updated source code.
[Wait 3 seconds]
You then **review** the diff — just like any other code change.
This pipeline executes across thousands of files.
It handles the repetitive work that makes human reviewers miss an import statement in file number 73.

---

## [SLIDE: IDE vs OpenRewrite]

**Slide Content:**
Why not just use your IDE?

|             | IDE       | OpenRewrite |
|-------------|-----------|-------------|
| Scope       | 1 project | N projects  |
| Consistency | Manual    | Guaranteed  |
**Speaker's Notes:**
You might wonder why you cannot just use your IDE's built-in refactoring tools.
If you have a single project, using "Shift+F6" in IntelliJ to rename a method works well.
It is like hand-crafting a single cup of coffee.
But if you have fifty repositories and need to upgrade an entire testing framework across all of them, the IDE approach breaks down.
You lose cross-repo consistency.
OpenRewrite is the automated factory. It operates at scale with identical results everywhere.
The IDE is great for what it does. OpenRewrite is complementary — it picks up where the IDE stops.

---

## [SLIDE: AI vs Deterministic Rules]

**Slide Content:**
Probabilistic vs Deterministic

- **AI:** Great for generating a single function
- **OpenRewrite:** Exact, verifiable, identical transforms across 5,000 files

**Speaker's Notes:**
You might also wonder why we do not just use AI for this.
I run 70-billion parameter local models for coding tasks.
That approach works well for generating a single function or writing a specific test block.
But applying a framework migration across 5,000 files requires strict determinism.
An LLM might hallucinate a method name, drop a comment block, or produce slightly different output each run.
OpenRewrite applies exact, verifiable rules — identical results every time.
[Wait 3 seconds]
They can be complementary: use AI for discovery and exploration, use OpenRewrite for the actual migration.

---

## [SLIDE: AST — What most tools use]

**Slide Content:**
Abstract Syntax Tree (AST)
- Represents logical structure
- Strips formatting, spaces, comments
- Like reading a summary: the plot is there, but the original words are lost

**Speaker's Notes:**
Let's do a quick check on how the engine reads your code.
Most code analysis tools use an Abstract Syntax Tree, or AST.
An AST represents the logical structure of the code.
It strips away formatting, spaces, and comments.
If you generate code from a basic AST, it ignores your project's indentation style.
Think about heavily aligned data tables in Cucumber features or parameterized tests — an AST would destroy that alignment.

---

## [SLIDE: Abstract Syntax Tree - Example]

```java
// Verify login
assertEquals( "admin", user.getName() );
```

```mermaid
graph TD
    A[ExpressionStatement] --> B[MethodCall: assertEquals]
    B --> C[Arg 1: StringLiteral 'admin']
    B --> D[Arg 2: MethodCall: getName]
    D --> E[Object: user]

    style A fill:#f9f9f9,stroke:#333
    style B fill:#f9f9f9,stroke:#333
    style C fill:#f9f9f9,stroke:#333
    style D fill:#f9f9f9,stroke:#333
    style E fill:#f9f9f9,stroke:#333
```

```java
assertEquals("admin",user.getName());
```

**Speaker's Notes:**
The AST discards three things given in the snippet
- Comment // Verify login
- Alignment whitespaces
- No idea which assertEquals this is (JUnit? TestNG? Custom?)
  If you regenerate code from this tree, you get this: No comment. No alignment. One line.

---

## [SLIDE: LST — What OpenRewrite uses]

**Slide Content:**
Lossless Semantic Tree (LST)
- Preserves exact formatting, comments, whitespace
- Records type attribution: `java.util.List` vs `java.awt.List`
- Your Page Objects stay readable after migration

**Speaker's Notes:**
OpenRewrite uses a Lossless Semantic Tree instead.
An LST maps the structure while retaining the exact text layout.
It also records type attribution.
It knows if `List` refers to `java.util.List` or `java.awt.List`.
When a recipe modifies a method call, it leaves the surrounding code completely untouched.
[Wait 3 seconds]
Your carefully formatted Page Objects, your aligned assertion blocks — they stay readable after migration.

---

## [SLIDE: Abstract Syntax Tree - Example]

```java
// Verify login
assertEquals( "admin", user.getName() );
```

```mermaid
graph TD
  A[ExpressionStatement] --> AA[" Prefix: \n// Verify login\n"]
  A --> B["MethodCall: assertEquals\n─────────────\nType: org.junit.Assert.assertEquals"]
  B --> BA["Prefix: ( "]
  B --> C["Arg 1: StringLiteral 'admin'\nPrefix: ' '"]
  B --> D["Arg 2: MethodCall: getName\n─────────────\nType: com.app.User.getName\nPrefix: '\n              '"]
  D --> E["Object: user\nType: com.app.User"]
  B --> BB["Suffix: ' )'"]

  style A fill:#e8f5e9,stroke:#2e7d32
  style AA fill:#fff9c4,stroke:#f9a825
  style B fill:#e8f5e9,stroke:#2e7d32
  style BA fill:#fff9c4,stroke:#f9a825
  style BB fill:#fff9c4,stroke:#f9a825
  style C fill:#e8f5e9,stroke:#2e7d32
  style D fill:#e8f5e9,stroke:#2e7d32
  style E fill:#e8f5e9,stroke:#2e7d32

  classDef formatting fill:#fff9c4,stroke:#f9a825
```

**Speaker's Notes:**
What's preserved:
- ✅ Comment `// Verify login` — stored as prefix whitespace/comment on the statement node
- ✅ Alignment whitespace — stored as prefix on Arg 2 (`\n              `)
- ✅ Fully qualified type: `org.junit.Assert.assertEquals` — no ambiguity
- ✅ `user` is typed as `com.app.User`
  If you regenerate code from this tree, you get the **exact original** back — byte for byte.

---

Here is the highly condensed version, stripped down to the absolute essentials for maximum slide readability and quick delivery.

## [SLIDE: Recipe: The Core Components]

**Slide Content:**

```java
public class MyRecipe extends Recipe {

    @Option(displayName = "Target version")
    String target; // 1. Configurable Input

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return Preconditions.check(
            new UsesType<>("org.junit.Assert", true), // 2. Precondition
            
            new JavaIsoVisitor<>() {                  // 3. Tree Visitor
                @Override
                public J.MethodInvocation visitMethodInvocation(...) {
                    // Transform matching node here...
                    return super.visitMethodInvocation(...);
                }
            }
        );
    }
}
// 4. Composite Recipes: Usually defined in rewrite.yml
```

**Speaker's Notes:**
Recipe = named set of transformation rules.
1. Inputs: Configure behavior (e.g., target framework version).
2. Preconditions: Fast checks (e.g., "does file import JUnit?"). Skips irrelevant files to save time.
3. Tree Visitor: The core engine. Walks the semantic tree, finds specific nodes, applies edits.
   [Wait 3 seconds]
4. Composite Recipes: One recipe orchestrating dozens of smaller ones (e.g., full JUnit 4 to 5 migration).
   Use cases: Enforcing test conventions, migrating assertions, standardizing logs.

---

## [SLIDE: Code Search]

**Slide Content:**

* Search before you rewrite
* Semantic Analysis > Regex
* Read-only scope assessment
* **Java:** `mvn rewrite:dryRun`
* **TS/JS/Python:** `mod run <SearchRecipe>` (Moderne CLI)

**Speaker's Notes:**
After we clarified recipe components, let's look at the prerequisite to rewriting.
Blindly mutating 5,000 files is terrifying.
[Wait 3 seconds]
OpenRewrite is a highly accurate search engine.
It uses the LST to pinpoint exact types and signatures.
It ignores line breaks and formatting quirks that destroy standard "Find in Files".
For Java, you trigger this via `mvn rewrite:dryRun`.
For TypeScript, JavaScript, or Python, use the Moderne CLI.
It runs in read-only mode, or modifies locally for a quick `git diff`.
Quantify your technical debt before committing to a migration strategy.
Search first. Understand the scope. Then execute.

---

This is a fantastic outline. The addition of the "Lossless Semantic Tree" (LST) explanation really clarifies why this is superior to simple regex or basic AST tools.

To meet your request, I have expanded the **Recipe Catalog** section to include diverse, non-Java examples (including Infrastructure as Code and Python) and provided the official link.

---

## [SLIDE: The Recipe Catalog]

**Slide Content:**

### 2,000+ Community & Enterprise Recipes

**[docs.openrewrite.org/recipes](https://docs.openrewrite.org/recipes)**

| Category           | Examples                                              |
|--------------------|-------------------------------------------------------|
| **Java / Spring**  | JUnit 4 to 5, Spring Boot 2 to 3, AssertJ migrations  |
| **JavaScript**     | `var` to `let`/`const`, CommonJS to ES modules        |
| **Python**         | Python 2 to 3, updated `f-string` formatting          |
| **Infrastructure** | Kubernetes API deprecations, Terraform best practices |
| **Security**       | Dependency vulnerability patching (CVEs), TLS config  |

**Speaker's Notes:**
You don't have to be a recipe author to get value from this.
There is a massive public catalog maintained by the community and the Moderne team.
[Wait 2 seconds]
While the Java ecosystem is the most mature, the catalog is expanding rapidly into other domains.

* **For Frontend:** You'll find recipes to modernize old JavaScript syntax or migrate library versions.
* **For Data Science/Scripting:** There are Python recipes that handle the move from old `.format()` calls to modern f-strings.
* **For DevOps:** This is my favorite "hidden gem." There are recipes for **Kubernetes** to find and fix deprecated API versions in your YAML files, or **Terraform** recipes to enforce security best practices.
  You just browse the catalog, find the ID, and plug it into your command. It’s like a "Package Manager" for code refactoring.

---

## [SLIDE: Execution in Java Contexts]

**Slide Content:**
Java Projects

* `rewrite-maven-plugin`
* `rewrite-gradle-plugin`

```xml
<plugin>
  <groupId>org.openrewrite.maven</groupId>
  <artifactId>rewrite-maven-plugin</artifactId>
  <version>5.x</version>
</plugin>
```

```shell
mvn rewrite:run
mvn rewrite:dryRun
```

**Speaker's Notes:**
You implement this in Java projects via build plugins.
You add the plugin to your Maven `pom.xml` or your `build.gradle`.
You configure the active recipes, either in the build file or in a separate `rewrite.yml` configuration file.
Then you run `mvn rewrite:run` to apply changes or `mvn rewrite:dryRun` to preview them.
The engine reads the classpath to resolve the LST types correctly.

---

## [SLIDE: Running beyond Java]

**Slide Content:**
Other Languages & Environments

* Moderne CLI (by the company behind OpenRewrite)
* GitHub Actions / CI
* JavaScript, TypeScript, Python support (maturing)

**Speaker's Notes:**
There is an open-source CLI and a commercial platform.
For JavaScript, TypeScript, or Python projects, you use the Moderne CLI.
Be aware that JS/TS and Python support is less mature than Java. It is evolving rapidly but not yet at the same level.
You can also run the engine through a GitHub Action or a standalone Docker container.
The tool analyzes the source files directly from the file system.
It builds the LST using language-specific parsers without requiring your project to use a JVM build tool.

---

## [SLIDE: Safety nets and boundaries]

**Slide Content:**

Branch
Dry Run
Commit in small batches
Run your test suite

**Speaker's Notes:**
OpenRewrite changes code fast.
You need simple guardrails.
Create a new Git branch and run recipes there.
Execute a dry run first. A dry run generates a patch file or console output so you can inspect the planned diff.
Commit the applied changes in small batches so the code review stays manageable.
Run your test suite to verify behavior.

---

## [SLIDE: Vote your demo]

**Slide Content:**
Pick the live demo

A) JUnit 4 → JUnit 5 — migrate annotations, assertions, and exceptions
B) Selenium 4 Timeouts — update wait APIs to the Duration pattern
C) JS ES5 → ES6 — convert `var` to `let`/`const` with scope analysis

**Speaker's Notes:**
Now it is time for the live demo.
You decide what we modernize together.
Raise your hand for Option A: Migrating JUnit 4 to JUnit 5.
[Wait 2 seconds]
Raise your hand for Option B: Updating Selenium wait times to the new Duration API.
[Wait 2 seconds]
Raise your hand for Option C: Converting old JavaScript `var` to `let` and `const`.
[Wait 2 seconds]
We will run the winner.

*(Speaker Note: All three environments are pre-warmed. Pre-recorded fallback videos ready if needed. Present the chosen path below, skip the others.)*

---

## [SLIDE: Demo Path A: Legacy JUnit 4]

**Slide Content:**
```java
public class OrderTest {
    @Before
    public void setUp() { ... }

    @Test
    public void testGetItem() {
        Assert.assertEquals("Item should be Widget",
                "Widget", order.getItem());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBlankItemThrowsException() { ... }

    @After
    public void tearDown() { ... }
}
```
**Speaker's Notes:**
Here is a standard JUnit 4 test class.
It uses `@Before`, `@After`.
It asserts exceptions using the annotation parameter `expected`.
The custom string message in `assertEquals` is the first argument — in JUnit 5 it moves to the last.
Doing this manually requires searching for every overloaded assertion method and swapping the arguments by hand, across every file.

---

## [SLIDE: Demo Path A: Execution]

**Slide Content:**
demo time

**Speaker's Notes:**
*(Follow demo instructions below.)*

---

## [SLIDE: Demo Path A: Modern JUnit 5]

**Slide Content:**
```java
public class OrderTest {
    @BeforeEach
    public void setUp() { ... }

    @Test
    public void testGetItem() {
        Assertions.assertEquals("Widget", order.getItem(),
                "Item should be Widget");
    }

    @Test
    public void testBlankItemThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> { ... });
    }

    @AfterEach
    public void tearDown() { ... }
}
```
**Speaker's Notes:**
The imports are updated to Jupiter.
`@Before` becomes `@BeforeEach`, `@After` becomes `@AfterEach`.
The expected exception annotation is rewritten into an `assertThrows` lambda block.
The assertion arguments are automatically swapped — the message is now the last argument.
What is missing? `public` could be removed, not necessary in JUnit 5 anymore. That requires a separate recipe (`TestsShouldNotBePublic`), not included in the sub-recipes we configured here.
The `pom.xml` dependency also changed: JUnit 4 replaced with `junit-jupiter`.

---

## Demo Instructions — Path A

### Prerequisites
- Project already committed to git with JUnit 4 tests passing (`mvn test` ✅)
- `delta` installed for pretty diffs

### Step 1: Show the JUnit 4 test

- Open `src/test/java/dev/christianbaumann/OrderTest.java` in editor
- Point out: `@Before`, `@After`, `Assert.assertEquals("message", expected, actual)`, `@Test(expected = ...)`

> **Speaker's note:** This is our starting point. Classic JUnit 4 patterns — lifecycle annotations, message-first assertions, exception testing via annotation parameter.

### Step 2: Show the recipe configuration in `pom.xml`

- Open `pom.xml`, scroll to the `rewrite-maven-plugin` section
- Point out:
  - The `activeRecipes` block with `org.openrewrite.java.testing.junit5.JUnit4to5Migration`
  - The `rewrite-testing-frameworks` dependency that provides the recipe

> **Speaker's note:** The recipe is configured in the build plugin. One recipe ID — but this is a composite recipe that triggers dozens of smaller transformations underneath.

### Step 3: Show the recipe in the browser

- Open: [https://docs.openrewrite.org/recipes/java/testing/junit5/junit4to5migration](https://docs.openrewrite.org/recipes/java/testing/junit5/junit4to5migration)
- Scroll through the list of sub-recipes

> **Speaker's note:** This is the recipe catalog. You can see all the individual transformations this composite recipe orchestrates — annotation updates, assertion rewrites, exception handling, import cleanup. You don't have to write any of this yourself.

### Step 4: Dry run

```bash
mvn rewrite:dryRun
```

> **Speaker's note:** We start with a dry run. This does not modify any files. It generates a patch file so we can inspect what *would* change.

### Step 5: Show the dry run diff

```bash
cat ./target/rewrite/rewrite.patch | delta
```

> **Speaker's note:** Here is the diff. You can see every transformation: annotations renamed, assertion arguments swapped, `expected` parameter extracted into `assertThrows` lambdas, imports updated. And look at the `pom.xml` — the JUnit 4 dependency is replaced with `junit-jupiter`. All from one command.

### Step 6: Apply the migration

```bash
mvn rewrite:run
```

> **Speaker's note:** Now we apply it for real.

### Step 7: Show the git diff

```bash
git diff | delta
```

> **Speaker's note:** Same changes, now applied to the actual files. Let me verify the tests still pass.

### Step 8: Run the migrated tests

```bash
mvn test
```

> **Speaker's note:** All 6 tests pass. The migration is complete. What is missing? `public` could be removed, not necessary in JUnit 5 anymore. That's a separate recipe — `TestsShouldNotBePublic`. The tool handles what you configure; you stay in control.

### Step 9: Commit

```bash
git add .
git commit -m "Migrate JUnit 4 to JUnit 5 via OpenRewrite"
```

## [SLIDE: Demo Path B: Legacy Selenium Waits]

**Slide Content:**
```java
driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);
driver.manage().timeouts().pageLoadTimeout(30, TimeUnit.SECONDS);
driver.manage().timeouts().setScriptTimeout(15, TimeUnit.SECONDS);
WebDriverWait wait = new WebDriverWait(driver, 10);
```
Custom two-tier recipe (YAML + Java)

**Speaker's Notes:**
Here is a common Selenium 3 pattern.
It uses `TimeUnit` variables for `implicitlyWait`, `pageLoadTimeout`, and `setScriptTimeout`.
The `WebDriverWait` constructor takes an integer for seconds.
Selenium 4 deprecates all of this. It requires the Java `Duration` object.
When you have hundreds of page objects, these compiler warnings appear everywhere.
[Wait 2 seconds]
For this demo, we'll use a **custom recipe** — a two-tier design combining YAML (declarative) and Java (imperative).
The YAML layer composes built-in and custom recipes.
The Java layer handles the structural argument transformation that can't be expressed in YAML alone.

---

## [SLIDE: Demo Path B: Execution]

**Slide Content:**
demo time

**Speaker's Notes:**
*(Follow demo instructions below.)*

---

## [SLIDE: Demo Path B: Modern Selenium 4]

**Slide Content:**
```java
driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(15));
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
```
**Speaker's Notes:**
The integers and `TimeUnit` parameters are gone.
The code now imports `java.time.Duration`.
It applies `ofSeconds()` automatically to all timeout methods.
Notice `setScriptTimeout` is renamed to `scriptTimeout` — the YAML recipe handles that using a built-in `ChangeMethodName` recipe.
[Show diff view]
The custom Java recipe rewrote the arguments — from two parameters (`long`, `TimeUnit`) to one (`Duration.ofSeconds(...)`).
Import management happened automatically: `java.time.Duration` added, `java.util.concurrent.TimeUnit` removed.
The `pom.xml` dependency also changed: Selenium 3 upgraded to Selenium 4.
The recipe also includes unit tests using the `RewriteTest` framework — TDD for your refactoring logic.

---

## Demo Instructions — Path B

### Prerequisites
- Project already committed to git with Selenium 3 tests passing (`mvn test` ✅)
- Chrome installed (headless mode used)
- `delta` installed for pretty diffs

### Step 1: Show the Selenium 3 test

- Open `src/test/java/dev/christianbaumann/SeleniumTimeoutTest.java` in editor
- Point out: `implicitlyWait(10, TimeUnit.SECONDS)`, `pageLoadTimeout(...)`, `setScriptTimeout(...)`, `new WebDriverWait(driver, 10)`

> **Speaker's note:** This is our starting point. Classic Selenium 3 timeout patterns using `TimeUnit` enums and integer seconds.

### Step 2: Show the custom recipe files

- Open `rewrite.yml` in root directory
  - Point out the recipe ID: `dev.christianbaumann.UpgradeSelenium4Timeouts`
  - Show it references the custom Java recipe: `dev.christianbaumann.rewrite.RewriteSeleniumTimeoutArguments`
- Open `src/main/java/dev/christianbaumann/rewrite/RewriteSeleniumTimeoutArguments.java`
  - Point out the `JavaIsoVisitor` with `JavaTemplate` for argument rewriting
  - Point out `maybeAddImport("java.time.Duration")` for import management

> **Speaker's note:** This is a **two-tier recipe**. The YAML layer (Tier 1) composes recipes — it uses our custom Java recipe for argument transformation and a built-in recipe to rename `setScriptTimeout` to `scriptTimeout`. The Java layer (Tier 2) handles the structural change from two arguments to one, which can't be expressed in YAML alone.

### Step 3: Show the recipe unit tests

- Open `src/test/java/dev/christianbaumann/SeleniumTimeoutRecipeTest.java`
- Point out the `@Test` methods using `rewriteRun()` with before/after code snippets

> **Speaker's note:** Custom recipes should be tested. This uses the OpenRewrite `RewriteTest` framework — we provide before/after code strings, and the framework verifies the recipe transforms correctly. These tests only run with the `recipe-test` Maven profile since they require additional dependencies.

```bash
mvn test -Precipe-test
```

> **Speaker's note:** Let me run the recipe tests to verify our transformation logic works. [Wait for tests to pass]

### Step 4: Install and dry run

```bash
mvn install -DskipTests && mvn rewrite:dryRun
```

> **Speaker's note:** Because this is a custom recipe with Java code, we need to `mvn install` first so the rewrite-maven-plugin can load our compiled recipe class from the local Maven repository. Then we dry run to preview changes.

### Step 5: Show the dry run diff

```bash
cat ./target/rewrite/rewrite.patch | delta
```

> **Speaker's note:** Here's the diff. You can see every timeout method updated: two arguments collapsed into one `Duration.ofSeconds()` call, `setScriptTimeout` renamed to `scriptTimeout`, and imports cleaned up — `java.time.Duration` added, `java.util.concurrent.TimeUnit` removed. And look at the `pom.xml` — the Selenium dependency is upgraded from 3.x to 4.x automatically. All from our custom recipe.

### Step 6: Apply the migration

```bash
mvn rewrite:run
```

> **Speaker's note:** Now we apply it for real.

### Step 7: Show the git diff

```bash
git diff | delta
```

> **Speaker's note:** Same changes, now applied to actual files. Let me verify the tests still pass.

### Step 8: Run the migrated tests

```bash
mvn test
```

> **Speaker's note:** All tests pass. The Selenium 4 migration is complete. The custom recipe handled argument transformation, method renaming, and import management automatically.

### Step 9: Commit

```bash
git add .
git commit -m "Migrate Selenium timeouts to Duration API via custom OpenRewrite recipe"
```

---

## [SLIDE: Demo Path C: Legacy JavaScript]

**Slide Content:**
```javascript
var count = 0;
var name = "Test";
for (var i = 0; i < 10; i++) {
    count = count + i;
}
```
Custom TypeScript recipe (two-phase visitor)

**Speaker's Notes:**
Here is an old JavaScript file.
Everything uses `var`, including inside a for loop.
We want to modernize this to ES6 standards.
A regular expression cannot know if a variable is reassigned later in the file.
It cannot safely guess between `let` and `const`.
It cannot analyze loop scope.
[Wait 2 seconds]
For this demo, we'll use a **custom recipe** written in TypeScript using the OpenRewrite framework.
The recipe uses a two-phase visitor: first collect all reassigned variable names, then transform the declarations.

---

## [SLIDE: Demo Path C: Execution]

**Slide Content:**
demo time

**Speaker's Notes:**
*(Follow demo instructions below.)*

---

## [SLIDE: Demo Path C: Modern ES6 code]

**Slide Content:**
```javascript
let count = 0;
const name = "Test";
for (let i = 0; i < 10; i++) {
    count = count + i;
}
```
**Speaker's Notes:**
OpenRewrite read the usage tree.
It saw `count` was updated, so it assigned `let`.
It saw `name` was never changed, so it assigned `const`.
It recognized `i` inside the for loop is reassigned by the increment, so it used `let`.
[Show diff view]
The logic is handled for you without breaking scope.
The recipe also includes unit tests using the OpenRewrite `RecipeSpec` framework — TDD for your refactoring logic.

---

## Demo Instructions — Path C

### Prerequisites
- Project already committed to git with ES5 source passing tests (`npm test` ✅)
- Recipe dependencies pre-installed (`cd recipe && npm install`)
- `delta` installed for pretty diffs

### Step 1: Show the ES5 source

- Open `src/counter.js` in editor
- Point out: three `var` declarations — `count`, `name`, `i` in the for loop

> **Speaker's note:** This is our starting point. Classic ES5 JavaScript — everything uses `var`. We want `let` for reassigned variables, `const` for constants. A regex can't tell the difference. It can't analyze scope.

### Step 2: Show the custom recipe

- Open `recipe/src/no-var.ts`
- Point out:
  - `AssignmentCollector` visitor — Phase 1: walks the tree to find all reassigned variable names (assignments, compound assignments, unary `++`/`--`)
  - `NoVarVisitor` — Phase 2: visits each `VariableDeclarations`, checks the modifier keyword for `var`, looks up the variable name in the reassigned set, replaces with `let` or `const`
  - `mutative` for immutable LST modification
- Open `recipe/src/index.ts`
  - Show the `activate()` function that registers the recipe

> **Speaker's note:** This is a **custom TypeScript recipe**. Two-phase design: first we scan the tree to collect every variable name that appears as an assignment target. Then we walk the declarations — if the variable was reassigned, we use `let`; otherwise `const`. The LST gives us the semantic structure to make this decision safely.

### Step 3: Show the recipe unit tests

- Open `recipe/test/no-var.test.ts`
- Point out the `RecipeSpec` with before/after JavaScript code strings
- Highlight: `const` for non-reassigned, `let` for reassigned, `let` in for loops, no changes to existing `let`/`const`

> **Speaker's note:** Custom recipes should be tested. This uses the OpenRewrite `RecipeSpec` framework — before/after source strings, the framework verifies the transformation. Same TDD approach as Path B.

### Step 4: Run the recipe tests

```bash
cd recipe && npm test
```

> **Speaker's note:** Let me run the recipe tests to verify our transformation logic works. [Wait for 5 tests to pass]

### Step 5: Apply the recipe

```bash
npm run apply
```

> **Speaker's note:** Now we apply the recipe to the actual project. It parses the JavaScript files into an LST, runs our visitor, and writes the transformed code back. No Moderne license needed — this is the open-source engine running locally.

### Step 6: Show the git diff

```bash
cd .. && git diff | delta
```

> **Speaker's note:** Here is the diff. `count` became `let` — it is reassigned inside the loop. `name` became `const` — never reassigned. The for-loop `i` became `let` — `i++` is a reassignment. All from scope analysis, not regex.

### Step 7: Run the migrated tests

```bash
npm test
```

> **Speaker's note:** The test still passes. The migration is complete.

### Step 8: Commit

```bash
git add .
git commit -m "Migrate var to let/const via custom OpenRewrite recipe"
```

---

## [SLIDE: Testing Custom Recipes]

**Slide Content:**
`RewriteTest` interface — TDD for refactoring

```java
rewriteRun(
  java(
    before,  // input source
    after    // expected output
  )
);
```
**Speaker's Notes:**
If you decide to write a custom recipe for your internal testing framework, you need to test it.
OpenRewrite provides a `RewriteTest` interface.
You provide a string of "before" code and a string of "after" code.
The framework runs your recipe against the "before" string and asserts that it matches the "after" string exactly.
This follows TDD principles — the refactoring tool itself is highly testable.
Tests run fast because no actual compilation is needed.

---

## [SLIDE: Limitations]

**Slide Content:**
When NOT to use OpenRewrite

* Business logic redesigns or semantic intent changes
* Untyped dynamic scripts (Groovy, Bash)
* Multi-language projects with interleaved logic
* Large codebases: LST build time can be significant

These are the things *you* still get to do.
**Speaker's Notes:**
Let's talk about limitations.
OpenRewrite is not an AI that understands business requirements.
It is a structural refactoring tool.
Do not use it to change the fundamental architecture of your application or alter retry strategies.
It struggles with highly dynamic, untyped scripting languages like Groovy or Bash where type resolution is impossible before runtime.
Multi-language projects with interleaved logic are also difficult.
And for very large codebases, building the LST can take time.
[Wait 3 seconds]
These are the things that require human judgment. Let the tool handle the syntax so you have time for the architecture.

---

## [SLIDE: Takeaways]

**Slide Content:**
Takeaways

* LSTs keep your formatting intact
* Recipes automate mechanical edits at scale
* Dry runs provide safety before any change
* Automate the boring work — focus on test design

**Speaker's Notes:**
We saw what OpenRewrite actually does.
We saw that a Lossless Semantic Tree prevents massive formatting diffs.
We saw how recipes handle the repetitive syntax updates across different languages.
And the key point: let the tool handle the syntax so you have time for the things that matter — test architecture and design.

---

## [SLIDE: Tomorrow morning]

**Slide Content:**
Tomorrow morning:

1. Pick one old test repository.
2. Run `mvn rewrite:dryRun` with `CommonStaticAnalysis`.
3. Check the diff.

Remember that test suite you thought "Nope" about? That's the one.
**Speaker's Notes:**
Tomorrow morning, pick one messy test repository at work.
Apply the `org.openrewrite.java.cleanup.CommonStaticAnalysis` recipe as a dry run.
Open the diff and look at the proposed changes.
Do this before your morning coffee.
[Wait 3 seconds]
If you like the changes, commit them.

---
## [SLIDE: Thank You + Contact]

**Slide Content:**
Thank you!

Christian Baumann
@chrissbaumann
MaibornWolff

[QR code to slides/profiles]
**Speaker's Notes:**
This was my talk, many thanks for your attention.
I will share the slides on Mastodon, LinkedIn, and via the conference platform.
I am happy to answer any questions you have right now.

---

## [Q&A Prep — Internal Reference]

*(Not displayed on screen. "Thank You + Contact" slide stays visible during Q&A.)*

* **How safe is it to run this on a massive legacy codebase?**
  * Guardrail process: branch, dry run, test suite.
  * You can scope recipes to specific packages rather than the entire codebase.

* **Will it migrate my custom JUnit 4 Rules automatically?**
  * Standard rules (like TemporaryFolder) have automated migration paths to Jupiter extensions.
  * Highly custom internal rules require human intent. The tool handles syntax; humans do architecture.

* **Do I have to modify my `pom.xml` permanently?**
  * No. Execute the Maven plugin directly from the command line:
    `mvn org.openrewrite.maven:rewrite-maven-plugin:run -Drewrite.activeRecipes=...`

* **How does it handle Python or TypeScript differently than Java?**
  * Core engine is the same; parsers differ. LSTs are generated using language-specific frontends.
  * JS/TS and Python support is less mature than Java — evolving rapidly.

* **What if OpenRewrite formats the new code differently than my team's style?**
  * OpenRewrite detects the prevailing style of the existing file (tabs vs spaces, indent sizes).
  * It applies that detected style to newly generated code automatically.

* **Is OpenRewrite free?**
  * The core engine and CLI are open source. Moderne offers a commercial platform for enterprise-scale use (dashboards, multi-repo orchestration).

* **Does it work with Kotlin?**
  * Kotlin support exists and is growing. Relevant for Android testing teams.

* **What about multi-module projects?**
  * Recipes work across modules when run via the build plugin, since it resolves the full classpath.

* **What if a recipe breaks something?**
  * Git revert + test suite. Always run on a branch. This is why dry runs exist.

* **What if two recipes touch the same code?**
  * Recipes run sequentially. The output of one becomes the input of the next. Conflicts are rare but possible — review the diff.
