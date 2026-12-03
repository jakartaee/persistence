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

/**
 * Tests the JPQL {@code EXTRACT} function on {@code java.time} attributes.
 * <p>
 * The test data deliberately uses plain values: whole minutes, with a
 * non-zero number of seconds in a single row that is only used to check the
 * {@code SECOND} field. No test binds a {@link LocalTime} parameter or
 * compares a time with seconds, since such comparisons depend on the
 * precision of the database and of the JDBC driver. The {@code DATE} and
 * {@code TIME} parts are instead compared to attributes of the same row.
 */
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
     * attribute. The test verifies the {@code HOUR} and {@code MINUTE} field
     * type identifiers.
     */
    @Test
    public void jpqlExtractLocalTimeFieldsTest() {
        assertEquals(10, extract("HOUR", "eventTime", 1).intValue());
        assertEquals(30, extract("MINUTE", "eventTime", 1).intValue());

        assertEquals(23, extract("HOUR", "eventTime", 2).intValue());
        assertEquals(59, extract("MINUTE", "eventTime", 2).intValue());
    }

    /**
     * Tests the JPQL {@code EXTRACT} function applied to a
     * {@link LocalDateTime} attribute. The test verifies that every date and
     * time field type identifier is accepted for a datetime argument, and
     * that {@code SECOND} yields a floating point value.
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

        assertEquals(30.0, extract("SECOND", "eventDateTime", 5).doubleValue(), 0.001);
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
                        + "WHERE EXTRACT(HOUR FROM e.eventDateTime) = ?1 ORDER BY e.id", Integer.class)
                .setParameter(1, 8)
                .getResultList();
        assertEquals(List.of(3, 5), hours);
    }

    /**
     * Tests the {@code DATE} part identifier of the JPQL {@code EXTRACT}
     * function. The test verifies that {@code DATE} yields the date part of a
     * {@link LocalDateTime}, by comparing it to the {@link LocalDate}
     * attribute of the same entity. An entity whose date attribute differs
     * from the date part of its datetime is not matched.
     */
    @Test
    public void jpqlExtractDateComparedToAttributeTest() {
        List<Integer> ids = getEntityManager()
                .createQuery("SELECT e.id FROM Jpa32ExtractEvent e "
                        + "WHERE EXTRACT(DATE FROM e.eventDateTime) = e.eventDate ORDER BY e.id", Integer.class)
                .getResultList();
        assertEquals(List.of(1, 2, 3, 5), ids);
    }

    /**
     * Tests the {@code TIME} part identifier of the JPQL {@code EXTRACT}
     * function. The test verifies that {@code TIME} yields the time part of a
     * {@link LocalDateTime}, by comparing it to the {@link LocalTime}
     * attribute of the same entity. Entities whose time attribute differs
     * from the time part of their datetime are not matched. No query
     * parameter is involved.
     */
    @Test
    public void jpqlExtractTimeComparedToAttributeTest() {
        List<Integer> ids = getEntityManager()
                .createQuery("SELECT e.id FROM Jpa32ExtractEvent e "
                        + "WHERE EXTRACT(TIME FROM e.eventDateTime) = e.eventTime ORDER BY e.id", Integer.class)
                .getResultList();
        assertEquals(List.of(1, 2, 3), ids);
    }

    /**
     * Tests {@code EXTRACT(DATE FROM ...)} applied to a {@link LocalDateTime}
     * attribute in a {@code WHERE} clause, compared to a {@link LocalDate}
     * parameter. The matching rows are projected with a constructor
     * expression. The test verifies that the restriction is applied and that
     * every projected column is intact and in the requested order.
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
        assertEquals(LocalDateTime.of(2024, 6, 15, 23, 59), results.get(0).getEventDateTime());
        assertEquals("e1", results.get(1).getName());
        assertEquals(LocalDate.of(2024, 6, 15), results.get(1).getEventDate());
        assertEquals(LocalTime.of(10, 30), results.get(1).getEventTime());
    }

    /**
     * Tests {@code EXTRACT(TIME FROM ...)} applied to a {@link LocalDateTime}
     * attribute in a {@code WHERE} clause, compared to the {@link LocalTime}
     * attribute of the same entity. The matching rows are projected with a
     * constructor expression. The test verifies that the restriction is
     * applied and that every projected column is intact and in the requested
     * order.
     */
    @Test
    public void jpqlExtractTimeOfLocalDateTimeFilterTest() {
        List<ExtractEvent> results = getEntityManager()
                .createQuery("SELECT NEW ee.jakarta.tck.persistence.jpa32.extract.ExtractEvent("
                        + "e.id, e.name, e.eventDate, e.eventTime, e.eventDateTime) "
                        + "FROM Jpa32ExtractEvent e "
                        + "WHERE EXTRACT(TIME FROM e.eventDateTime) = e.eventTime "
                        + "ORDER BY e.name ASC", ExtractEvent.class)
                .getResultList();

        assertEquals(3, results.size());
        assertEquals("e1", results.get(0).getName());
        assertEquals(LocalDateTime.of(2024, 6, 15, 10, 30), results.get(0).getEventDateTime());
        assertEquals("e2", results.get(1).getName());
        assertEquals(LocalTime.of(23, 59), results.get(1).getEventTime());
        assertEquals("e3", results.get(2).getName());
        assertEquals(LocalDate.of(2023, 1, 20), results.get(2).getEventDate());
        assertEquals(LocalDateTime.of(2023, 1, 20, 8, 0), results.get(2).getEventDateTime());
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
                LocalDate.of(2024, 6, 15), LocalTime.of(10, 30),
                LocalDateTime.of(2024, 6, 15, 10, 30)));
        getEntityManager().persist(new ExtractEvent(2, "e2",
                LocalDate.of(2024, 6, 15), LocalTime.of(23, 59),
                LocalDateTime.of(2024, 6, 15, 23, 59)));
        getEntityManager().persist(new ExtractEvent(3, "e3",
                LocalDate.of(2023, 1, 20), LocalTime.of(8, 0),
                LocalDateTime.of(2023, 1, 20, 8, 0)));
        // same day of the month as e1 and e2, but both the date and the time
        // attributes differ from the date and time parts of the datetime
        getEntityManager().persist(new ExtractEvent(4, "e4",
                LocalDate.of(2022, 8, 16), LocalTime.of(11, 0),
                LocalDateTime.of(2022, 8, 15, 10, 30)));
        // the only row with a non-zero number of seconds, used to check
        // SECOND; its time attribute differs from the time part of its datetime
        // in the minutes, so that no comparison depends on the seconds
        getEntityManager().persist(new ExtractEvent(5, "e5",
                LocalDate.of(2024, 3, 10), LocalTime.of(8, 16),
                LocalDateTime.of(2024, 3, 10, 8, 15, 30)));
        transaction.commit();
        getEntityManager().clear();
    }
}
