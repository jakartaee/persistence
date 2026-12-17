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

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Entity used to verify the Criteria API {@code localDate()}, {@code localTime()}
 * and {@code localDateTime()} functions and the JPQL {@code LOCAL DATE},
 * {@code LOCAL TIME} and {@code LOCAL DATETIME} functions against
 * {@link LocalDate}, {@link LocalTime} and {@link LocalDateTime} attributes.
 */
@Entity(name = "Jpa31DateTimeEntry")
@Table(name = "JPA31_DATE_TIME_ENTRY")
public class DateTimeEntry {

    @Id
    private Integer entryId;

    private LocalDate dateValue;

    private LocalTime timeValue;

    private LocalDateTime dateTimeValue;

    public DateTimeEntry() {
    }

    public DateTimeEntry(Integer entryId, LocalDate dateValue, LocalTime timeValue,
                         LocalDateTime dateTimeValue) {
        this.entryId = entryId;
        this.dateValue = dateValue;
        this.timeValue = timeValue;
        this.dateTimeValue = dateTimeValue;
    }

    public Integer getEntryId() {
        return entryId;
    }

    public LocalDate getDateValue() {
        return dateValue;
    }

    public LocalTime getTimeValue() {
        return timeValue;
    }

    public LocalDateTime getDateTimeValue() {
        return dateTimeValue;
    }
}
