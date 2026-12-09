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

package ee.jakarta.tck.persistence.jpa32.cachemodes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;

import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ee.jakarta.tck.persistence.common.DriverManagerConnection;
import ee.jakarta.tck.persistence.common.PMClientBase;
import jakarta.persistence.CacheRetrieveMode;
import jakarta.persistence.CacheStoreMode;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;

/**
 * Tests the effect of the cache retrieve mode and the cache store mode when
 * they are set on the {@code EntityManager} and on a query, and the rule that
 * a mode set on a query takes precedence over the mode of the
 * {@code EntityManager}.
 * <p>
 * The tests only run when second-level caching is supported. They use the
 * {@code @Cacheable} entity {@link CacheItem} with
 * {@code shared-cache-mode} {@code ENABLE_SELECTIVE}.
 * <p>
 * Only behavior that the specification requires is verified. With
 * {@code CacheRetrieveMode.USE} data <em>may</em> be read from the cache, and
 * with {@code CacheStoreMode.USE} data <em>may</em> be stored in the cache, so
 * no test asserts either. {@code CacheRetrieveMode.BYPASS} requires the data
 * to be read from the database, {@code CacheStoreMode.BYPASS} requires that
 * the data is not stored in the cache, and {@code CacheStoreMode.REFRESH}
 * requires that it is stored.
 * <p>
 * To observe the cache retrieve mode, the row of a cached entity is changed
 * with plain JDBC, so that the cache no longer matches the database. A read
 * with {@code BYPASS} must then see the new value. The cache store mode is
 * observed with {@code Cache.contains()} after the cache has been evicted.
 */
public class Jpa32CacheModesClient extends PMClientBase {

    private static final int ID = 1;
    private static final int ORIGINAL_QUANTITY = 10;
    private static final int CHANGED_QUANTITY = 20;

    public JavaArchive createDeployment() throws Exception {
        String packageName = Jpa32CacheModesClient.class.getPackageName();
        String[] classes = {packageName + ".CacheItem"};
        return createDeploymentJar("jpa_jpa32_cachemodes.jar", packageName, classes,
                PERSISTENCE_XML, new String[0]);
    }

    @BeforeEach
    public void setup() throws Exception {
        super.setup();
        assumeTrue(cachingSupported, "Second-level caching is not supported");
        createDeployment();
        removeTestData();
    }

    // ------------------------------------------------------------------
    // Cache retrieve mode
    // ------------------------------------------------------------------

    /**
     * Tests that {@code EntityManager.setCacheRetrieveMode(BYPASS)} causes
     * {@code find()} to read the entity from the database instead of from
     * the cache.
     */
    @Test
    public void cacheRetrieveModeEntityManagerBypassFindTest() throws Exception {
        createCachedItem();
        changeQuantityInDatabase();

        getEntityManager().setCacheRetrieveMode(CacheRetrieveMode.BYPASS);
        CacheItem item = getEntityManager().find(CacheItem.class, ID);
        assertEquals(CHANGED_QUANTITY, item.getQuantity().intValue());
    }

    /**
     * Tests that {@code EntityManager.setCacheRetrieveMode(BYPASS)} causes a
     * query to return the state in the database instead of the cached state.
     */
    @Test
    public void cacheRetrieveModeEntityManagerBypassQueryTest() throws Exception {
        createCachedItem();
        changeQuantityInDatabase();

        getEntityManager().setCacheRetrieveMode(CacheRetrieveMode.BYPASS);
        CacheItem item = itemQuery().getSingleResult();
        assertEquals(CHANGED_QUANTITY, item.getQuantity().intValue());
    }

    /**
     * Tests that {@code TypedQuery.setCacheRetrieveMode(BYPASS)} causes the
     * query to return the state in the database instead of the cached state,
     * when the cache retrieve mode of the {@code EntityManager} is the
     * default.
     */
    @Test
    public void cacheRetrieveModeQueryBypassTest() throws Exception {
        createCachedItem();
        changeQuantityInDatabase();

        CacheItem item = itemQuery().setCacheRetrieveMode(CacheRetrieveMode.BYPASS).getSingleResult();
        assertEquals(CHANGED_QUANTITY, item.getQuantity().intValue());
    }

    /**
     * Tests that a cache retrieve mode of {@code BYPASS} set on a query takes
     * precedence over a cache retrieve mode of {@code USE} set on the
     * {@code EntityManager}.
     */
    @Test
    public void cacheRetrieveModeQueryBypassOverridesEntityManagerUseTest() throws Exception {
        createCachedItem();
        changeQuantityInDatabase();

        getEntityManager().setCacheRetrieveMode(CacheRetrieveMode.USE);
        CacheItem item = itemQuery().setCacheRetrieveMode(CacheRetrieveMode.BYPASS).getSingleResult();
        assertEquals(CHANGED_QUANTITY, item.getQuantity().intValue());
    }

    // ------------------------------------------------------------------
    // Cache store mode
    // ------------------------------------------------------------------

    /**
     * Tests that {@code EntityManager.setCacheStoreMode(BYPASS)} prevents an
     * entity read by a query from being stored in the cache.
     */
    @Test
    public void cacheStoreModeEntityManagerBypassTest() throws Exception {
        createEvictedItem();

        getEntityManager().setCacheStoreMode(CacheStoreMode.BYPASS);
        assertEquals(ORIGINAL_QUANTITY, itemQuery().getSingleResult().getQuantity().intValue());
        assertFalse(isCached());
    }

    /**
     * Tests that {@code EntityManager.setCacheStoreMode(REFRESH)} causes an
     * entity read by a query to be stored in the cache.
     */
    @Test
    public void cacheStoreModeEntityManagerRefreshTest() throws Exception {
        createEvictedItem();

        getEntityManager().setCacheStoreMode(CacheStoreMode.REFRESH);
        assertEquals(ORIGINAL_QUANTITY, itemQuery().getSingleResult().getQuantity().intValue());
        assertTrue(isCached());
    }

    /**
     * Tests that {@code TypedQuery.setCacheStoreMode(BYPASS)} prevents an
     * entity read by the query from being stored in the cache.
     */
    @Test
    public void cacheStoreModeQueryBypassTest() throws Exception {
        createEvictedItem();

        assertEquals(ORIGINAL_QUANTITY,
                itemQuery().setCacheStoreMode(CacheStoreMode.BYPASS).getSingleResult().getQuantity().intValue());
        assertFalse(isCached());
    }

    /**
     * Tests that {@code TypedQuery.setCacheStoreMode(REFRESH)} causes an
     * entity read by the query to be stored in the cache.
     */
    @Test
    public void cacheStoreModeQueryRefreshTest() throws Exception {
        createEvictedItem();

        assertEquals(ORIGINAL_QUANTITY,
                itemQuery().setCacheStoreMode(CacheStoreMode.REFRESH).getSingleResult().getQuantity().intValue());
        assertTrue(isCached());
    }

    /**
     * Tests that a cache store mode of {@code BYPASS} set on a query takes
     * precedence over a cache store mode of {@code USE} set on the
     * {@code EntityManager}.
     */
    @Test
    public void cacheStoreModeQueryBypassOverridesEntityManagerUseTest() throws Exception {
        createEvictedItem();

        getEntityManager().setCacheStoreMode(CacheStoreMode.USE);
        assertEquals(ORIGINAL_QUANTITY,
                itemQuery().setCacheStoreMode(CacheStoreMode.BYPASS).getSingleResult().getQuantity().intValue());
        assertFalse(isCached());
    }

    /**
     * Tests that a cache store mode of {@code REFRESH} set on a query takes
     * precedence over a cache store mode of {@code BYPASS} set on the
     * {@code EntityManager}.
     */
    @Test
    public void cacheStoreModeQueryRefreshOverridesEntityManagerBypassTest() throws Exception {
        createEvictedItem();

        getEntityManager().setCacheStoreMode(CacheStoreMode.BYPASS);
        assertEquals(ORIGINAL_QUANTITY,
                itemQuery().setCacheStoreMode(CacheStoreMode.REFRESH).getSingleResult().getQuantity().intValue());
        assertTrue(isCached());
    }

    /**
     * Tests that a cache store mode of {@code BYPASS} set on a query takes
     * precedence over a cache store mode of {@code REFRESH} set on the
     * {@code EntityManager}.
     */
    @Test
    public void cacheStoreModeQueryBypassOverridesEntityManagerRefreshTest() throws Exception {
        createEvictedItem();

        getEntityManager().setCacheStoreMode(CacheStoreMode.REFRESH);
        assertEquals(ORIGINAL_QUANTITY,
                itemQuery().setCacheStoreMode(CacheStoreMode.BYPASS).getSingleResult().getQuantity().intValue());
        assertFalse(isCached());
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private TypedQuery<CacheItem> itemQuery() {
        return getEntityManager()
                .createQuery("SELECT i FROM Jpa32CacheItem i WHERE i.id = :id", CacheItem.class)
                .setParameter("id", ID);
    }

    private boolean isCached() {
        return getEntityManagerFactory().getCache().contains(CacheItem.class, ID);
    }

    /**
     * Persists the item, then reads it with {@code CacheStoreMode.REFRESH},
     * which requires the provider to store it in the cache, so that it is in
     * the cache and not in the persistence context.
     */
    private void createCachedItem() {
        persistItem();
        getEntityManager().clear();
        getEntityManagerFactory().getCache().evictAll();
        // REFRESH requires the provider to store the entity in the cache
        getEntityManager().find(CacheItem.class, ID, CacheStoreMode.REFRESH);
        getEntityManager().clear();
        assertTrue(isCached(), "The item should be in the cache before the test starts");
    }

    /**
     * Persists the item, and makes sure that it is in neither the cache nor
     * the persistence context.
     */
    private void createEvictedItem() {
        persistItem();
        getEntityManager().clear();
        getEntityManagerFactory().getCache().evictAll();
        assertFalse(isCached(), "The item should not be in the cache before the test starts");
    }

    private void persistItem() {
        EntityTransaction transaction = getEntityTransaction();
        transaction.begin();
        getEntityManager().persist(new CacheItem(ID, ORIGINAL_QUANTITY));
        transaction.commit();
    }

    /**
     * Changes the row with JDBC, so that the cache is not aware of the change.
     */
    private void changeQuantityInDatabase() throws Exception {
        try (Connection connection = new DriverManagerConnection().getConnection(myProps);
                PreparedStatement statement = connection
                        .prepareStatement("UPDATE JPA32_CACHE_ITEM SET QUANTITY = ? WHERE ID = ?")) {
            statement.setInt(1, CHANGED_QUANTITY);
            statement.setInt(2, ID);
            assertEquals(1, statement.executeUpdate());
        }
    }
}
