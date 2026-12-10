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

package ee.jakarta.tck.persistence.jpa32.booleanrestriction;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity(name = "Jpa32BooleanFraction")
@Table(name = "JPA32_BOOLEAN_FRACTION")
public class BooleanFraction {

    @Id
    @Column(name = "ID")
    private Integer id;

    @Column(name = "NAME")
    private String name;

    @Column(name = "NUMERATOR")
    private int numerator;

    @Column(name = "DENOMINATOR")
    private int denominator;

    @Column(name = "REDUCED", nullable = false)
    private boolean reduced;

    public BooleanFraction() {
    }

    public BooleanFraction(Integer id, String name, int numerator, int denominator, boolean reduced) {
        this.id = id;
        this.name = name;
        this.numerator = numerator;
        this.denominator = denominator;
        this.reduced = reduced;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getNumerator() {
        return numerator;
    }

    public int getDenominator() {
        return denominator;
    }

    public boolean isReduced() {
        return reduced;
    }
}
