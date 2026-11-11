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

package ee.jakarta.tck.persistence.jpa32.extract;

import ee.jakarta.tck.persistence.common.PMClientBase;
import jakarta.persistence.EntityTransaction;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Jpa32ExtractClient extends PMClientBase {

    public JavaArchive createDeployment() throws Exception {
        String packageName = Jpa32ExtractClient.class.getPackageName();
        String[] classes = {packageName + ".ExtractEvent"};
        return createDeploymentJar("jpa_jpa32_extract.jar", packageName, classes);
    }

    @BeforeEach
    public void setup() throws Exception {
        super.setup();
        createDeployment();
        removeTestData();
        createTestData();
    }

    /**
     * Tests the JPQL {@code EXTRACT} function applied to a {@link LocalDate}
     * attribute. The test verifies the {@code YEAR}, {@code QUARTER},
     * {@code MONTH}, {@code WEEK} (ISO-8601), and {@code DAY} field type
     * identifiers.
     */
    @Test
    public void jpqlExtractLocalDateFieldsTest() {
        // 2024-06-15 is a Saturday in ISO-8601 week 24
        assertEquals(2024, extract("YEAR", "eventDate", 1).intValue());
        assertEquals(2, extract("QUARTER", "eventDate", 1).intValue());
        assertEquals(6, extract("MONTH", "eventDate", 1).intValue());
        assertEquals(24, extract("WEEK", "eventDate", 1).intValue());
        assertEquals(15, extract("DAY", "eventDate", 1).intValue());

        // 2023-01-20 is a Friday in ISO-8601 week 3
        assertEquals(2023, extract("YEAR", "eventDate", 3).intValue());
        assertEquals(1, extract("QUARTER", "eventDate", 3).intValue());
        assertEquals(3, extract("WEEK", "eventDate", 3).intValue());
    }

    /**
     * Tests the JPQL {@code EXTRACT} function applied to a {@link LocalTime}
     * attribute. The test verifies the {@code HOUR}, {@code MINUTE}, and
     * {@code SECOND} field type identifiers, where {@code SECOND} yields a
     * floating point value.
     */
    @Test
    public void jpqlExtractLocalTimeFieldsTest() {
        assertEquals(10, extract("HOUR", "eventTime", 1).intValue());
        assertEquals(30, extract("MINUTE", "eventTime", 1).intValue());
        assertEquals(45.0, extract("SECOND", "eventTime", 1).doubleValue(), 0.001);

        assertEquals(23, extract("HOUR", "eventTime", 2).intValue());
        assertEquals(59, extract("MINUTE", "eventTime", 2).intValue());
        assertEquals(59.0, extract("SECOND", "eventTime", 2).doubleValue(), 0.001);
    }

    /**
     * Tests the JPQL {@code EXTRACT} function applied to a
     * {@link LocalDateTime} attribute. The test verifies that every date and
     * time field type identifier is accepted for a datetime argument.
     */
    @Test
    public void jpqlExtractLocalDateTimeFieldsTest() {
        assertEquals(2024, extract("YEAR", "eventDateTime", 2).intValue());
        assertEquals(2, extract("QUARTER", "eventDateTime", 2).intValue());
        assertEquals(6, extract("MONTH", "eventDateTime", 2).intValue());
        assertEquals(24, extract("WEEK", "eventDateTime", 2).intValue());
        assertEquals(15, extract("DAY", "eventDateTime", 2).intValue());
        assertEquals(23, extract("HOUR", "eventDateTime", 2).intValue());
        assertEquals(59, extract("MINUTE", "eventDateTime", 2).intValue());
        assertEquals(59.0, extract("SECOND", "eventDateTime", 2).doubleValue(), 0.001);
    }

    /**
     * Tests the JPQL {@code EXTRACT} function in a {@code WHERE} clause. The
     * test verifies that a field value can be used as a restriction and that
     * the restriction composes with a parameter. Entities on the same day of
     * the month in different months and years are all matched.
     */
    @Test
    public void jpqlExtractInWhereClauseTest() {
        List<Integer> ids = getEntityManager()
                .createQuery("SELECT e.id FROM Jpa32ExtractEvent e "
                        + "WHERE EXTRACT(DAY FROM e.eventDateTime) = ?1 ORDER BY e.id", Integer.class)
                .setParameter(1, 15)
                .getResultList();
        assertEquals(List.of(1, 2, 4), ids);

        List<Integer> hours = getEntityManager()
                .createQuery("SELECT e.id FROM Jpa32ExtractEvent e "
                        + "WHERE EXTRACT(HOUR FROM e.eventDateTime) = ?1", Integer.class)
                .setParameter(1, 8)
                .getResultList();
        assertEquals(List.of(3), hours);
    }

    /**
     * Tests the {@code DATE} and {@code TIME} part identifiers of the JPQL
     * {@code EXTRACT} function. The test verifies that {@code DATE} yields the
     * date part of a {@link LocalDateTime} and {@code TIME} yields the time
     * part, and that each can be compared to a matching java.time value.
     * Entities sharing a date but not a time, and sharing a time but not a
     * date, are used to show that only the requested part is compared.
     */
    @Test
    public void jpqlExtractDateAndTimePartsTest() {
        List<Integer> sameDate = getEntityManager()
                .createQuery("SELECT e.id FROM Jpa32ExtractEvent e "
                        + "WHERE EXTRACT(DATE FROM e.eventDateTime) = ?1 ORDER BY e.id", Integer.class)
                .setParameter(1, LocalDate.of(2024, 6, 15))
                .getResultList();
        assertEquals(List.of(1, 2), sameDate);

        List<Integer> sameTime = getEntityManager()
                .createQuery("SELECT e.id FROM Jpa32ExtractEvent e "
                        + "WHERE EXTRACT(TIME FROM e.eventDateTime) = ?1 ORDER BY e.id", Integer.class)
                .setParameter(1, LocalTime.of(10, 30, 45))
                .getResultList();
        assertEquals(List.of(1, 4), sameTime);
    }

    /**
     * Tests {@code EXTRACT(DATE FROM ...)} applied to a {@link LocalDateTime}
     * attribute in a {@code WHERE} clause. The matching rows are projected
     * with a constructor expression. The test verifies that the restriction
     * is applied and that every projected column, including the
     * {@link LocalDateTime}, is intact and in the requested order.
     */
    @Test
    public void jpqlExtractDateOfLocalDateTimeFilterTest() {
        List<ExtractEvent> results = getEntityManager()
                .createQuery("SELECT NEW ee.jakarta.tck.persistence.jpa32.extract.ExtractEvent("
                        + "e.id, e.name, e.eventDate, e.eventTime, e.eventDateTime) "
                        + "FROM Jpa32ExtractEvent e "
                        + "WHERE EXTRACT(DATE FROM e.eventDateTime) = ?1 "
                        + "ORDER BY e.name DESC", ExtractEvent.class)
                .setParameter(1, LocalDate.of(2024, 6, 15))
                .getResultList();

        assertEquals(2, results.size());
        assertEquals("e2", results.get(0).getName());
        assertEquals(LocalDateTime.of(2024, 6, 15, 23, 59, 59), results.get(0).getEventDateTime());
        assertEquals("e1", results.get(1).getName());
        assertEquals(LocalDate.of(2024, 6, 15), results.get(1).getEventDate());
        assertEquals(LocalTime.of(10, 30, 45), results.get(1).getEventTime());
    }

    /**
     * Tests {@code EXTRACT(TIME FROM ...)} applied to a {@link LocalDateTime}
     * attribute in a {@code WHERE} clause. The matching rows are projected
     * with a constructor expression. The test verifies that rows with the
     * same time on different dates are all returned and that the other
     * projected columns are intact.
     */
    @Test
    public void jpqlExtractTimeOfLocalDateTimeFilterTest() {
        List<ExtractEvent> results = getEntityManager()
                .createQuery("SELECT NEW ee.jakarta.tck.persistence.jpa32.extract.ExtractEvent("
                        + "e.id, e.name, e.eventDate, e.eventTime, e.eventDateTime) "
                        + "FROM Jpa32ExtractEvent e "
                        + "WHERE EXTRACT(TIME FROM e.eventDateTime) = ?1 "
                        + "ORDER BY e.name ASC", ExtractEvent.class)
                .setParameter(1, LocalTime.of(10, 30, 45))
                .getResultList();

        assertEquals(2, results.size());
        assertEquals("e1", results.get(0).getName());
        assertEquals(LocalDateTime.of(2024, 6, 15, 10, 30, 45), results.get(0).getEventDateTime());
        assertEquals("e4", results.get(1).getName());
        assertEquals(LocalDate.of(2022, 8, 15), results.get(1).getEventDate());
        assertEquals(LocalDateTime.of(2022, 8, 15, 10, 30, 45), results.get(1).getEventDateTime());
    }

    /**
     * Tests {@code EXTRACT(DATE FROM ...)} and {@code EXTRACT(TIME FROM ...)}
     * with a value computed at run time rather than a fixed literal. The test
     * persists an entity at the current moment and one exactly a day later,
     * and verifies that the date part selects only the first, while the time
     * part selects both.
     */
    @Test
    public void jpqlExtractDateAndTimeOfCurrentDateTimeTest() {
        LocalDateTime now = LocalDateTime.now().withNano(0);
        if (now.toLocalTime().isAfter(LocalTime.of(23, 59, 0))) {
            // avoid the date rolling over between persisting and querying
            now = now.minusHours(1);
        }
        LocalDateTime tomorrow = now.plusDays(1);

        EntityTransaction transaction = getEntityTransaction();
        transaction.begin();
        getEntityManager().persist(new ExtractEvent(10, "today", now.toLocalDate(), now.toLocalTime(), now));
        getEntityManager().persist(
                new ExtractEvent(11, "tomorrow", tomorrow.toLocalDate(), tomorrow.toLocalTime(), tomorrow));
        transaction.commit();
        getEntityManager().clear();

        List<Integer> sameDate = getEntityManager()
                .createQuery("SELECT e.id FROM Jpa32ExtractEvent e "
                        + "WHERE EXTRACT(DATE FROM e.eventDateTime) = ?1 ORDER BY e.id", Integer.class)
                .setParameter(1, now.toLocalDate())
                .getResultList();
        assertEquals(List.of(10), sameDate);

        List<Integer> sameTime = getEntityManager()
                .createQuery("SELECT e.id FROM Jpa32ExtractEvent e "
                        + "WHERE EXTRACT(TIME FROM e.eventDateTime) = ?1 ORDER BY e.id", Integer.class)
                .setParameter(1, now.toLocalTime())
                .getResultList();
        assertEquals(List.of(10, 11), sameTime);
    }

    private Number extract(String field, String attribute, int id) {
        return getEntityManager()
                .createQuery("SELECT EXTRACT(" + field + " FROM e." + attribute + ") "
                        + "FROM Jpa32ExtractEvent e WHERE e.id = :id", Number.class)
                .setParameter("id", id)
                .getSingleResult();
    }

    private void createTestData() {
        EntityTransaction transaction = getEntityTransaction();
        transaction.begin();
        getEntityManager().persist(new ExtractEvent(1, "e1",
                LocalDate.of(2024, 6, 15), LocalTime.of(10, 30, 45),
                LocalDateTime.of(2024, 6, 15, 10, 30, 45)));
        getEntityManager().persist(new ExtractEvent(2, "e2",
                LocalDate.of(2024, 6, 15), LocalTime.of(23, 59, 59),
                LocalDateTime.of(2024, 6, 15, 23, 59, 59)));
        getEntityManager().persist(new ExtractEvent(3, "e3",
                LocalDate.of(2023, 1, 20), LocalTime.of(8, 0, 0),
                LocalDateTime.of(2023, 1, 20, 8, 0, 0)));
        // same time as e1 and same day of the month as e1/e2, but a different date
        getEntityManager().persist(new ExtractEvent(4, "e4",
                LocalDate.of(2022, 8, 15), LocalTime.of(10, 30, 45),
                LocalDateTime.of(2022, 8, 15, 10, 30, 45)));
        transaction.commit();
        getEntityManager().clear();
    }
}
