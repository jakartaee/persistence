/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation.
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
package ee.jakarta.tck.persistence.jpa32.thisexpression;

import java.lang.System.Logger;
import java.util.List;

import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ee.jakarta.tck.persistence.common.PMClientBase;

/**
 * Tests covering Jakarta Persistence 3.2 query additions for THIS and ID(THIS)
 * expressions in JPQL.
 */
public class Jpa32ThisExpressionClient extends PMClientBase {

    private static final Logger logger = (Logger) System.getLogger(Jpa32ThisExpressionClient.class.getName());

    public Jpa32ThisExpressionClient() {
    }

    public JavaArchive createDeployment() throws Exception {
        String pkgNameWithoutSuffix = Jpa32ThisExpressionClient.class.getPackageName();
        String pkgName = pkgNameWithoutSuffix + ".";
        String[] classes = {
            pkgName + "Person", pkgName + "Prime", pkgName + "Vehicle",
            pkgName + "Store", pkgName + "Receipt", pkgName + "Triangle",
            pkgName + "Product", pkgName + "City"
        };
        return createDeploymentJar("jpa_jpa32_thisexpression.jar", pkgNameWithoutSuffix, classes);
    }

    @BeforeEach
    public void setup() throws Exception {
        logger.log(Logger.Level.TRACE, "setup");
        try {
            super.setup();
            createDeployment();
        } catch (Exception e) {
            throw new Exception("Setup failed:", e);
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 JPQL {@code UPDATE} statement using {@code ID(THIS)}
     * in the {@code WHERE} clause with the identification variable omitted. The test
     * verifies that the entity matching the primary key is updated correctly.
     */
    @Test
    public void testUpdateWhereIdThis() throws Exception {
        boolean pass = false;
        try {
            getEntityTransaction().begin();
            getEntityManager().persist(Person.of(111111111L, "John", "Jacobs"));
            getEntityTransaction().commit();

            getEntityTransaction().begin();
            getEntityManager()
                .createQuery("UPDATE Person SET firstName=:newFirstName WHERE id(this)=:ssn")
                .setParameter("newFirstName", "Jack")
                .setParameter("ssn", 111111111L)
                .executeUpdate();
            getEntityTransaction().commit();

            // Bulk UPDATE bypasses the first-level cache; clear it before re-reading
            getEntityManager().clear();
            getEntityTransaction().begin();
            Person result = getEntityManager()
                .createQuery("SELECT p FROM Person p WHERE p.ssnId = :ssn", Person.class)
                .setParameter("ssn", 111111111L)
                .getSingleResult();
            getEntityTransaction().commit();

            if (!"Jack".equals(result.getFirstName())) {
                logger.log(Logger.Level.ERROR, "Expected firstName Jack, got: " + result.getFirstName());
            } else if (!"Jacobs".equals(result.getLastName())) {
                logger.log(Logger.Level.ERROR, "Expected lastName Jacobs, got: " + result.getLastName());
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testUpdateWhereIdThis failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testUpdateWhereIdThis failed");
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 {@code ID(THIS)} expression in both {@code SELECT}
     * and {@code WHERE} clauses when an explicit identification variable is declared.
     * The test verifies that primary keys are correctly extracted and matched in disjunctions.
     */
    @Test
    public void testSelectAndWhereIdThisWithExplicitVariable() throws Exception {
        boolean pass = false;
        try {
            getEntityTransaction().begin();
            getEntityManager().persist(Prime.of(2, "II", "two"));
            getEntityManager().persist(Prime.of(3, "III", "three"));
            getEntityManager().persist(Prime.of(5, "V", "five"));
            getEntityManager().persist(Prime.of(7, "VII", "seven"));
            getEntityTransaction().commit();

            getEntityTransaction().begin();
            List<Long> ids = getEntityManager()
                .createQuery("SELECT ID(THIS) FROM Prime o WHERE (o.name = :numberName "
                        + "OR :numeral = o.romanNumeral OR o.hex = :hex OR ID(THIS) = :num) "
                        + "ORDER BY o.numberId", Long.class)
                .setParameter("numberName", "two")
                .setParameter("numeral", "III")
                .setParameter("hex", "5")
                .setParameter("num", 7L)
                .getResultList();
            getEntityTransaction().commit();

            if (ids.size() != 4) {
                logger.log(Logger.Level.ERROR, "Expected 4 results, got: " + ids.size());
            } else if (ids.get(0) != 2L || ids.get(1) != 3L || ids.get(2) != 5L || ids.get(3) != 7L) {
                logger.log(Logger.Level.ERROR, "Expected ids 2, 3, 5, 7, got: " + ids);
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testSelectAndWhereIdThisWithExplicitVariable failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testSelectAndWhereIdThisWithExplicitVariable failed");
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 {@code ID(THIS)} expression in {@code SELECT},
     * {@code WHERE}, and {@code ORDER BY} clauses with the identification variable omitted.
     * The test verifies that primary keys are filtered and ordered properly.
     */
    @Test
    public void testSelectWhereOrderByIdThis() throws Exception {
        boolean pass = false;
        try {
            getEntityTransaction().begin();
            getEntityManager().persist(Prime.of(12, "XII", "twelve"));
            getEntityManager().persist(Prime.of(13, "XIII", "thirteen"));
            getEntityManager().persist(Prime.of(15, "XV", "fifteen"));
            getEntityManager().persist(Prime.of(17, "XVII", "seventeen"));
            getEntityTransaction().commit();

            getEntityTransaction().begin();
            List<Long> ids = getEntityManager()
                .createQuery("SELECT ID(THIS) FROM Prime WHERE ID(THIS) < ?1 AND ID(THIS) > ?2 "
                        + "ORDER BY ID(THIS) DESC", Long.class)
                .setParameter(1, 17L)
                .setParameter(2, 10L)
                .getResultList();
            getEntityTransaction().commit();

            if (ids.size() != 3) {
                logger.log(Logger.Level.ERROR, "Expected 3 results, got: " + ids.size());
            } else if (ids.get(0) != 15L || ids.get(1) != 13L || ids.get(2) != 12L) {
                logger.log(Logger.Level.ERROR, "Expected ids 15, 13, 12 in descending order, got: " + ids);
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testSelectWhereOrderByIdThis failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testSelectWhereOrderByIdThis failed");
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 JPQL string function with {@code ID(THIS)} as its argument
     * in the {@code WHERE} clause. The test verifies that functions like {@code LOWER(ID(THIS))}
     * execute and filter entities properly.
     */
    @Test
    public void testWhereFunctionWithIdThis() throws Exception {
        boolean pass = false;
        try {
            getEntityTransaction().begin();
            getEntityManager().persist(Vehicle.of("V1234", "Toyota Corolla", "Blue"));
            getEntityManager().persist(Vehicle.of("V5678", "Honda Civic", "Red"));
            getEntityTransaction().commit();

            getEntityTransaction().begin();
            Vehicle result = getEntityManager()
                .createQuery("FROM Vehicle WHERE LOWER(ID(THIS)) = ?1", Vehicle.class)
                .setParameter(1, "v1234")
                .getSingleResult();
            getEntityTransaction().commit();

            if (!"V1234".equals(result.getId())) {
                logger.log(Logger.Level.ERROR, "Expected id V1234, got: " + result.getId());
            } else if (!"Toyota Corolla".equals(result.getModel())) {
                logger.log(Logger.Level.ERROR, "Expected model Toyota Corolla, got: " + result.getModel());
            } else if (!"Blue".equals(result.getColor())) {
                logger.log(Logger.Level.ERROR, "Expected color Blue, got: " + result.getColor());
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testWhereFunctionWithIdThis failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testWhereFunctionWithIdThis failed");
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 JPQL {@code DELETE} statement comparing an attribute
     * qualified with {@code this.} using a relational operator. The test verifies that only
     * matching rows are deleted.
     */
    @Test
    public void testDeleteWhereThisAttributeComparison() throws Exception {
        boolean pass = false;
        try {
            long when = 20220429L;

            getEntityTransaction().begin();
            getEntityManager().persist(Store.of(20220429L, "Billy", 12L));
            getEntityManager().persist(Store.of(20240512L, "Bobby", 9L));
            getEntityTransaction().commit();

            getEntityTransaction().begin();
            int count = getEntityManager()
                .createQuery("DELETE FROM Store WHERE this.orderTimestamp>:when")
                .setParameter("when", when)
                .executeUpdate();
            getEntityTransaction().commit();

            // Bulk DELETE bypasses the first-level cache; clear it before re-reading
            getEntityManager().clear();
            getEntityTransaction().begin();
            List<Store> remaining = getEntityManager()
                .createQuery("SELECT s FROM Store s", Store.class)
                .getResultList();
            getEntityTransaction().commit();

            if (count != 1) {
                logger.log(Logger.Level.ERROR, "Expected 1 deleted row, got: " + count);
            } else if (remaining.size() != 1 || remaining.get(0).getPurchaseId() != 12L) {
                logger.log(Logger.Level.ERROR, "Expected only purchase 12 to remain, got: " + remaining.size() + " rows");
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testDeleteWhereThisAttributeComparison failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testDeleteWhereThisAttributeComparison failed");
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 JPQL {@code DELETE} statement comparing a numeric
     * attribute qualified with {@code this.} using {@code <}. The test verifies that only
     * matching rows are removed.
     */
    @Test
    public void testDeleteWhereThisNumericComparison() throws Exception {
        boolean pass = false;
        try {
            getEntityTransaction().begin();
            getEntityManager().persist(Receipt.of(12L, "Billy", 12.5f));
            getEntityManager().persist(Receipt.of(13L, "Bobby", 9.75f));
            getEntityTransaction().commit();

            getEntityTransaction().begin();
            int count = getEntityManager()
                .createQuery("DELETE FROM Receipt WHERE this.total < :max")
                .setParameter("max", 10.00f)
                .executeUpdate();
            getEntityTransaction().commit();

            // Bulk DELETE bypasses the first-level cache; clear it before re-reading
            getEntityManager().clear();
            getEntityTransaction().begin();
            List<Receipt> remaining = getEntityManager()
                .createQuery("SELECT r FROM Receipt r", Receipt.class)
                .getResultList();
            getEntityTransaction().commit();

            if (count != 1) {
                logger.log(Logger.Level.ERROR, "Expected 1 deleted row, got: " + count);
            } else if (remaining.size() != 1 || remaining.get(0).getPurchaseId() != 12L) {
                logger.log(Logger.Level.ERROR, "Expected only purchase 12 to remain, got: " + remaining.size() + " rows");
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testDeleteWhereThisNumericComparison failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testDeleteWhereThisNumericComparison failed");
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 JPQL {@code UPDATE} statement qualifying attributes in
     * both {@code SET} and {@code WHERE} clauses with {@code this.}. The test verifies that
     * the targeted entity attributes are updated while leaving non-matching entities unchanged.
     */
    @Test
    public void testUpdateSetAndWhereThisAttributes() throws Exception {
        boolean pass = false;
        try {
            getEntityTransaction().begin();
            getEntityManager().persist(Triangle.of(1, 13, 84, 85));
            getEntityManager().persist(Triangle.of(2, 3, 4, 5));
            getEntityTransaction().commit();

            getEntityTransaction().begin();
            getEntityManager()
                .createQuery("UPDATE Triangle SET this.sideA=?2, this.perimeter=?3 WHERE this.distinctKey=?1")
                .setParameter(1, 1)
                .setParameter(2, 36)
                .setParameter(3, (short) 205)
                .executeUpdate();
            getEntityTransaction().commit();

            // Bulk UPDATE bypasses the first-level cache; clear it before re-reading
            getEntityManager().clear();
            getEntityTransaction().begin();
            Triangle updated = getEntityManager()
                .createQuery("SELECT t FROM Triangle t WHERE t.distinctKey = ?1", Triangle.class)
                .setParameter(1, 1)
                .getSingleResult();
            Triangle untouched = getEntityManager()
                .createQuery("SELECT t FROM Triangle t WHERE t.distinctKey = ?1", Triangle.class)
                .setParameter(1, 2)
                .getSingleResult();
            getEntityTransaction().commit();

            if (updated.getPerimeter() != 205) {
                logger.log(Logger.Level.ERROR, "Expected perimeter 205, got: " + updated.getPerimeter());
            } else if (updated.getSideA() != 36) {
                logger.log(Logger.Level.ERROR, "Expected sideA 36, got: " + updated.getSideA());
            } else if (untouched.getPerimeter() != 12) {
                logger.log(Logger.Level.ERROR, "The non-matching entity must not be modified, perimeter: "
                        + untouched.getPerimeter());
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testUpdateSetAndWhereThisAttributes failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testUpdateSetAndWhereThisAttributes failed");
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 JPQL {@code DELETE} statement applying the {@code LIKE}
     * predicate to an attribute qualified with {@code this.}. The test verifies that only
     * entities matching the pattern are deleted.
     */
    @Test
    public void testDeleteWhereThisAttributeLike() throws Exception {
        boolean pass = false;
        try {
            getEntityTransaction().begin();
            getEntityManager().persist(Product.of("deleteLikeTest-1", "Ball", 12.50f));
            getEntityManager().persist(Product.of("deleteLikeTest-2", "Skate", 15.50f));
            getEntityTransaction().commit();

            getEntityTransaction().begin();
            int count = getEntityManager()
                .createQuery("DELETE FROM Product WHERE this.name LIKE ?1")
                .setParameter(1, "B%")
                .executeUpdate();
            getEntityTransaction().commit();

            // Bulk DELETE bypasses the first-level cache; clear it before re-reading
            getEntityManager().clear();
            getEntityTransaction().begin();
            List<Product> remaining = getEntityManager()
                .createQuery("SELECT p FROM Product p", Product.class)
                .getResultList();
            getEntityTransaction().commit();

            if (count != 1) {
                logger.log(Logger.Level.ERROR, "Expected 1 deleted row, got: " + count);
            } else if (remaining.size() != 1 || !"Skate".equals(remaining.get(0).getName())) {
                logger.log(Logger.Level.ERROR, "Expected only Skate to remain, got: " + remaining.size() + " rows");
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testDeleteWhereThisAttributeLike failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testDeleteWhereThisAttributeLike failed");
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 {@code ID(THIS)} expression on an entity with a composite
     * primary key defined by an {@code @IdClass}. The test verifies that the query returns complete
     * id class instances and respects the {@code ORDER BY} clause.
     */
    @Test
    public void testSelectIdThisWithCompositeIdClass() throws Exception {
        boolean pass = false;
        try {
            getEntityTransaction().begin();
            getEntityManager().persist(City.of("Rochester", "Minnesota", 121878));
            getEntityManager().persist(City.of("Rochester", "New York", 209352));
            getEntityTransaction().commit();

            getEntityTransaction().begin();
            List<?> ids = getEntityManager()
                .createQuery("SELECT ID(THIS) FROM City WHERE (name=?1) ORDER BY population DESC")
                .setParameter(1, "Rochester")
                .getResultList();
            getEntityTransaction().commit();

            if (ids.size() != 2) {
                logger.log(Logger.Level.ERROR, "Expected 2 results, got: " + ids.size());
            } else if (!(ids.get(0) instanceof CityId) || !(ids.get(1) instanceof CityId)) {
                logger.log(Logger.Level.ERROR, "Expected CityId instances, got: " + ids.get(0).getClass().getName());
            } else if (!"New York".equals(((CityId) ids.get(0)).getStateName())
                    || !"Minnesota".equals(((CityId) ids.get(1)).getStateName())) {
                logger.log(Logger.Level.ERROR, "Expected New York then Minnesota, got: " + ids);
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testSelectIdThisWithCompositeIdClass failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testSelectIdThisWithCompositeIdClass failed");
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 {@code ID(THIS)} and {@code VERSION(THIS)} expressions
     * on an entity with a composite primary key. The test verifies that {@code ID(THIS)} can
     * be compared with an {@code @IdClass} parameter instance in the {@code WHERE} clause.
     */
    @Test
    public void testWhereIdThisWithCompositeIdClassParameter() throws Exception {
        boolean pass = false;
        try {
            getEntityTransaction().begin();
            getEntityManager().persist(City.of("Rochester", "Minnesota", 121878));
            getEntityManager().persist(City.of("Rochester", "New York", 209352));
            getEntityTransaction().commit();

            getEntityTransaction().begin();
            long version1 = getEntityManager()
                .createQuery("SELECT VERSION(c) FROM City c WHERE ID(c) = ?1", Long.class)
                .setParameter(1, new CityId("Rochester", "Minnesota"))
                .getSingleResult();
            long version2 = getEntityManager()
                .createQuery("SELECT VERSION(THIS) FROM City WHERE ID(THIS) = ?1", Long.class)
                .setParameter(1, new CityId("Rochester", "Minnesota"))
                .getSingleResult();
            getEntityTransaction().commit();

            if (version1 != version2) {
                logger.log(Logger.Level.ERROR, "Expected equal versions, got: " + version1 + " and " + version2);
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testWhereIdThisWithCompositeIdClassParameter failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testWhereIdThisWithCompositeIdClassParameter failed");
        }
    }
}
