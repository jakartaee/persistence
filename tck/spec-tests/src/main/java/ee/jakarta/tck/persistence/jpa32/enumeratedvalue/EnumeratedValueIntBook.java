/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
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

package ee.jakarta.tck.persistence.jpa32.enumeratedvalue;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity(name = "Jpa32EnumeratedValueIntBook")
@Table(name = "JPA32_ENUMERATED_VALUE_INT_BOOK")
public class EnumeratedValueIntBook {

    @Id
    @Column(name = "ID")
    private Integer id;

    @Enumerated(EnumType.ORDINAL)
    @Column(name = "CONDITION_CODE")
    private BookCondition condition;

    public EnumeratedValueIntBook() {
    }

    public EnumeratedValueIntBook(Integer id, BookCondition condition) {
        this.id = id;
        this.condition = condition;
    }

    public Integer getId() {
        return id;
    }

    public BookCondition getCondition() {
        return condition;
    }
}
