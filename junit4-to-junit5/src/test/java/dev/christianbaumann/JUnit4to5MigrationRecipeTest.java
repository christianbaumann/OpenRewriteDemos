package dev.christianbaumann;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

import static org.openrewrite.java.Assertions.java;

class JUnit4to5MigrationRecipeTest implements RewriteTest {

    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipes(
                        new org.openrewrite.java.testing.junit5.UpdateBeforeAfterAnnotations(),
                        new org.openrewrite.java.testing.junit5.UpdateTestAnnotation(),
                        new org.openrewrite.java.testing.junit5.AssertToAssertions(),
                        new org.openrewrite.java.testing.junit5.CleanupJUnitImports()
                )
                .parser(JavaParser.fromJavaVersion()
                        .classpath("junit"));
    }

    @Test
    void migratesAnnotationsAndAssertions() {
        rewriteRun(
                java(
                        """
                        import org.junit.After;
                        import org.junit.Assert;
                        import org.junit.Before;
                        import org.junit.Test;
        
                        public class OrderTest {
        
                            @Before
                            public void setUp() {
                            }
        
                            @Test
                            public void testGetItem() {
                                Assert.assertEquals("Item should be Widget", "Widget", "Widget");
                            }
        
                            @After
                            public void tearDown() {
                            }
                        }
                        """,
                        """
                        import org.junit.jupiter.api.AfterEach;
                        import org.junit.jupiter.api.Assertions;
                        import org.junit.jupiter.api.BeforeEach;
                        import org.junit.jupiter.api.Test;

                        public class OrderTest {

                            @BeforeEach
                            public void setUp() {
                            }

                            @Test
                            public void testGetItem() {
                                Assertions.assertEquals("Widget", "Widget", "Item should be Widget");
                            }

                            @AfterEach
                            public void tearDown() {
                            }
                        }
                        """
                )
        );
    }

    @Test
    void migratesExpectedExceptionToAssertThrows() {
        rewriteRun(
                spec -> spec.recipes(
                                new org.openrewrite.java.testing.junit5.UpdateTestAnnotation(),
                                new org.openrewrite.java.testing.junit5.ExpectedExceptionToAssertThrows(),
                                new org.openrewrite.java.testing.junit5.CleanupJUnitImports()
                        )
                        .parser(JavaParser.fromJavaVersion()
                                .classpath("junit")),
                java(
                        """
                        import org.junit.Test;
        
                        public class ExceptionTest {
        
                            @Test(expected = IllegalArgumentException.class)
                            public void testThrows() {
                                throw new IllegalArgumentException("boom");
                            }
                        }
                        """,
                        """
                        import org.junit.jupiter.api.Test;

                        import static org.junit.jupiter.api.Assertions.assertThrows;

                        public class ExceptionTest {

                            @Test
                            public void testThrows() {
                                assertThrows(IllegalArgumentException.class, () -> {
                                    throw new IllegalArgumentException("boom");
                                });
                            }
                        }
                        """
                )
        );
    }
}
