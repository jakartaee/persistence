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

package ee.jakarta.tck.persistence.jpa32.uuid;

import ee.jakarta.tck.persistence.common.PMClientBase;
import jakarta.persistence.EntityTransaction;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class Jpa32UuidClient extends PMClientBase {

    public JavaArchive createDeployment() throws Exception {
        String packageName = Jpa32UuidClient.class.getPackageName();
        String[] classes = {packageName + ".UuidPrePersistEntity"};
        return createDeploymentJar("jpa_jpa32_uuid.jar", packageName, classes);
    }

    @BeforeEach
    public void setup() throws Exception {
        super.setup();
        createDeployment();
        removeTestData();
    }

    /**
     * Tests Jakarta Persistence 3.2 UUID identifier timing. The test verifies
     * that a generated UUID primary key is assigned before {@code @PrePersist}
     * callbacks run, making the generated identifier visible to the callback.
     */
    @Test
    public void uuidGeneratedIdAvailableInPrePersistTest() {
        UuidPrePersistEntity.resetPrePersistId();
        UuidPrePersistEntity entity = new UuidPrePersistEntity("uuid");

        EntityTransaction transaction = getEntityTransaction();
        transaction.begin();
        getEntityManager().persist(entity);
        getEntityManager().flush();
        assertNotNull(entity.getId());
        assertEquals(entity.getId(), UuidPrePersistEntity.getPrePersistId());
        transaction.commit();
    }

    /**
     * Tests a {@code UUID} used as a query parameter. The test verifies that
     * an entity with a generated {@code UUID} primary key can be selected by
     * comparing its id to a positional or a named {@code UUID} parameter, and
     * that a {@code UUID} that matches no row returns an empty result.
     */
    @Test
    public void uuidIdQueryParameterTest() {
        EntityTransaction transaction = getEntityTransaction();
        transaction.begin();
        UuidPrePersistEntity first = new UuidPrePersistEntity("uuid-first");
        UuidPrePersistEntity second = new UuidPrePersistEntity("uuid-second");
        getEntityManager().persist(first);
        getEntityManager().persist(second);
        transaction.commit();
        getEntityManager().clear();

        UUID firstId = first.getId();
        assertNotNull(firstId);

        List<UuidPrePersistEntity> positional = getEntityManager()
                .createQuery("SELECT e FROM Jpa32UuidPrePersistEntity e WHERE e.id = ?1",
                        UuidPrePersistEntity.class)
                .setParameter(1, firstId)
                .getResultList();
        assertEquals(1, positional.size());
        assertEquals(firstId, positional.get(0).getId());
        assertEquals("uuid-first", positional.get(0).getName());

        List<UuidPrePersistEntity> named = getEntityManager()
                .createQuery("SELECT e FROM Jpa32UuidPrePersistEntity e WHERE e.id = :id",
                        UuidPrePersistEntity.class)
                .setParameter("id", second.getId())
                .getResultList();
        assertEquals(1, named.size());
        assertEquals("uuid-second", named.get(0).getName());

        List<UuidPrePersistEntity> none = getEntityManager()
                .createQuery("SELECT e FROM Jpa32UuidPrePersistEntity e WHERE e.id = ?1",
                        UuidPrePersistEntity.class)
                .setParameter(1, UUID.randomUUID())
                .getResultList();
        assertTrue(none.isEmpty());
    }
}
