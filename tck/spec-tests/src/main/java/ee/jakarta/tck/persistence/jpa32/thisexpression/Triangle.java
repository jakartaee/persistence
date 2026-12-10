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
package ee.jakarta.tck.persistence.jpa32.thisexpression;

import jakarta.persistence.Basic;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/**
 * Entity used to verify a JPQL UPDATE statement that assigns to attributes
 * qualified with "this." (this.sideA, this.perimeter).
 */
@Entity
public class Triangle {

    @Id
    private Integer distinctKey;

    @Basic(optional = false)
    private short perimeter;

    private int sideA;

    private int sideB;

    private int sideC;

    public Triangle() {
    }

    public static Triangle of(int distinctKey, int side1, int side2, int side3) {
        Triangle inst = new Triangle();
        inst.distinctKey = distinctKey;
        inst.sideA = side1;
        inst.sideB = side2;
        inst.sideC = side3;
        inst.perimeter = (short) (side1 + side2 + side3);
        return inst;
    }

    public Integer getDistinctKey() {
        return distinctKey;
    }

    public void setDistinctKey(Integer distinctKey) {
        this.distinctKey = distinctKey;
    }

    public short getPerimeter() {
        return perimeter;
    }

    public void setPerimeter(short perimeter) {
        this.perimeter = perimeter;
    }

    public int getSideA() {
        return sideA;
    }

    public void setSideA(int sideA) {
        this.sideA = sideA;
    }

    public int getSideB() {
        return sideB;
    }

    public void setSideB(int sideB) {
        this.sideB = sideB;
    }

    public int getSideC() {
        return sideC;
    }

    public void setSideC(int sideC) {
        this.sideC = sideC;
    }
}
