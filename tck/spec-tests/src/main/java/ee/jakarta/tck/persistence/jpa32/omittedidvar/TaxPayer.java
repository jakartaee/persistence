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

import java.util.LinkedHashSet;
import java.util.Set;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/**
 * Entity with an element collection of embeddables, used to verify the
 * IS NOT EMPTY collection comparison and the handling of positional
 * parameters that the query does not declare.
 */
@Entity
public class TaxPayer {

    @Id
    public long ssn;

    public float income;

    @ElementCollection
    public Set<AccountId> bankAccounts;

    public TaxPayer() {
    }

    public TaxPayer(long ssn, float income, AccountId... bankAccounts) {
        this.ssn = ssn;
        this.income = income;
        this.bankAccounts = new LinkedHashSet<>();
        for (AccountId account : bankAccounts) {
            this.bankAccounts.add(account);
        }
    }
}
