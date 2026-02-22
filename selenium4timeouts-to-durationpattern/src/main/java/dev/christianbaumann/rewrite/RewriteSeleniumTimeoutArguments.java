package dev.christianbaumann.rewrite;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.MethodMatcher;
import org.openrewrite.java.tree.J;

/**
 * TIER 2 (Java) Recipe: Selenium timeout argument rewriting
 *
 * Rewrites Selenium 3 timeout methods from (long, TimeUnit) to Duration.ofSeconds(...)
 * Cannot be expressed in YAML - requires structural AST transformation (2 args → 1 arg)
 *
 * Uses LST (Lossless Semantic Tree) to preserve:
 *   - Whitespace, indentation, formatting
 *   - Comments (inline, block, Javadoc)
 *   - Full type attribution
 *
 * Components:
 *   - JavaIsoVisitor: walks LST, applies transformations
 *   - MethodMatcher: type-aware pattern matching (not regex)
 *   - JavaTemplate: generates type-safe code
 *   - Import management: adds Duration, removes TimeUnit
 */
public class RewriteSeleniumTimeoutArguments extends Recipe {

    @Override
    public String getDisplayName() {
        return "Rewrite Selenium timeout arguments to Duration";
    }

    @Override
    public String getDescription() {
        return "Rewrites Selenium 3 timeout methods that take (long, TimeUnit) to use Duration.ofSeconds(...) instead.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {

            // Type-aware matchers (fully-qualified signatures, not regex)
            private final MethodMatcher implicitlyWait =
                    new MethodMatcher("org.openqa.selenium.WebDriver.Timeouts implicitlyWait(long, java.util.concurrent.TimeUnit)");

            private final MethodMatcher pageLoadTimeout =
                    new MethodMatcher("org.openqa.selenium.WebDriver.Timeouts pageLoadTimeout(long, java.util.concurrent.TimeUnit)");

            private final MethodMatcher setScriptTimeout =
                    new MethodMatcher("org.openqa.selenium.WebDriver.Timeouts setScriptTimeout(long, java.util.concurrent.TimeUnit)");

            private final MethodMatcher webDriverWaitConstructor =
                    new MethodMatcher("org.openqa.selenium.support.ui.WebDriverWait <constructor>(org.openqa.selenium.WebDriver, long)");

            // Template for Duration.ofSeconds(...) generation
            private final JavaTemplate durationTemplate =
                    JavaTemplate.builder("Duration.ofSeconds(#{any(long)})")
                            .imports("java.time.Duration")
                            .build();

            @Override
            public J.MethodInvocation visitMethodInvocation(J.MethodInvocation method, ExecutionContext ctx) {
                J.MethodInvocation m = super.visitMethodInvocation(method, ctx);

                if (implicitlyWait.matches(m) || pageLoadTimeout.matches(m) || setScriptTimeout.matches(m)) {
                    maybeAddImport("java.time.Duration");
                    maybeRemoveImport("java.util.concurrent.TimeUnit");

                    // BEFORE: implicitlyWait(10, TimeUnit.SECONDS)
                    // AFTER:  implicitlyWait(Duration.ofSeconds(10))
                    return durationTemplate.apply(
                            getCursor(),
                            m.getCoordinates().replaceArguments(),
                            m.getArguments().get(0)); // extract timeout value
                }

                return m;
            }

            @Override
            public J.NewClass visitNewClass(J.NewClass newClass, ExecutionContext ctx) {
                J.NewClass nc = super.visitNewClass(newClass, ctx);

                // Only rewrite if second arg is literal (avoid breaking complex expressions)
                if (webDriverWaitConstructor.matches(nc) && nc.getArguments().get(1) instanceof J.Literal) {
                    maybeAddImport("java.time.Duration");

                    // BEFORE: new WebDriverWait(driver, 10)
                    // AFTER:  new WebDriverWait(driver, Duration.ofSeconds(10))
                    return durationTemplate.apply(
                            getCursor(),
                            nc.getArguments().get(1).getCoordinates().replace(),
                            nc.getArguments().get(1));
                }

                return nc;
            }
        };
    }
}
