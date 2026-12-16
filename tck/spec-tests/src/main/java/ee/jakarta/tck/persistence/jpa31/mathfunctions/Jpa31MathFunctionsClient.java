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

package ee.jakarta.tck.persistence.jpa31.mathfunctions;

import ee.jakarta.tck.persistence.common.PMClientBase;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests covering Jakarta Persistence 3.1 Criteria API numeric function additions:
 * {@code sign()}, {@code ceiling()}, {@code floor()}, {@code exp()}, {@code ln()},
 * {@code power()}, and {@code round()}.
 */
public class Jpa31MathFunctionsClient extends PMClientBase {

    private static final double DELTA = 1e-6;

    // ids of the test data rows
    private static final int ZERO = 1;
    private static final int ONE = 2;
    private static final int MINUS_ONE = 3;
    private static final int POSITIVE = 4;
    private static final int NEGATIVE = 5;
    private static final int FOUR = 6;
    private static final int ROUNDABLE = 7;
    private static final int NEGATIVE_ROUNDABLE = 8;

    public JavaArchive createDeployment() throws Exception {
        String packageName = Jpa31MathFunctionsClient.class.getPackageName();
        String[] classes = {packageName + ".MathNumber"};
        return createDeploymentJar("jpa_jpa31_mathfunctions.jar", packageName, classes);
    }

    @BeforeEach
    public void setup() throws Exception {
        super.setup();
        createDeployment();
        removeTestData();
        createTestData();
    }

    /**
     * Tests Jakarta Persistence 3.1 Criteria API {@code sign()} function. The test
     * verifies that the sign of a numeric attribute is {@code 1} for a positive
     * value, {@code -1} for a negative value, and {@code 0} for zero.
     */
    @Test
    public void criteriaSignTest() {
        assertEquals(0, criteria(Integer.class, ZERO, (cb, n) -> cb.sign(n.<Long>get("longValue"))));
        assertEquals(1, criteria(Integer.class, POSITIVE, (cb, n) -> cb.sign(n.<Long>get("longValue"))));
        assertEquals(-1, criteria(Integer.class, NEGATIVE, (cb, n) -> cb.sign(n.<Long>get("longValue"))));
    }

    /**
     * Tests Jakarta Persistence 3.1 Criteria API {@code ceiling()} function. The test
     * verifies that the smallest integer greater than or equal to the argument is
     * returned, and that the result has the same type as the argument for both
     * {@code Double} and {@code Float} attributes.
     */
    @Test
    public void criteriaCeilingTest() {
        assertEquals(0.0, criteria(Double.class, ZERO, (cb, n) -> cb.ceiling(n.<Double>get("doubleValue"))), DELTA);
        assertEquals(43.0, criteria(Double.class, POSITIVE, (cb, n) -> cb.ceiling(n.<Double>get("doubleValue"))),
                DELTA);
        assertEquals(-342.0, criteria(Double.class, NEGATIVE, (cb, n) -> cb.ceiling(n.<Double>get("doubleValue"))),
                DELTA);
        assertEquals(43.0f, criteria(Float.class, POSITIVE, (cb, n) -> cb.ceiling(n.<Float>get("floatValue"))));
        assertEquals(-342.0f, criteria(Float.class, NEGATIVE, (cb, n) -> cb.ceiling(n.<Float>get("floatValue"))));
    }

    /**
     * Tests Jakarta Persistence 3.1 Criteria API {@code floor()} function. The test
     * verifies that the largest integer smaller than or equal to the argument is
     * returned, and that the result has the same type as the argument for both
     * {@code Double} and {@code Float} attributes.
     */
    @Test
    public void criteriaFloorTest() {
        assertEquals(0.0, criteria(Double.class, ZERO, (cb, n) -> cb.floor(n.<Double>get("doubleValue"))), DELTA);
        assertEquals(42.0, criteria(Double.class, POSITIVE, (cb, n) -> cb.floor(n.<Double>get("doubleValue"))),
                DELTA);
        assertEquals(-343.0, criteria(Double.class, NEGATIVE, (cb, n) -> cb.floor(n.<Double>get("doubleValue"))),
                DELTA);
        assertEquals(42.0f, criteria(Float.class, POSITIVE, (cb, n) -> cb.floor(n.<Float>get("floatValue"))));
        assertEquals(-343.0f, criteria(Float.class, NEGATIVE, (cb, n) -> cb.floor(n.<Float>get("floatValue"))));
    }

    /**
     * Tests Jakarta Persistence 3.1 Criteria API {@code exp()} function. The test
     * verifies that Euler's number raised to the power of the argument is returned
     * for zero, positive, and negative arguments.
     */
    @Test
    public void criteriaExpTest() {
        assertEquals(1.0, criteria(Double.class, ZERO, (cb, n) -> cb.exp(n.<Double>get("doubleValue"))), DELTA);
        assertEquals(Math.E, criteria(Double.class, ONE, (cb, n) -> cb.exp(n.<Double>get("doubleValue"))), DELTA);
        assertEquals(1.0 / Math.E,
                criteria(Double.class, MINUS_ONE, (cb, n) -> cb.exp(n.<Double>get("doubleValue"))), DELTA);
    }

    /**
     * Tests Jakarta Persistence 3.1 Criteria API {@code ln()} function. The test
     * verifies that the natural logarithm of a positive argument is returned.
     */
    @Test
    public void criteriaLnTest() {
        assertEquals(0.0, criteria(Double.class, ONE, (cb, n) -> cb.ln(n.<Double>get("doubleValue"))), DELTA);
        assertEquals(Math.log(4.0), criteria(Double.class, FOUR, (cb, n) -> cb.ln(n.<Double>get("doubleValue"))),
                DELTA);
        assertEquals(Math.log(42.25),
                criteria(Double.class, POSITIVE, (cb, n) -> cb.ln(n.<Double>get("doubleValue"))), DELTA);
    }

    /**
     * Tests Jakarta Persistence 3.1 Criteria API {@code power()} function. The test
     * verifies that the base is raised to the power of the exponent when the
     * exponent is given as a {@code Number} and when it is given as an expression,
     * for integral and floating point bases.
     */
    @Test
    public void criteriaPowerTest() {
        assertEquals(16.0, criteria(Double.class, FOUR, (cb, n) -> cb.power(n.<Double>get("doubleValue"), 2)),
                DELTA);
        assertEquals(116964.0, criteria(Double.class, NEGATIVE, (cb, n) -> cb.power(n.<Long>get("longValue"), 2)),
                DELTA);
        assertEquals(-1.0, criteria(Double.class, MINUS_ONE, (cb, n) -> cb.power(n.<Double>get("doubleValue"), 3)),
                DELTA);
        assertEquals(Math.pow(3.14159, 4),
                criteria(Double.class, ROUNDABLE,
                        (cb, n) -> cb.power(n.<Double>get("doubleValue"), n.<Long>get("longValue"))),
                1e-3);
    }

    /**
     * Tests Jakarta Persistence 3.1 Criteria API {@code round()} function. The test
     * verifies that the argument is rounded to the requested number of decimal
     * places, and that the result has the same type as the argument for both
     * {@code Double} and {@code Float} attributes.
     */
    @Test
    public void criteriaRoundTest() {
        assertEquals(3.14,
                criteria(Double.class, ROUNDABLE, (cb, n) -> cb.round(n.<Double>get("doubleValue"), 2)), DELTA);
        assertEquals(-3.14,
                criteria(Double.class, NEGATIVE_ROUNDABLE, (cb, n) -> cb.round(n.<Double>get("doubleValue"), 2)),
                DELTA);
        assertEquals(3.14f,
                criteria(Float.class, ROUNDABLE, (cb, n) -> cb.round(n.<Float>get("floatValue"), 2)), 1e-4f);
        assertEquals(-3.14f,
                criteria(Float.class, NEGATIVE_ROUNDABLE, (cb, n) -> cb.round(n.<Float>get("floatValue"), 2)),
                1e-4f);
    }

    private <T> T criteria(Class<T> resultType, int id,
                           BiFunction<CriteriaBuilder, Root<MathNumber>, Expression<T>> expression) {
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();
        CriteriaQuery<T> query = cb.createQuery(resultType);
        Root<MathNumber> number = query.from(MathNumber.class);
        query.select(expression.apply(cb, number)).where(cb.equal(number.get("numberId"), id));
        return getEntityManager().createQuery(query).getSingleResult();
    }

    private void createTestData() {
        EntityTransaction transaction = getEntityTransaction();
        transaction.begin();
        getEntityManager().persist(new MathNumber(ZERO, 0L, 0F, 0D));
        getEntityManager().persist(new MathNumber(ONE, 1L, 1F, 1D));
        getEntityManager().persist(new MathNumber(MINUS_ONE, -1L, -1F, -1D));
        getEntityManager().persist(new MathNumber(POSITIVE, 42L, 42.5F, 42.25D));
        getEntityManager().persist(new MathNumber(NEGATIVE, -342L, -342.5F, -342.25D));
        getEntityManager().persist(new MathNumber(FOUR, 4L, 4F, 4D));
        getEntityManager().persist(new MathNumber(ROUNDABLE, 4L, 3.14159F, 3.14159D));
        getEntityManager().persist(new MathNumber(NEGATIVE_ROUNDABLE, -4L, -3.14159F, -3.14159D));
        transaction.commit();
        getEntityManager().clear();
    }
}
