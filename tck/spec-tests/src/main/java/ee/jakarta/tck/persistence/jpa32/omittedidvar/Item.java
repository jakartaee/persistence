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
 * Entity used to verify JPQL aggregate functions (MAX, MIN, AVG) over an
 * entity attribute (price) when the optional entity identification variable
 * is omitted.
 */
@Entity
public class Item {

    @Id
    private String id;

    private String name;

    private double price;

    public Item() {
    }

    public static Item of(String id, String name, double price) {
        Item inst = new Item();
        inst.id = id;
        inst.name = name;
        inst.price = price;
        return inst;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
