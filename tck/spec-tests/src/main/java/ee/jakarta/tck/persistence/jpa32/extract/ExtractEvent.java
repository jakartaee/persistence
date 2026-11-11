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

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity(name = "Jpa32ExtractEvent")
@Table(name = "JPA32_EXTRACT_EVENT")
public class ExtractEvent {

    @Id
    @Column(name = "ID")
    private Integer id;

    @Column(name = "NAME")
    private String name;

    @Column(name = "EVENT_DATE")
    private LocalDate eventDate;

    @Column(name = "EVENT_TIME")
    private LocalTime eventTime;

    @Column(name = "EVENT_DATE_TIME")
    private LocalDateTime eventDateTime;

    public ExtractEvent() {
    }

    public ExtractEvent(Integer id, String name, LocalDate eventDate, LocalTime eventTime,
            LocalDateTime eventDateTime) {
        this.id = id;
        this.name = name;
        this.eventDate = eventDate;
        this.eventTime = eventTime;
        this.eventDateTime = eventDateTime;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public LocalTime getEventTime() {
        return eventTime;
    }

    public LocalDateTime getEventDateTime() {
        return eventDateTime;
    }
}
