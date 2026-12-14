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

package ee.jakarta.tck.persistence.jpa32.records;

import ee.jakarta.tck.persistence.common.PMClientBase;
import jakarta.persistence.EntityTransaction;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class Jpa32RecordsMultipleEmbeddedClient extends PMClientBase {

    public JavaArchive createDeployment() throws Exception {
        String packageName = Jpa32RecordsMultipleEmbeddedClient.class.getPackageName();
        String[] classes = {packageName + ".RecordSegment", packageName + ".RecordSegment$Point"};
        return createDeploymentJar("jpa_jpa32_records_multiple_embedded.jar", packageName, classes);
    }

    @BeforeEach
    public void setup() throws Exception {
        super.setup();
        createDeployment();
        removeTestData();
        createTestData();
    }

    /**
     * Tests that the columns named by {@code @AttributeOverride} on two
     * embedded attributes of the same record type are the columns used in the
     * database. A row persisted through the entity manager and a row inserted
     * with native SQL, using only the overridden column names, must both be
     * read back with each coordinate in the matching record component. A
     * persist and find round trip alone cannot detect a provider that uses
     * other column names, since it only reads back what it wrote. The
     * coordinates are distinct, so swapped or defaulted columns are detected.
     */
    @Test
    public void recordEmbeddableOverriddenColumnsTest() {
        EntityTransaction transaction = getEntityTransaction();

        transaction.begin();
        int inserted = getEntityManager()
                .createNativeStatement("INSERT INTO JPA32_RECORD_SEGMENT "
                        + "(ID, POINT_A_X, POINT_A_Y, POINT_B_X, POINT_B_Y) VALUES (?, ?, ?, ?, ?)")
                .setParameter(1, 2)
                .setParameter(2, 5)
                .setParameter(3, 6)
                .setParameter(4, 7)
                .setParameter(5, 8)
                .execute();
        transaction.commit();
        getEntityManager().clear();

        assertEquals(1, inserted);

        RecordSegment persisted = getEntityManager().find(RecordSegment.class, 1);
        assertNotNull(persisted);
        assertEquals(new RecordSegment.Point(1, 2), persisted.getPointA());
        assertEquals(new RecordSegment.Point(3, 4), persisted.getPointB());

        RecordSegment insertedWithSql = getEntityManager().find(RecordSegment.class, 2);
        assertNotNull(insertedWithSql);
        assertEquals(new RecordSegment.Point(5, 6), insertedWithSql.getPointA());
        assertEquals(new RecordSegment.Point(7, 8), insertedWithSql.getPointB());
    }

    /**
     * Tests that an embedded record attribute is {@code null} when every column
     * mapped by the embedded attribute holds a null value, as specified for
     * embeddable classes with no collection-valued persistent attributes. A row
     * is inserted with native SQL that leaves the columns of the second embedded
     * attribute null, so the result does not depend on how a provider writes a
     * null embeddable. The first embedded attribute, which has values, must
     * still be non-null.
     */
    @Test
    public void recordEmbeddableWithAllNullColumnsTest() {
        EntityTransaction transaction = getEntityTransaction();

        transaction.begin();
        int inserted = getEntityManager()
                .createNativeStatement("INSERT INTO JPA32_RECORD_SEGMENT (ID, POINT_A_X, POINT_A_Y) VALUES (?, ?, ?)")
                .setParameter(1, 3)
                .setParameter(2, 9)
                .setParameter(3, 10)
                .execute();
        transaction.commit();
        getEntityManager().clear();

        assertEquals(1, inserted);

        RecordSegment found = getEntityManager().find(RecordSegment.class, 3);
        assertNotNull(found);
        assertEquals(new RecordSegment.Point(9, 10), found.getPointA());
        assertNull(found.getPointB());
    }

    private void createTestData() {
        EntityTransaction transaction = getEntityTransaction();

        transaction.begin();
        getEntityManager().persist(new RecordSegment(1, new RecordSegment.Point(1, 2), new RecordSegment.Point(3, 4)));
        transaction.commit();
        getEntityManager().clear();
    }
}
