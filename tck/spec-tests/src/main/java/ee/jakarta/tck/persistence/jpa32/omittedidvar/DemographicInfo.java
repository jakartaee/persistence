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

import java.math.BigDecimal;
import java.math.BigInteger;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/**
 * Entity used to verify JPQL arithmetic expressions in the SELECT clause
 * (publicDebt / numFullTimeWorkers) when the optional entity identification
 * variable is omitted.
 */
@Entity
public class DemographicInfo {

    @Id
    private long id;

    private int yearCollected;

    private BigDecimal publicDebt;

    private BigDecimal intragovernmentalDebt;

    private BigInteger numFullTimeWorkers;

    public DemographicInfo() {
    }

    public static DemographicInfo of(long id, int yearCollected, long numFullTimeWorkers,
                                     double intragovernmentalDebt, double publicDebt) {
        DemographicInfo inst = new DemographicInfo();
        inst.id = id;
        inst.yearCollected = yearCollected;
        inst.numFullTimeWorkers = BigInteger.valueOf(numFullTimeWorkers);
        inst.intragovernmentalDebt = BigDecimal.valueOf(intragovernmentalDebt);
        inst.publicDebt = BigDecimal.valueOf(publicDebt);
        return inst;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getYearCollected() {
        return yearCollected;
    }

    public void setYearCollected(int yearCollected) {
        this.yearCollected = yearCollected;
    }

    public BigDecimal getPublicDebt() {
        return publicDebt;
    }

    public void setPublicDebt(BigDecimal publicDebt) {
        this.publicDebt = publicDebt;
    }

    public BigDecimal getIntragovernmentalDebt() {
        return intragovernmentalDebt;
    }

    public void setIntragovernmentalDebt(BigDecimal intragovernmentalDebt) {
        this.intragovernmentalDebt = intragovernmentalDebt;
    }

    public BigInteger getNumFullTimeWorkers() {
        return numFullTimeWorkers;
    }

    public void setNumFullTimeWorkers(BigInteger numFullTimeWorkers) {
        this.numFullTimeWorkers = numFullTimeWorkers;
    }
}
