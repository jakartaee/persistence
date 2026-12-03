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

package ee.jakarta.tck.persistence.jpa32.version;

import ee.jakarta.tck.persistence.common.PMClientBase;
import jakarta.persistence.EntityTransaction;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class Jpa32VersionClient extends PMClientBase {

    private static final Instant INSTANT_2007 = Instant.parse("2007-04-30T15:00:00Z");
    private static final Instant INSTANT_2022 = Instant.parse("2022-04-29T15:00:00Z");
    private static final Instant INSTANT_2024 = Instant.parse("2024-04-30T15:00:00Z");

    public JavaArchive createDeployment() throws Exception {
        String packageName = Jpa32VersionClient.class.getPackageName();
        String[] classes = {
                packageName + ".LocalDateTimeVersionEntity",
                packageName + ".InstantVersionEntity"
        };
        return createDeploymentJar("jpa_jpa32_version.jar", packageName, classes);
    }

    @BeforeEach
    public void setup() throws Exception {
        super.setup();
        createDeployment();
        removeTestData();
        createTestData();
    }

    /**
     * Tests Jakarta Persistence 3.2 version attribute type additions. The test
     * verifies that {@code LocalDateTime} and {@code Instant} version attributes
     * are accepted and populated for versioned entities.
     */
    @Test
    public void localDateTimeAndInstantVersionTypesTest() {
        LocalDateTimeVersionEntity localDateTimeVersionEntity =
                getEntityManager().find(LocalDateTimeVersionEntity.class, 1);
        assertNotNull(localDateTimeVersionEntity);
        assertNotNull(localDateTimeVersionEntity.getVersion());
        assertEquals(VersionTestData.FIXED_INSTANT, localDateTimeVersionEntity.getUpdatedAt());

        InstantVersionEntity instantVersionEntity =
                getEntityManager().find(InstantVersionEntity.class, 1);
        assertNotNull(instantVersionEntity);
        assertNotNull(instantVersionEntity.getVersion());
    }

    /**
     * Tests Jakarta Persistence 3.2 {@code LocalDateTime} version attribute
     * in a query. The test verifies that entities with a {@code LocalDateTime}
     * version attribute can be selected by another attribute and ordered by
     * name, in ascending and descending order, and that the version is
     * populated on every returned entity.
     */
    @Test
    public void localDateTimeVersionQueryTest() {
        List<LocalDateTimeVersionEntity> one = getEntityManager()
                .createQuery("SELECT e FROM Jpa32LocalDateTimeVersionEntity e WHERE e.name = :name ORDER BY e.name",
                        LocalDateTimeVersionEntity.class)
                .setParameter("name", "version-query-b")
                .getResultList();

        assertEquals(1, one.size());
        assertEquals(2, one.get(0).getId());
        assertEquals("version-query-b", one.get(0).getName());
        assertNotNull(one.get(0).getVersion());

        List<LocalDateTimeVersionEntity> several = getEntityManager()
                .createQuery("SELECT e FROM Jpa32LocalDateTimeVersionEntity e "
                        + "WHERE e.name LIKE 'version-query-%' ORDER BY e.name DESC",
                        LocalDateTimeVersionEntity.class)
                .getResultList();

        assertEquals(2, several.size());
        assertEquals("version-query-c", several.get(0).getName());
        assertEquals("version-query-b", several.get(1).getName());
        several.forEach(e -> assertNotNull(e.getVersion()));
    }

    /**
     * Tests Jakarta Persistence 3.2 {@code Instant} basic type in a query
     * projection. The test verifies that an {@code Instant} attribute can be
     * selected on its own, with a {@code BETWEEN} restriction and an
     * {@code ORDER BY} clause, and that the values are returned as
     * {@code Instant} without conversion errors.
     */
    @Test
    public void instantProjectionQueryTest() {
        List<Instant> results = getEntityManager()
                .createQuery("SELECT e.updatedAt FROM Jpa32LocalDateTimeVersionEntity e "
                        + "WHERE e.id BETWEEN ?1 AND ?2 ORDER BY e.updatedAt", Instant.class)
                .setParameter(1, 10)
                .setParameter(2, 11)
                .getResultList();

        assertEquals(List.of(INSTANT_2007, INSTANT_2022), results);
    }

    /**
     * Tests Jakarta Persistence 3.2 {@code Instant} basic type as a query
     * restriction. The test verifies that {@code Instant} parameters can be
     * compared to an {@code Instant} attribute, and that the matching entity is
     * returned with the {@code Instant} value intact.
     */
    @Test
    public void instantRestrictionQueryTest() {
        List<LocalDateTimeVersionEntity> results = getEntityManager()
                .createQuery("SELECT e FROM Jpa32LocalDateTimeVersionEntity e "
                        + "WHERE e.updatedAt > ?1 AND e.updatedAt < ?2 ORDER BY e.updatedAt",
                        LocalDateTimeVersionEntity.class)
                .setParameter(1, INSTANT_2022)
                .setParameter(2, VersionTestData.FIXED_INSTANT)
                .getResultList();

        assertEquals(1, results.size());
        assertEquals(12, results.get(0).getId());
        assertEquals(INSTANT_2024, results.get(0).getUpdatedAt());
    }

    private void createTestData() {
        EntityTransaction transaction = getEntityTransaction();
        transaction.begin();
        getEntityManager().persist(new LocalDateTimeVersionEntity(1, "local-date-time",
                VersionTestData.FIXED_INSTANT));
        getEntityManager().persist(new InstantVersionEntity(1, "instant"));
        getEntityManager().persist(new LocalDateTimeVersionEntity(2, "version-query-b",
                VersionTestData.FIXED_INSTANT));
        getEntityManager().persist(new LocalDateTimeVersionEntity(3, "version-query-c",
                VersionTestData.FIXED_INSTANT));
        getEntityManager().persist(new LocalDateTimeVersionEntity(10, "instant-a", INSTANT_2007));
        getEntityManager().persist(new LocalDateTimeVersionEntity(11, "instant-b", INSTANT_2022));
        getEntityManager().persist(new LocalDateTimeVersionEntity(12, "instant-c", INSTANT_2024));
        transaction.commit();
        getEntityManager().clear();
    }
}
