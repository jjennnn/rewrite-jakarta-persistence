/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright Red Hat Inc. and Hibernate Authors
 */
package org.hibernate.openrewrite;

import org.junit.jupiter.api.Test;
import org.openrewrite.DocumentExample;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

import static org.openrewrite.xml.Assertions.xml;

/**
 * Tests for UpdatePersistenceXmlVersion recipe.
 *
 * <p>Each test supplies a before/after XML string to {@code xml()}.
 * The framework parses both, runs the recipe on the before-LST,
 * and asserts it produces the after-LST.
 */
class UpdatePersistenceXmlVersionTest implements RewriteTest {

    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new UpdatePersistenceXmlVersion());
    }

    /**
     * Case 1 — Full JPA 3.0 header is updated to JPA 4.0.
     * Canonical example shown in generated recipe docs.
     */
    @DocumentExample
    @Test
    void updatesPersistenceXmlFromJpa30() {
        rewriteRun(
                xml(
                        //language=xml
                        """
                        <?xml version="1.0" encoding="UTF-8"?>
                        <persistence version="3.0"
                                     xmlns="https://jakarta.ee/xml/ns/persistence"
                                     xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                                     xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence https://jakarta.ee/xml/ns/persistence/persistence_3_0.xsd">
                            <persistence-unit name="my-unit" transaction-type="JTA">
                            </persistence-unit>
                        </persistence>
                        """,
                        //language=xml
                        """
                        <?xml version="1.0" encoding="UTF-8"?>
                        <persistence version="4.0"
                                     xmlns="https://jakarta.ee/xml/ns/persistence"
                                     xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                                     xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence https://jakarta.ee/xml/ns/persistence/persistence_4_0.xsd">
                            <persistence-unit name="my-unit" transaction-type="JTA">
                            </persistence-unit>
                        </persistence>
                        """
                )
        );
    }

    /**
     * Case 2 — JPA 3.2 header (version + schemaLocation) is updated to 4.0.
     */
    @Test
    void updatesPersistenceXmlFromJpa32() {
        rewriteRun(
                xml(
                        //language=xml
                        """
                        <?xml version="1.0" encoding="UTF-8"?>
                        <persistence version="3.2"
                                     xmlns="https://jakarta.ee/xml/ns/persistence"
                                     xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                                     xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence https://jakarta.ee/xml/ns/persistence/persistence_3_2.xsd">
                            <persistence-unit name="my-unit" transaction-type="RESOURCE_LOCAL">
                            </persistence-unit>
                        </persistence>
                        """,
                        //language=xml
                        """
                        <?xml version="1.0" encoding="UTF-8"?>
                        <persistence version="4.0"
                                     xmlns="https://jakarta.ee/xml/ns/persistence"
                                     xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                                     xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence https://jakarta.ee/xml/ns/persistence/persistence_4_0.xsd">
                            <persistence-unit name="my-unit" transaction-type="RESOURCE_LOCAL">
                            </persistence-unit>
                        </persistence>
                        """
                )
        );
    }

    /**
     * Case 3 — Already on 4.0: recipe must be a no-op (no before/after difference).
     */
    @Test
    void noOpWhenAlreadyJpa40() {
        rewriteRun(
                xml(
                        //language=xml
                        """
                        <?xml version="1.0" encoding="UTF-8"?>
                        <persistence version="4.0"
                                     xmlns="https://jakarta.ee/xml/ns/persistence"
                                     xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                                     xsi:schemaLocation="https://jakarta.ee/xml/ns/persistence https://jakarta.ee/xml/ns/persistence/persistence_4_0.xsd">
                            <persistence-unit name="my-unit" transaction-type="JTA">
                            </persistence-unit>
                        </persistence>
                        """
                )
        );
    }

    /**
     * Case 4 — Only the version attribute is present (minimal header); still updated.
     */
    @Test
    void updateVersionOnlyAttribute() {
        rewriteRun(
                xml(
                        //language=xml
                        """
                        <?xml version="1.0" encoding="UTF-8"?>
                        <persistence version="3.0">
                            <persistence-unit name="my-unit">
                            </persistence-unit>
                        </persistence>
                        """,
                        //language=xml
                        """
                        <?xml version="1.0" encoding="UTF-8"?>
                        <persistence version="4.0">
                            <persistence-unit name="my-unit">
                            </persistence-unit>
                        </persistence>
                        """
                )
        );
    }
}
