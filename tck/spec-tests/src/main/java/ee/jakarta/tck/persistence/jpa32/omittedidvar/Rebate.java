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
import jakarta.persistence.Version;

/**
 * Entity with attributes named "id" and "version" used to verify that a JPQL
 * constructor expression (SELECT NEW) does not misinterpret them as reserved
 * words or operations when the optional entity identification variable is
 * omitted.
 */
@Entity
public class Rebate {

    public enum Status {
        DENIED, SUBMITTED, VERIFIED, PAID
    }

    @Id
    private Integer id;

    private double amount;

    private String customerId;

    private Status status;

    @Version
    private Integer version;

    public Rebate() {
    }

    public Rebate(Integer id, double amount, String customerId, Status status, Integer version) {
        this.id = id;
        this.amount = amount;
        this.customerId = customerId;
        this.status = status;
        this.version = version;
    }

    public static Rebate of(int id, double amount, String customerId, Status status) {
        Rebate inst = new Rebate();
        inst.id = id;
        inst.amount = amount;
        inst.customerId = customerId;
        inst.status = status;
        return inst;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}
