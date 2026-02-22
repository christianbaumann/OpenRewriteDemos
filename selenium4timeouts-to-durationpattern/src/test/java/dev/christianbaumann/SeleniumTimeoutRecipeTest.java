package dev.christianbaumann;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

import static org.openrewrite.java.Assertions.java;

/**
 * Recipe unit tests using RewriteTest framework
 *
 * Tests verify recipe transforms code correctly via before/after assertions.
 *
 * Process:
 *   - Parse "before" code → LST
 *   - Apply recipe transformation
 *   - Assert result matches "after" code exactly
 *   - Validate import management (Duration added, TimeUnit removed)
 *
 * Run: mvn test -Precipe-test
 *
 * Requires recipe-test profile for:
 *   - rewrite-test (RewriteTest framework)
 *   - rewrite-java-17 (Java parser)
 *   - Recipe from META-INF/rewrite/selenium.yml
 */
class SeleniumTimeoutRecipeTest implements RewriteTest {

    @Override
    public void defaults(RecipeSpec spec) {
        // Load recipe from META-INF/rewrite/selenium.yml (same as rewrite.yml)
        spec.recipeFromResource(
                        "/META-INF/rewrite/selenium.yml",
                        "dev.christianbaumann.UpgradeSelenium4Timeouts"
                )
                // Parser needs Selenium types on classpath
                .parser(JavaParser.fromJavaVersion()
                        .classpath("selenium-api", "selenium-support", "selenium-chrome-driver"));
    }

    @Test
    void migratesImplicitlyWaitToDuration() {
        // Verifies: arguments rewritten, imports updated
        rewriteRun(
                java(
                        // BEFORE
                        """
                        import org.openqa.selenium.WebDriver;
                        import java.util.concurrent.TimeUnit;

                        public class TimeoutTest {
                            void configure(WebDriver driver) {
                                driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);
                            }
                        }
                        """,
                        // AFTER
                        """
                        import org.openqa.selenium.WebDriver;

                        import java.time.Duration;

                        public class TimeoutTest {
                            void configure(WebDriver driver) {
                                driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
                            }
                        }
                        """
                )
        );
    }

    @Test
    void migratesPageLoadTimeoutTouration() {
        rewriteRun(
                java(
                        """
                        import org.openqa.selenium.WebDriver;
                        import java.util.concurrent.TimeUnit;

                        public class TimeoutTest {
                            void configure(WebDriver driver) {
                                driver.manage().timeouts().pageLoadTimeout(30, TimeUnit.SECONDS);
                            }
                        }
                        """,
                        """
                        import org.openqa.selenium.WebDriver;

                        import java.time.Duration;

                        public class TimeoutTest {
                            void configure(WebDriver driver) {
                                driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
                            }
                        }
                        """
                )
        );
    }

    @Test
    void migratesSetScriptTimeoutTouration() {
        // Verifies argument rewriting AND method rename (setScriptTimeout → scriptTimeout)
        rewriteRun(
                java(
                        """
                        import org.openqa.selenium.WebDriver;
                        import java.util.concurrent.TimeUnit;

                        public class TimeoutTest {
                            void configure(WebDriver driver) {
                                driver.manage().timeouts().setScriptTimeout(15, TimeUnit.SECONDS);
                            }
                        }
                        """,
                        """
                        import org.openqa.selenium.WebDriver;

                        import java.time.Duration;

                        public class TimeoutTest {
                            void configure(WebDriver driver) {
                                driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(15));
                            }
                        }
                        """
                )
        );
    }

    @Test
    void migratesWebDriverWaitConstructor() {
        // Uses visitNewClass (constructors are J.NewClass nodes, not J.MethodInvocation)
        rewriteRun(
                java(
                        """
                        import org.openqa.selenium.WebDriver;
                        import org.openqa.selenium.support.ui.WebDriverWait;

                        public class WaitTest {
                            void waitForSomething(WebDriver driver) {
                                WebDriverWait wait = new WebDriverWait(driver, 10);
                            }
                        }
                        """,
                        """
                        import org.openqa.selenium.WebDriver;
                        import org.openqa.selenium.support.ui.WebDriverWait;

                        import java.time.Duration;

                        public class WaitTest {
                            void waitForSomething(WebDriver driver) {
                                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
                            }
                        }
                        """
                )
        );
    }
}
