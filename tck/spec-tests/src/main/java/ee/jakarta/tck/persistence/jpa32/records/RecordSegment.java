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

package ee.jakarta.tck.persistence.jpa32.records;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entity with two embedded attributes of the same nested record type, each
 * mapped to its own columns via attribute overrides.
 */
@Entity(name = "Jpa32RecordSegment")
@Table(name = "JPA32_RECORD_SEGMENT")
public class RecordSegment {

    @Id
    @Column(name = "ID")
    private Integer id;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "x", column = @Column(name = "POINT_A_X")),
            @AttributeOverride(name = "y", column = @Column(name = "POINT_A_Y"))
    })
    private Point pointA;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "x", column = @Column(name = "POINT_B_X")),
            @AttributeOverride(name = "y", column = @Column(name = "POINT_B_Y"))
    })
    private Point pointB;

    @Embeddable
    public record Point(Integer x, Integer y) {
    }

    public RecordSegment() {
    }

    public RecordSegment(Integer id, Point pointA, Point pointB) {
        this.id = id;
        this.pointA = pointA;
        this.pointB = pointB;
    }

    public Integer getId() {
        return id;
    }

    public Point getPointA() {
        return pointA;
    }

    public Point getPointB() {
        return pointB;
    }
}
