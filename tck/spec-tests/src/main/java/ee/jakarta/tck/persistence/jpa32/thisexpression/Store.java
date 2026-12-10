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
 * Entity with a numeric attribute (orderTimestamp) used to verify a JPQL DELETE
 * statement that compares "this.orderTimestamp" with a parameter using >.
 */
@Entity
public class Store {

    @Id
    private long purchaseId;

    private String customer;

    private long orderTimestamp;

    public Store() {
    }

    public static Store of(long orderTimestamp, String customer, long purchaseId) {
        Store inst = new Store();
        inst.purchaseId = purchaseId;
        inst.customer = customer;
        inst.orderTimestamp = orderTimestamp;
        return inst;
    }

    public long getPurchaseId() {
        return purchaseId;
    }

    public void setPurchaseId(long purchaseId) {
        this.purchaseId = purchaseId;
    }

    public String getCustomer() {
        return customer;
    }

    public void setCustomer(String customer) {
        this.customer = customer;
    }

    public long getOrderTimestamp() {
        return orderTimestamp;
    }

    public void setOrderTimestamp(long orderTimestamp) {
        this.orderTimestamp = orderTimestamp;
    }
}
