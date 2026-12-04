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

import java.io.Serializable;
import java.util.Objects;

/**
 * Id class of {@link City}, made of the two id attributes name and stateName.
 */
public class CityId implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;

    private String stateName;

    public CityId() {
    }

    public CityId(String name, String stateName) {
        this.name = name;
        this.stateName = stateName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStateName() {
        return stateName;
    }

    public void setStateName(String stateName) {
        this.stateName = stateName;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof CityId)) {
            return false;
        }
        CityId other = (CityId) o;
        return Objects.equals(name, other.name) && Objects.equals(stateName, other.stateName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, stateName);
    }

    @Override
    public String toString() {
        return name + ", " + stateName;
    }
}
