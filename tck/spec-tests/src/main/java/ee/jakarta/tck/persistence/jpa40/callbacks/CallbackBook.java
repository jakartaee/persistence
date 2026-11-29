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

package ee.jakarta.tck.persistence.jpa40.callbacks;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import java.util.HashSet;
import java.util.Set;

@Entity(name = "Jpa40CallbackBook")
@Table(name = "JPA40_CALLBACK_BOOK")
public class CallbackBook {
    @Id
    private String id;

    @ElementCollection
    @CollectionTable(name = "JPA40_CALLBACK_BOOK_TAGS")
    private Set<String> tags = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "JPA40_CALLBACK_CITATION",
            joinColumns = @JoinColumn(name = "CITING_ID"),
            inverseJoinColumns = @JoinColumn(name = "CITED_ID"))
    private Set<CallbackBook> citations = new HashSet<>();

    @ManyToMany(mappedBy = "citations")
    private Set<CallbackBook> citedBy = new HashSet<>();

    public CallbackBook() {
    }

    public CallbackBook(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public Set<String> getTags() {
        return tags;
    }

    public Set<CallbackBook> getCitations() {
        return citations;
    }

    public Set<CallbackBook> getCitedBy() {
        return citedBy;
    }
}
