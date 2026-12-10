/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v. 2.0, which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the
 * Eclipse Public License v. 2.0 are satisfied: GNU General Public License,
 * version 2 with the GNU Classpath Exception, which is available at
 * https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 */

package ee.jakarta.tck.persistence.jpa32.enumeratedvalue;

import ee.jakarta.tck.persistence.common.PMClientBase;
import jakarta.persistence.EntityTransaction;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class Jpa32EnumeratedValueClient extends PMClientBase {

    public JavaArchive createDeployment() throws Exception {
        String packageName = Jpa32EnumeratedValueClient.class.getPackageName();
        String[] classes = {
                packageName + ".EnumeratedValueBook",
                packageName + ".BookStatus",
                packageName + ".EnumeratedValueIntBook",
                packageName + ".BookCondition"
        };
        return createDeploymentJar("jpa_jpa32_enumeratedvalue.jar", packageName, classes);
    }

    @BeforeEach
    public void setup() throws Exception {
        super.setup();
        createDeployment();
        removeTestData();
        createTestData();
    }

    /**
     * Tests Jakarta Persistence 3.2 {@code @EnumeratedValue} support. The test
     * verifies that an enum value is persisted using the enum field annotated as
     * the database value and that the entity attribute is restored as the enum
     * constant when read back.
     */
    @Test
    public void enumeratedValueTest() {
        EnumeratedValueBook book = getEntityManager().find(EnumeratedValueBook.class, 1);
        assertNotNull(book);
        assertEquals(BookStatus.PUBLISHED, book.getStatus());

        String storedStatus = getEntityManager()
                .createNamedQuery(EnumeratedValueBook.QUERY_STATUS_CODE, String.class)
                .getSingleResult();
        assertEquals(BookStatus.PUBLISHED.getCode(), storedStatus);
    }

    /**
     * Tests Jakarta Persistence 3.2 {@code @EnumeratedValue} with an
     * {@code int} value. The test verifies that an enum with no explicit
     * {@code @Enumerated} mapping, which defaults to {@code EnumType.ORDINAL},
     * is stored using the {@code int} field annotated as the database value,
     * including a negative value, rather than the ordinal of the enum
     * constant, and that each entity is restored with the matching enum
     * constant when read back.
     */
    @Test
    public void enumeratedValueIntTest() {
        List<?> stored = getEntityManager()
                .createNativeQuery("SELECT CONDITION_CODE FROM JPA32_ENUMERATED_VALUE_INT_BOOK ORDER BY ID")
                .getResultList();
        assertEquals(3, stored.size());
        assertEquals(BookCondition.NEW.getIntCode(), ((Number) stored.get(0)).intValue());
        assertEquals(BookCondition.USED.getIntCode(), ((Number) stored.get(1)).intValue());
        assertEquals(BookCondition.DAMAGED.getIntCode(), ((Number) stored.get(2)).intValue());

        assertEquals(BookCondition.NEW, getEntityManager().find(EnumeratedValueIntBook.class, 1).getCondition());
        assertEquals(BookCondition.USED, getEntityManager().find(EnumeratedValueIntBook.class, 2).getCondition());
        assertEquals(BookCondition.DAMAGED, getEntityManager().find(EnumeratedValueIntBook.class, 3).getCondition());
    }

    private void createTestData() {
        EntityTransaction transaction = getEntityTransaction();
        transaction.begin();
        getEntityManager().persist(new EnumeratedValueBook(1, BookStatus.PUBLISHED));
        getEntityManager().persist(new EnumeratedValueIntBook(1, BookCondition.NEW));
        getEntityManager().persist(new EnumeratedValueIntBook(2, BookCondition.USED));
        getEntityManager().persist(new EnumeratedValueIntBook(3, BookCondition.DAMAGED));
        transaction.commit();
        getEntityManager().clear();
    }
}
