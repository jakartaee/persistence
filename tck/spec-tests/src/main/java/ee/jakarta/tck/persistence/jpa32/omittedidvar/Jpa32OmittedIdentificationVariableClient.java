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
package ee.jakarta.tck.persistence.jpa32.omittedidvar;

import java.lang.System.Logger;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ee.jakarta.tck.persistence.common.PMClientBase;

/**
 * Tests covering Jakarta Persistence 3.2 query enhancements where the
 * identification variable is omitted in JPQL queries.
 */
public class Jpa32OmittedIdentificationVariableClient extends PMClientBase {

    private static final Logger logger = (Logger) System.getLogger(Jpa32OmittedIdentificationVariableClient.class.getName());

    public Jpa32OmittedIdentificationVariableClient() {
    }

    public JavaArchive createDeployment() throws Exception {
        String pkgNameWithoutSuffix = Jpa32OmittedIdentificationVariableClient.class.getPackageName();
        String pkgName = pkgNameWithoutSuffix + ".";
        String[] classes = {
            pkgName + "Box", pkgName + "Business", pkgName + "Location", pkgName + "Address",
            pkgName + "AsciiCharacter", pkgName + "DemographicInfo", pkgName + "Item",
            pkgName + "Coordinate", pkgName + "NaturalNumber", pkgName + "Rebate",
            pkgName + "House", pkgName + "Garage", pkgName + "Door", pkgName + "Kitchen",
            pkgName + "TaxPayer", pkgName + "AccountId",
            pkgName + "ShippingAddress", pkgName + "StreetAddress"
        };
        return createDeploymentJar("jpa_jpa32_omittedidvar.jar", pkgNameWithoutSuffix, classes);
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
     * Tests Jakarta Persistence 3.2 JPQL {@code UPDATE} statement using arithmetic
     * expressions in the {@code SET} clause with the identification variable omitted.
     * The test verifies that field arithmetic calculations (addition, subtraction, multiplication)
     * execute correctly and update the entity state in the database.
     */
    @Test
    public void testUpdateWithArithmetic() throws Exception {
        boolean pass = false;
        try {
            getEntityTransaction().begin();
            getEntityManager().persist(Box.of("updateSetArithmeticTest", 1, 1, 1));
            getEntityTransaction().commit();

            getEntityTransaction().begin();
            getEntityManager()
                .createQuery(
                    "UPDATE Box SET depth = depth + ?1, width = width - ?1, height = height * ?2")
                .setParameter(1, 1)
                .setParameter(2, 2)
                .executeUpdate();
            getEntityTransaction().commit();

            // Bulk UPDATE bypasses the first-level cache; clear it before re-reading
            getEntityManager().clear();
            getEntityTransaction().begin();
            Box result = getEntityManager()
                .createQuery("SELECT b FROM Box b WHERE b.boxIdentifier = :id", Box.class)
                .setParameter("id", "updateSetArithmeticTest")
                .getSingleResult();
            getEntityTransaction().commit();

            if (result.getDepth() != 2) {
                logger.log(Logger.Level.ERROR,
                    "Expected depth=2 (1+1), got: " + result.getDepth());
            } else if (result.getWidth() != 0) {
                logger.log(Logger.Level.ERROR,
                    "Expected width=0 (1-1), got: " + result.getWidth());
            } else if (result.getHeight() != 2) {
                logger.log(Logger.Level.ERROR,
                    "Expected height=2 (1*2), got: " + result.getHeight());
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testUpdateWithArithmetic failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testUpdateWithArithmetic failed");
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 JPQL {@code SELECT} query navigating nested
     * embeddable paths with the identification variable omitted. The test verifies
     * that filtering on a nested embeddable attribute in the {@code WHERE} clause
     * and ordering by an entity attribute returns the expected entities.
     */
    @Test
    public void testSelectWithNestedEmbeddablePath() throws Exception {
        boolean pass = false;
        try {
            getEntityTransaction().begin();
            getEntityManager().persist(Business.of(1, "Rochester", "NY", 14623, 123, "Acme Corp"));
            getEntityManager().persist(Business.of(2, "Rochester", "NY", 14623, 456, "Beta LLC"));
            getEntityManager().persist(Business.of(3, "Buffalo", "NY", 14202, 789, "Gamma Inc"));
            getEntityTransaction().commit();

            getEntityTransaction().begin();
            List<Business> results = getEntityManager()
                .createQuery("FROM Business WHERE location.address.city = ?1 ORDER BY name", Business.class)
                .setParameter(1, "Rochester")
                .getResultList();
            getEntityTransaction().commit();

            if (results.size() != 2) {
                logger.log(Logger.Level.ERROR, "Expected 2 results, got: " + results.size());
            } else if (!"Acme Corp".equals(results.get(0).getName())) {
                logger.log(Logger.Level.ERROR, "Expected first result Acme Corp, got: " + results.get(0).getName());
            } else if (!"Beta LLC".equals(results.get(1).getName())) {
                logger.log(Logger.Level.ERROR, "Expected second result Beta LLC, got: " + results.get(1).getName());
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testSelectWithNestedEmbeddablePath failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testSelectWithNestedEmbeddablePath failed");
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 JPQL query returning a single entity when filtering
     * on a nested embeddable path with the identification variable omitted. The test
     * verifies that the complete entity including its nested embeddable structure is
     * retrieved correctly.
     */
    @Test
    public void testSelectSingleResultNestedEmbeddable() throws Exception {
        boolean pass = false;
        try {
            getEntityTransaction().begin();
            getEntityManager().persist(Business.of(11, "Rochester MN", "Minnesota", 55901, 2800, "IBM Rochester"));
            getEntityManager().persist(Business.of(12, "Durham", "North Carolina", 27703, 4204, "IBM RTP"));
            getEntityTransaction().commit();

            getEntityTransaction().begin();
            Business result = getEntityManager()
                .createQuery("FROM Business WHERE location.address.city=?1 ORDER BY name", Business.class)
                .setParameter(1, "Rochester MN")
                .getSingleResult();
            getEntityTransaction().commit();

            if (!"IBM Rochester".equals(result.getName())) {
                logger.log(Logger.Level.ERROR, "Expected name IBM Rochester, got: " + result.getName());
            } else if (result.getLocation().getAddress().getZip() != 55901) {
                logger.log(Logger.Level.ERROR, "Expected zip 55901, got: " + result.getLocation().getAddress().getZip());
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testSelectSingleResultNestedEmbeddable failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testSelectSingleResultNestedEmbeddable failed");
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 JPQL {@code SELECT} projection on a basic attribute
     * with the identification variable omitted. The test verifies that selecting a single
     * attribute and filtering by attributes without an identification variable returns
     * the expected value.
     */
    @Test
    public void testSelectAttribute() throws Exception {
        boolean pass = false;
        try {
            AsciiCharacter character = AsciiCharacter.of(80); // P

            getEntityTransaction().begin();
            getEntityManager().persist(character);
            getEntityTransaction().commit();

            getEntityTransaction().begin();
            String result = getEntityManager()
                .createQuery("SELECT hexadecimal FROM AsciiCharacter "
                        + "WHERE hexadecimal IS NOT NULL AND thisCharacter = ?1", String.class)
                .setParameter(1, character.getThisCharacter())
                .getSingleResult();
            getEntityTransaction().commit();

            if (!character.getHexadecimal().equals(result)) {
                logger.log(Logger.Level.ERROR,
                    "Expected hexadecimal " + character.getHexadecimal() + ", got: " + result);
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testSelectAttribute failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testSelectAttribute failed");
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 JPQL arithmetic expressions in the {@code SELECT}
     * clause with the identification variable omitted. The test verifies that division
     * between two entity attributes is evaluated correctly in the query projection.
     */
    @Test
    public void testSelectArithmeticExpression() throws Exception {
        boolean pass = false;
        try {
            // publicDebt 1000000.00 / numFullTimeWorkers 500 = 2000.00
            getEntityTransaction().begin();
            getEntityManager().persist(DemographicInfo.of(1, 2023, 500, 200000.00, 1000000.00));
            getEntityTransaction().commit();

            getEntityTransaction().begin();
            Number result = getEntityManager()
                .createQuery("SELECT publicDebt / numFullTimeWorkers FROM DemographicInfo "
                        + "WHERE yearCollected = ?1", Number.class)
                .setParameter(1, 2023)
                .getSingleResult();
            getEntityTransaction().commit();

            if (Math.abs(result.doubleValue() - 2000.0) > 0.01) {
                logger.log(Logger.Level.ERROR, "Expected 2000.00, got: " + result);
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testSelectArithmeticExpression failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testSelectArithmeticExpression failed");
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 JPQL aggregate functions ({@code MAX}, {@code MIN},
     * {@code AVG}) with the identification variable omitted. The test verifies that
     * aggregate functions accept unqualified attribute names and compute correct values.
     */
    @Test
    public void testSelectAggregateFunctions() throws Exception {
        boolean pass = false;
        try {
            getEntityTransaction().begin();
            getEntityManager().persist(Item.of("aggregateTest-a", "apple", 7.00));
            getEntityManager().persist(Item.of("aggregateTest-b", "ball", 10.00));
            getEntityManager().persist(Item.of("aggregateTest-c", "carrot", 0.50));
            getEntityTransaction().commit();

            getEntityTransaction().begin();
            Double maxPrice = getEntityManager()
                .createQuery("SELECT MAX(price) FROM Item", Double.class)
                .getSingleResult();
            Double minPrice = getEntityManager()
                .createQuery("SELECT MIN(price) FROM Item", Double.class)
                .getSingleResult();
            Double avgPrice = getEntityManager()
                .createQuery("SELECT AVG(price) FROM Item", Double.class)
                .getSingleResult();
            getEntityTransaction().commit();

            if (Math.abs(maxPrice - 10.00) > 0.01) {
                logger.log(Logger.Level.ERROR, "Expected MAX(price)=10.00, got: " + maxPrice);
            } else if (Math.abs(minPrice - 0.50) > 0.01) {
                logger.log(Logger.Level.ERROR, "Expected MIN(price)=0.50, got: " + minPrice);
            } else if (Math.abs(avgPrice - 5.833) > 0.01) {
                logger.log(Logger.Level.ERROR, "Expected AVG(price)=5.833, got: " + avgPrice);
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testSelectAggregateFunctions failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testSelectAggregateFunctions failed");
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 JPQL {@code UPDATE} statement setting both parameter
     * values and computed arithmetic values with the identification variable omitted.
     * The test verifies that the update modifies the targeted entity attributes accurately.
     */
    @Test
    public void testUpdateWithComputedValues() throws Exception {
        boolean pass = false;
        try {
            getEntityTransaction().begin();
            getEntityManager().persist(Coordinate.of("updateComputedTest", 10.0, 15.0f));
            getEntityTransaction().commit();

            getEntityTransaction().begin();
            getEntityManager()
                .createQuery("UPDATE Coordinate SET x = :newX, y = y / :yDivisor WHERE id = :id")
                .setParameter("newX", 11.0)
                .setParameter("yDivisor", 5)
                .setParameter("id", "updateComputedTest")
                .executeUpdate();
            getEntityTransaction().commit();

            // Bulk UPDATE bypasses the first-level cache; clear it before re-reading
            getEntityManager().clear();
            getEntityTransaction().begin();
            Coordinate result = getEntityManager()
                .createQuery("SELECT c FROM Coordinate c WHERE c.id = :id", Coordinate.class)
                .setParameter("id", "updateComputedTest")
                .getSingleResult();
            getEntityTransaction().commit();

            if (Math.abs(result.getX() - 11.0) > 0.001) {
                logger.log(Logger.Level.ERROR, "Expected x=11.0, got: " + result.getX());
            } else if (Math.abs(result.getY() - 3.0f) > 0.001) {
                logger.log(Logger.Level.ERROR, "Expected y=3 (15/5), got: " + result.getY());
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testUpdateWithComputedValues failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testUpdateWithComputedValues failed");
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 JPQL enum comparisons with the identification variable
     * omitted and qualified with {@code this.}. The test verifies that comparing enum
     * attributes with fully qualified enum literals evaluates correctly.
     */
    @Test
    public void testSelectWithEnumComparison() throws Exception {
        boolean pass = false;
        try {
            getEntityTransaction().begin();
            getEntityManager().persist(NaturalNumber.of(2, false, NaturalNumber.NumberType.PRIME));
            getEntityManager().persist(NaturalNumber.of(3, true, NaturalNumber.NumberType.PRIME));
            getEntityManager().persist(NaturalNumber.of(4, false, NaturalNumber.NumberType.COMPOSITE));
            getEntityTransaction().commit();

            String enumLiteral = NaturalNumber.class.getName().replace('$', '.') + ".NumberType.PRIME";

            getEntityTransaction().begin();
            NaturalNumber omitted = getEntityManager()
                .createQuery("FROM NaturalNumber WHERE isOdd = false AND numType = " + enumLiteral,
                        NaturalNumber.class)
                .getSingleResult();
            NaturalNumber qualified = getEntityManager()
                .createQuery("FROM NaturalNumber WHERE this.isOdd = false AND this.numType = " + enumLiteral,
                        NaturalNumber.class)
                .getSingleResult();
            getEntityTransaction().commit();

            if (omitted.getId() != 2) {
                logger.log(Logger.Level.ERROR, "Expected id 2 with omitted variable, got: " + omitted.getId());
            } else if (qualified.getId() != 2) {
                logger.log(Logger.Level.ERROR, "Expected id 2 with 'this.', got: " + qualified.getId());
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testSelectWithEnumComparison failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testSelectWithEnumComparison failed");
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 JPQL {@code SELECT NEW} constructor expressions
     * referencing entity attributes including {@code id} and {@code version} with the
     * identification variable omitted. The test verifies that constructor expressions
     * instantiate objects with the correct attribute values and order.
     */
    @Test
    public void testSelectNewConstructorWithIdAndVersion() throws Exception {
        boolean pass = false;
        try {
            getEntityTransaction().begin();
            getEntityManager().persist(Rebate.of(1, 10.00, "selectNewTest", Rebate.Status.SUBMITTED));
            getEntityManager().persist(Rebate.of(2, 12.00, "selectNewTest", Rebate.Status.PAID));
            getEntityManager().persist(Rebate.of(3, 14.00, "selectNewTest", Rebate.Status.PAID));
            getEntityTransaction().commit();

            String rebateClass = Rebate.class.getName();

            getEntityTransaction().begin();
            List<Rebate> paidRebates = getEntityManager()
                .createQuery("SELECT NEW " + rebateClass
                        + "(id, amount, customerId, status, version) "
                        + "FROM Rebate WHERE customerId=?1 AND status=?2",
                        Rebate.class)
                .setParameter(1, "selectNewTest")
                .setParameter(2, Rebate.Status.PAID)
                .getResultList();
            getEntityTransaction().commit();

            if (paidRebates.size() != 2) {
                logger.log(Logger.Level.ERROR, "Expected 2 results, got: " + paidRebates.size());
            } else {
                Map<Integer, Rebate> rebateMap = new HashMap<>();
                for (Rebate r : paidRebates) {
                    rebateMap.put(r.getId(), r);
                }

                Rebate r2 = rebateMap.get(2);
                Rebate r3 = rebateMap.get(3);

                if (r2 == null || r3 == null) {
                    logger.log(Logger.Level.ERROR, "Expected rebates with id 2 and id 3, got: " + rebateMap.keySet());
                } else if (Math.abs(r2.getAmount() - 12.00) > 0.001) {
                    logger.log(Logger.Level.ERROR, "Expected rebate 2 amount 12.00, got: " + r2.getAmount());
                } else if (Math.abs(r3.getAmount() - 14.00) > 0.001) {
                    logger.log(Logger.Level.ERROR, "Expected rebate 3 amount 14.00, got: " + r3.getAmount());
                } else if (r2.getVersion() == null || r3.getVersion() == null) {
                    logger.log(Logger.Level.ERROR, "Expected version to be populated, got null");
                } else {
                    pass = true;
                }
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testSelectNewConstructorWithIdAndVersion failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testSelectNewConstructorWithIdAndVersion failed");
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 JPQL {@code UPDATE} statement modifying nested
     * embeddable attributes with the identification variable omitted.
     * The test verifies that only the matching entity is updated.
     */
    @Test
    public void testUpdateEmbeddableAndNestedArithmetic() throws Exception {
        boolean pass = false;
        try {
            getEntityTransaction().begin();
            getEntityManager().persist(House.of("updateEmbeddableTest-1", 1800, 3,
                new Garage(200, new Door(8, 10)), new Kitchen(15, 12)));
            getEntityManager().persist(House.of("updateEmbeddableTest-2", 2000, 4,
                new Garage(220, new Door(8, 12)), new Kitchen(16, 13)));
            getEntityTransaction().commit();

            getEntityTransaction().begin();
            getEntityManager()
                .createQuery("UPDATE House SET garage.door.height = garage.door.height + ?2, area = area + ?3, "
                        + "kitchen.depth = kitchen.depth + ?4, numBedrooms = ?5 WHERE parcelId = ?1")
                .setParameter(1, "updateEmbeddableTest-1")
                .setParameter(2, 2.0)
                .setParameter(3, 50.0)
                .setParameter(4, 2.0)
                .setParameter(5, 4)
                .executeUpdate();
            getEntityTransaction().commit();

            // Bulk UPDATE bypasses the first-level cache; clear it before re-reading
            getEntityManager().clear();
            getEntityTransaction().begin();
            House updated = getEntityManager()
                .createQuery("SELECT h FROM House h WHERE h.parcelId = ?1", House.class)
                .setParameter(1, "updateEmbeddableTest-1")
                .getSingleResult();
            House untouched = getEntityManager()
                .createQuery("SELECT h FROM House h WHERE h.parcelId = ?1", House.class)
                .setParameter(1, "updateEmbeddableTest-2")
                .getSingleResult();
            getEntityTransaction().commit();

            if (updated.getGarage() == null || updated.getGarage().getDoor() == null) {
                logger.log(Logger.Level.ERROR, "Expected garage and door to be non-null after the update");
            } else if (Math.abs(updated.getGarage().getDoor().getHeight() - 10.0) > 0.001) {
                logger.log(Logger.Level.ERROR, "Expected door height 10.0 (8+2), got: " + updated.getGarage().getDoor().getHeight());
            } else if (Math.abs(updated.getArea() - 1850) > 0.001) {
                logger.log(Logger.Level.ERROR, "Expected area 1850, got: " + updated.getArea());
            } else if (Math.abs(updated.getKitchen().getDepth() - 17) > 0.001) {
                logger.log(Logger.Level.ERROR, "Expected kitchen depth 17, got: " + updated.getKitchen().getDepth());
            } else if (updated.getNumBedrooms() != 4) {
                logger.log(Logger.Level.ERROR, "Expected 4 bedrooms, got: " + updated.getNumBedrooms());
            } else if (untouched.getGarage() == null || untouched.getGarage().getDoor() == null
                    || Math.abs(untouched.getGarage().getDoor().getHeight() - 8.0) > 0.001
                    || Math.abs(untouched.getArea() - 2000) > 0.001) {
                logger.log(Logger.Level.ERROR, "The non-matching entity must not be modified");
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testUpdateEmbeddableAndNestedArithmetic failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testUpdateEmbeddableAndNestedArithmetic failed");
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 JPQL query with {@code IS NOT EMPTY} on an element
     * collection of embeddables with the identification variable omitted.
     * The test verifies that only entities with non-empty collections are returned.
     */
    @Test
    public void testSelectCollectionIsNotEmpty() throws Exception {
        boolean pass = false;
        try {
            AccountId account1 = new AccountId(123456789L, 111000000L);
            AccountId account2 = new AccountId(123456789L, 111000000L);
            AccountId account3 = new AccountId(987654321L, 222000000L);

            getEntityTransaction().begin();
            getEntityManager().persist(new TaxPayer(100L, 20000f));
            getEntityManager().persist(new TaxPayer(101L, 40000f, account1));
            getEntityManager().persist(new TaxPayer(102L, 60000f, account2));
            getEntityManager().persist(new TaxPayer(103L, 50000f, account3));
            getEntityTransaction().commit();

            getEntityTransaction().begin();
            List<TaxPayer> result = getEntityManager()
                .createQuery("FROM TaxPayer WHERE bankAccounts IS NOT EMPTY ORDER BY ssn",
                        TaxPayer.class)
                .getResultList();
            getEntityTransaction().commit();

            if (result.size() != 3) {
                logger.log(Logger.Level.ERROR, "Expected 3 results, got: " + result.size());
            } else if (result.get(0).getSsn() != 101L || result.get(1).getSsn() != 102L || result.get(2).getSsn() != 103L) {
                logger.log(Logger.Level.ERROR, "Expected ssn order 101, 102, 103");
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testSelectCollectionIsNotEmpty failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testSelectCollectionIsNotEmpty failed");
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 JPQL query selecting an embeddable, filtering on an
     * embeddable attribute with {@code BETWEEN}, and ordering by embeddable attributes,
     * with the identification variable omitted.
     * The test verifies that embeddable instances are returned in the expected order.
     */
    @Test
    public void testSelectEmbeddableWithBetweenAndOrderBy() throws Exception {
        boolean pass = false;
        try {
            StreetAddress street1 = new StreetAddress(2800, "37th St NW");
            street1.getRecipientInfo().add("Receiving Dock");
            street1.getRecipientInfo().add("Building 040-1");

            getEntityTransaction().begin();
            getEntityManager().persist(ShippingAddress.of(1001L, "Rochester", "Minnesota", 55901, street1));
            getEntityManager().persist(ShippingAddress.of(1002L, "Rochester", "Minnesota", 55904,
                new StreetAddress(201, "4th St SE")));
            getEntityManager().persist(ShippingAddress.of(1003L, "Rochester", "Minnesota", 55902,
                new StreetAddress(200, "1st Ave SW")));
            getEntityManager().persist(ShippingAddress.of(1004L, "Rochester", "Minnesota", 55904,
                new StreetAddress(151, "4th St SE")));
            getEntityTransaction().commit();

            getEntityTransaction().begin();
            List<StreetAddress> addresses = getEntityManager()
                .createQuery("SELECT streetAddress FROM ShippingAddress "
                        + "WHERE streetAddress.houseNumber BETWEEN ?1 AND ?2 "
                        + "ORDER BY streetAddress.streetName, streetAddress.houseNumber",
                        StreetAddress.class)
                .setParameter(1, 150)
                .setParameter(2, 250)
                .getResultList();
            getEntityTransaction().commit();

            List<String> expected = List.of("200 1st Ave SW", "151 4th St SE", "201 4th St SE");
            List<String> actual = new ArrayList<>();
            for (StreetAddress a : addresses) {
                actual.add(a.getHouseNumber() + " " + a.getStreetName());
            }

            if (!expected.equals(actual)) {
                logger.log(Logger.Level.ERROR, "Expected " + expected + ", got: " + actual);
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testSelectEmbeddableWithBetweenAndOrderBy failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testSelectEmbeddableWithBetweenAndOrderBy failed");
        }
    }

    /**
     * Tests Jakarta Persistence 3.2 JPQL query with {@code IS NOT EMPTY} on an element
     * collection that is an attribute of an embeddable, with the identification variable
     * omitted. The test verifies that only entities whose embedded collection is non-empty
     * are returned, and that the collection contents are loaded.
     */
    @Test
    public void testSelectEmbeddedCollectionIsNotEmpty() throws Exception {
        boolean pass = false;
        try {
            StreetAddress withRecipients = new StreetAddress(2800, "37th St NW");
            withRecipients.getRecipientInfo().add("Receiving Dock");
            withRecipients.getRecipientInfo().add("Building 040-1");

            getEntityTransaction().begin();
            getEntityManager().persist(ShippingAddress.of(2001L, "Rochester", "Minnesota", 55901, withRecipients));
            getEntityManager().persist(ShippingAddress.of(2002L, "Rochester", "Minnesota", 55904,
                new StreetAddress(201, "4th St SE")));
            getEntityManager().persist(ShippingAddress.of(2003L, "Rochester", "Minnesota", 55902,
                new StreetAddress(200, "1st Ave SW")));
            getEntityTransaction().commit();

            getEntityManager().clear();
            getEntityTransaction().begin();
            List<ShippingAddress> result = getEntityManager()
                .createQuery("FROM ShippingAddress WHERE streetAddress.recipientInfo IS NOT EMPTY",
                        ShippingAddress.class)
                .getResultList();
            getEntityTransaction().commit();

            if (result.size() != 1) {
                logger.log(Logger.Level.ERROR, "Expected 1 result, got: " + result.size());
            } else if (result.get(0).getId() != 2001L) {
                logger.log(Logger.Level.ERROR, "Expected id 2001, got: " + result.get(0).getId());
            } else if (result.get(0).getStreetAddress().getRecipientInfo().size() != 2
                    || !Set.of("Receiving Dock", "Building 040-1")
                            .equals(new HashSet<>(result.get(0).getStreetAddress().getRecipientInfo()))) {
                // The list order is not guaranteed without @OrderColumn or @OrderBy
                logger.log(Logger.Level.ERROR, "Unexpected recipientInfo: "
                        + result.get(0).getStreetAddress().getRecipientInfo());
            } else {
                pass = true;
            }
        } catch (Exception e) {
            logger.log(Logger.Level.ERROR, "Unexpected exception", e);
            throw new Exception("testSelectEmbeddedCollectionIsNotEmpty failed", e);
        } finally {
            if (getEntityTransaction().isActive()) {
                getEntityTransaction().rollback();
            }
        }

        if (!pass) {
            throw new Exception("testSelectEmbeddedCollectionIsNotEmpty failed");
        }
    }
}
