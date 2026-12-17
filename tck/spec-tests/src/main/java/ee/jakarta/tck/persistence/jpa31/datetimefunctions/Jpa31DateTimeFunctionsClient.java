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

package ee.jakarta.tck.persistence.jpa31.datetimefunctions;

import ee.jakarta.tck.persistence.common.PMClientBase;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests covering Jakarta Persistence 3.1 date and time function additions:
 * {@code localDate()}, {@code localTime()} and {@code localDateTime()} in the
 * Criteria API, and {@code LOCAL DATE}, {@code LOCAL TIME} and
 * {@code LOCAL DATETIME} in JPQL.
 */
public class Jpa31DateTimeFunctionsClient extends PMClientBase {

    // ids of the test data rows
    private static final int PAST = 1;
    private static final int FUTURE = 2;

    private static final LocalDate PAST_DATE = LocalDate.of(2000, 1, 1);
    private static final LocalDate FUTURE_DATE = LocalDate.of(2999, 12, 31);
    private static final LocalDateTime PAST_DATE_TIME = LocalDateTime.of(2000, 1, 1, 0, 0, 0);
    private static final LocalDateTime FUTURE_DATE_TIME = LocalDateTime.of(2999, 12, 31, 23, 59, 59);

    public JavaArchive createDeployment() throws Exception {
        String packageName = Jpa31DateTimeFunctionsClient.class.getPackageName();
        String[] classes = {packageName + ".DateTimeEntry"};
        return createDeploymentJar("jpa_jpa31_datetimefunctions.jar", packageName, classes);
    }

    @BeforeEach
    public void setup() throws Exception {
        super.setup();
        createDeployment();
        removeTestData();
        createTestData();
    }

    /**
     * Tests Jakarta Persistence 3.1 Criteria API {@code localDate()} function in a
     * {@code WHERE} clause. The test verifies that a {@link LocalDate} attribute can
     * be compared to the current local date, so that a date in the past is less than
     * it and a date in the future is greater than it.
     */
    @Test
    public void criteriaLocalDateRestrictionTest() {
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();

        assertEquals(List.of(PAST), entryIds(cb,
                root -> cb.lessThan(root.<LocalDate>get("dateValue"), cb.localDate())));
        assertEquals(List.of(FUTURE), entryIds(cb,
                root -> cb.greaterThan(root.<LocalDate>get("dateValue"), cb.localDate())));
    }

    /**
     * Tests Jakarta Persistence 3.1 Criteria API {@code localDateTime()} function in a
     * {@code WHERE} clause. The test verifies that a {@link LocalDateTime} attribute
     * can be compared to the current local date and time, so that a value in the past
     * is less than it and a value in the future is greater than it.
     */
    @Test
    public void criteriaLocalDateTimeRestrictionTest() {
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();

        assertEquals(List.of(PAST), entryIds(cb,
                root -> cb.lessThan(root.<LocalDateTime>get("dateTimeValue"), cb.localDateTime())));
        assertEquals(List.of(FUTURE), entryIds(cb,
                root -> cb.greaterThan(root.<LocalDateTime>get("dateTimeValue"), cb.localDateTime())));
    }

    /**
     * Tests Jakarta Persistence 3.1 Criteria API {@code localTime()} function in a
     * {@code WHERE} clause. The test verifies that a {@link LocalTime} attribute
     * holding the start of the day is less than or equal to the current local time.
     */
    @Test
    public void criteriaLocalTimeRestrictionTest() {
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();

        assertEquals(List.of(PAST, FUTURE), entryIds(cb,
                root -> cb.lessThanOrEqualTo(root.<LocalTime>get("timeValue"), cb.localTime())));
    }

    /**
     * Tests Jakarta Persistence 3.1 Criteria API {@code localDate()},
     * {@code localTime()} and {@code localDateTime()} functions in a {@code SELECT}
     * list. The test verifies that each function returns a value of its
     * {@code java.time} type, and that the date and date-time values are later than
     * the year 2000 and earlier than the year 2999.
     */
    @Test
    public void criteriaSelectLocalFunctionsTest() {
        CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();

        LocalDate date = select(cb, LocalDate.class, cb.localDate());
        LocalTime time = select(cb, LocalTime.class, cb.localTime());
        LocalDateTime dateTime = select(cb, LocalDateTime.class, cb.localDateTime());

        assertNotNull(time);
        assertTrue(date.isAfter(PAST_DATE) && date.isBefore(FUTURE_DATE));
        assertTrue(dateTime.isAfter(PAST_DATE_TIME) && dateTime.isBefore(FUTURE_DATE_TIME));
    }

    /**
     * Tests Jakarta Persistence 3.1 JPQL {@code LOCAL DATE} function in a
     * {@code WHERE} clause. The test verifies that a {@link LocalDate} attribute can
     * be compared to the current local date, so that a date in the past is less than
     * it and a date in the future is greater than it.
     */
    @Test
    public void jpqlLocalDateRestrictionTest() {
        assertEquals(List.of(PAST), jpqlEntryIds("e.dateValue < LOCAL DATE"));
        assertEquals(List.of(FUTURE), jpqlEntryIds("e.dateValue > LOCAL DATE"));
    }

    /**
     * Tests Jakarta Persistence 3.1 JPQL {@code LOCAL DATETIME} function in a
     * {@code WHERE} clause. The test verifies that a {@link LocalDateTime} attribute
     * can be compared to the current local date and time, so that a value in the past
     * is less than it and a value in the future is greater than it.
     */
    @Test
    public void jpqlLocalDateTimeRestrictionTest() {
        assertEquals(List.of(PAST), jpqlEntryIds("e.dateTimeValue < LOCAL DATETIME"));
        assertEquals(List.of(FUTURE), jpqlEntryIds("e.dateTimeValue > LOCAL DATETIME"));
    }

    /**
     * Tests Jakarta Persistence 3.1 JPQL {@code LOCAL TIME} function in a
     * {@code WHERE} clause. The test verifies that a {@link LocalTime} attribute
     * holding the start of the day is less than or equal to the current local time.
     */
    @Test
    public void jpqlLocalTimeRestrictionTest() {
        assertEquals(List.of(PAST, FUTURE), jpqlEntryIds("e.timeValue <= LOCAL TIME"));
    }

    private List<Integer> entryIds(CriteriaBuilder cb, Function<Root<DateTimeEntry>, Predicate> restriction) {
        CriteriaQuery<Integer> query = cb.createQuery(Integer.class);
        Root<DateTimeEntry> entry = query.from(DateTimeEntry.class);
        query.select(entry.<Integer>get("entryId"))
                .where(restriction.apply(entry))
                .orderBy(cb.asc(entry.get("entryId")));
        return getEntityManager().createQuery(query).getResultList();
    }

    private <T> T select(CriteriaBuilder cb, Class<T> type, Expression<T> function) {
        CriteriaQuery<T> query = cb.createQuery(type);
        Root<DateTimeEntry> entry = query.from(DateTimeEntry.class);
        query.select(function).where(cb.equal(entry.get("entryId"), PAST));
        return getEntityManager().createQuery(query).getSingleResult();
    }

    private List<Integer> jpqlEntryIds(String condition) {
        return getEntityManager()
                .createQuery("SELECT e.entryId FROM Jpa31DateTimeEntry e WHERE " + condition
                        + " ORDER BY e.entryId", Integer.class)
                .getResultList();
    }

    private void createTestData() {
        EntityTransaction transaction = getEntityTransaction();
        transaction.begin();
        getEntityManager().persist(new DateTimeEntry(PAST, PAST_DATE, LocalTime.of(0, 0, 0), PAST_DATE_TIME));
        getEntityManager().persist(new DateTimeEntry(FUTURE, FUTURE_DATE, LocalTime.of(0, 0, 0),
                FUTURE_DATE_TIME));
        transaction.commit();
        getEntityManager().clear();
    }
}
