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

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/**
 * Entity with a numeric id used to verify the JPQL id(this) function in the
 * SELECT, WHERE and ORDER BY clauses.
 */
@Entity
public class Prime {

    @Id
    private long numberId;

    private String name;

    private String romanNumeral;

    private String hex;

    public Prime() {
    }

    public static Prime of(long number, String romanNumeral, String name) {
        Prime inst = new Prime();
        inst.numberId = number;
        inst.romanNumeral = romanNumeral;
        inst.name = name;
        inst.hex = Long.toHexString(number);
        return inst;
    }

    public long getNumberId() {
        return numberId;
    }

    public void setNumberId(long numberId) {
        this.numberId = numberId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRomanNumeral() {
        return romanNumeral;
    }

    public void setRomanNumeral(String romanNumeral) {
        this.romanNumeral = romanNumeral;
    }

    public String getHex() {
        return hex;
    }

    public void setHex(String hex) {
        this.hex = hex;
    }
}
