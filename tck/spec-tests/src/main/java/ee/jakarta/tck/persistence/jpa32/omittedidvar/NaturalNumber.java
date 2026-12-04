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

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/**
 * Entity with an enum attribute (numType) and a boolean attribute (isOdd) used
 * to verify JPQL queries that compare enum attributes with enum literals when
 * the optional entity identification variable is omitted or "this." is used.
 */
@Entity
public class NaturalNumber {

    public enum NumberType {
        ONE, PRIME, COMPOSITE
    }

    @Id
    private long id; // the value itself

    private boolean isOdd;

    private NumberType numType;

    public NaturalNumber() {
    }

    public static NaturalNumber of(int value, boolean isOdd, NumberType numType) {
        NaturalNumber inst = new NaturalNumber();
        inst.id = value;
        inst.isOdd = isOdd;
        inst.numType = numType;
        return inst;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public boolean isOdd() {
        return isOdd;
    }

    public void setOdd(boolean isOdd) {
        this.isOdd = isOdd;
    }

    public NumberType getNumType() {
        return numType;
    }

    public void setNumType(NumberType numType) {
        this.numType = numType;
    }
}
