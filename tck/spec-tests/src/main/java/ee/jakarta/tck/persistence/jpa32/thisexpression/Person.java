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
 * Entity used to verify JPQL UPDATE statements that use id(this) in the WHERE
 * clause when the optional entity identification variable is omitted.
 */
@Entity
public class Person {

    @Id
    private long ssnId;

    private String firstName;

    private String lastName;

    public Person() {
    }

    public static Person of(long ssnId, String firstName, String lastName) {
        Person p = new Person();
        p.ssnId = ssnId;
        p.firstName = firstName;
        p.lastName = lastName;
        return p;
    }

    public long getSsnId() {
        return ssnId;
    }

    public void setSsnId(long ssnId) {
        this.ssnId = ssnId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
}
