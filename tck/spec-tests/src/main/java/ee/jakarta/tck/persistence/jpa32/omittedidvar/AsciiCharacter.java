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
 * Entity used to verify JPQL queries that reference entity attributes
 * (hexadecimal, thisCharacter) without the optional entity identification
 * variable.
 */
@Entity
public class AsciiCharacter {

    @Id
    private long id;

    private int numericValue;

    private String hexadecimal;

    private char thisCharacter;

    public AsciiCharacter() {
    }

    public static AsciiCharacter of(int numericValue) {
        AsciiCharacter inst = new AsciiCharacter();
        inst.id = numericValue;
        inst.numericValue = numericValue;
        inst.hexadecimal = Integer.toHexString(numericValue);
        inst.thisCharacter = (char) numericValue;
        return inst;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getNumericValue() {
        return numericValue;
    }

    public void setNumericValue(int numericValue) {
        this.numericValue = numericValue;
    }

    public String getHexadecimal() {
        return hexadecimal;
    }

    public void setHexadecimal(String hexadecimal) {
        this.hexadecimal = hexadecimal;
    }

    public char getThisCharacter() {
        return thisCharacter;
    }

    public void setThisCharacter(char thisCharacter) {
        this.thisCharacter = thisCharacter;
    }
}
