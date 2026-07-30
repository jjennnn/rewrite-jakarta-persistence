/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright Red Hat Inc. and Hibernate Authors
 */
package org.hibernate.openrewrite;

import org.junit.jupiter.api.Test;
import org.openrewrite.DocumentExample;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

import static org.openrewrite.java.Assertions.java;

/**
 * Tests for MigrateEntityManagerGetDelegate recipe.
 */
class MigrateEntityManagerGetDelegateTest implements RewriteTest {

    @Override
    public void defaults(RecipeSpec spec) {
        spec
                .recipe(new MigrateEntityManagerGetDelegate())
                .parser(org.openrewrite.java.JavaParser.fromJavaVersion()
                        .logCompilationWarningsAndErrors(true)
                        .classpath("jakarta.persistence-api"));
    }

    /**
     * Case 1 — Simple assignment: getDelegate() result stored in a variable.
     * Canonical example for generated recipe docs.
     */
    @DocumentExample
    @Test
    void getdelegateInAssignmentReplacedWithUnwrap() {
        rewriteRun(
                //language=java
                java(
                        """
                        import jakarta.persistence.EntityManager;
                        
                        class MyService {
                            void method(EntityManager em) {
                                Object delegate = em.getDelegate();
                            }
                        }
                        """,
                        """
                        import jakarta.persistence.EntityManager;
                        
                        class MyService {
                            void method(EntityManager em) {
                                Object delegate = em.unwrap(Object.class);
                            }
                        }
                        """
                )
        );
    }

    /**
     * Case 2 — Result is cast before use.
     */
    @Test
    void getdelegateWithCastReplacedWithUnwrap() {
        rewriteRun(
                //language=java
                java(
                        """
                        import jakarta.persistence.EntityManager;
                        
                        class MyService {
                            void method(EntityManager em) {
                                Object delegate = (Object) em.getDelegate();
                            }
                        }
                        """,
                        """
                        import jakarta.persistence.EntityManager;
                        
                        class MyService {
                            void method(EntityManager em) {
                                Object delegate = (Object) em.unwrap(Object.class);
                            }
                        }
                        """
                )
        );
    }

    /**
     * Case 3 — Return statement: getDelegate() returned directly from a method.
     */
    @Test
    void getdelegateInReturnStatementReplacedWithUnwrap() {
        rewriteRun(
                //language=java
                java(
                        """
                        import jakarta.persistence.EntityManager;
                        
                        class MyService {
                            Object getUnderlying(EntityManager em) {
                                return em.getDelegate();
                            }
                        }
                        """,
                        """
                        import jakarta.persistence.EntityManager;
                        
                        class MyService {
                            Object getUnderlying(EntityManager em) {
                                return em.unwrap(Object.class);
                            }
                        }
                        """
                )
        );
    }

    /**
     * Case 4 — No-op: a different class that also has a getDelegate() method.
     * The recipe must NOT touch it — MethodMatcher uses the fully-qualified receiver type.
     */
    @Test
    void getDelegateOnNonEntityManagerIsNotChanged() {
        rewriteRun(
                //language=java
                java(
                        """
                        class OtherManager {
                            Object getDelegate() { return this; }
                        
                            void method(OtherManager other) {
                                Object d = other.getDelegate();
                            }
                        }
                        """
                )
        );
    }
}
