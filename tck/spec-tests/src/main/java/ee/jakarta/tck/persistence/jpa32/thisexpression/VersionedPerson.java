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
import jakarta.persistence.Version;

@Entity 
public class VersionedPerson {
    @Id
    private Long id;

    private String firstName;

    private String lastName;

    @Version
    private long version;

    public VersionedPerson() {
    }

    public static VersionedPerson of(Long id, String firstName, String lastName) {
        VersionedPerson person = new VersionedPerson();
        person.id = id;
        person.firstName = firstName;
        person.lastName = lastName;
        return person;
    }

    public long getId() {
        return id;
    }

    public void setSsnId(long id) {
        this.id = id;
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

    public long getVersion() {
        return version;
    }

    public void setVersion(long version) {
        this.version = version;
    }

}