/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright Red Hat Inc. and Hibernate Authors
 */
package org.hibernate.openrewrite;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

import static org.openrewrite.java.Assertions.java;

/**
 * Verifies the project scaffold is correct:
 * - the test framework resolves
 * - Jakarta. persistence types resolve from the classpath
 * - a no-change test passes (no recipe applied yet)
 *
 * Production recipe code starts Week 2.
 */
class SanityTest implements RewriteTest {

    @Override
    public void defaults(RecipeSpec spec) {
        spec
            // No real recipe yet — do-nothing visitor
            .recipe(RewriteTest.toRecipe(() -> new org.openrewrite.java.JavaIsoVisitor<>() {}))
            .parser(JavaParser.fromJavaVersion()
                .logCompilationWarningsAndErrors(true)
                // Tells OpenRewrite where to find jakarta.persistence.* types
                .classpath("jakarta.persistence-api"));
    }

    /**
     * SELECT @NamedQuery must never be changed by our future recipe.
     * Single argument to java() = no change expected.
     */
    @Test
    void selectNamedQueryIsNotChanged() {
        rewriteRun(
            //language=java
            java(
                """
                import jakarta.persistence.Entity;
                import jakarta.persistence.Id;
                import jakarta.persistence.NamedQuery;

                @NamedQuery(name = "Book.findAll", query = "select b from Book b")
                @Entity
                class Book {
                    @Id Long id;
                }
                """
            )
        );
    }

    /**
     * DML @NamedQuery will become @NamedStatement in Week 2.
     * For now just confirm OpenRewrite can parse it without errors.
     */
    @Test
    void dmlNamedQueryParses() {
        rewriteRun(
            //language=java
            java(
                """
                import jakarta.persistence.Entity;
                import jakarta.persistence.Id;
                import jakarta.persistence.NamedQuery;

                @NamedQuery(name = "Book.deleteOld",
                            query = "delete from Book where year < 2000")
                @Entity
                class Book {
                    @Id Long id;
                }
                """
            )
        );
    }
}
