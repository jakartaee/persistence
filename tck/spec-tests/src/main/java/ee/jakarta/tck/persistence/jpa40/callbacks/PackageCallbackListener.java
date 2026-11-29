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

import jakarta.persistence.PreInsert;
import jakarta.persistence.PostUpdate;
import jakarta.persistence.PreUpdate;

public class PackageCallbackListener {

    public PackageCallbackListener() {
    }

    @PreInsert
    public void preInsert(CallbackEntity entity) {
        CallbackEventLog.record("package-pre-insert");
    }

    @PostUpdate
    public void postUpdate(CallbackEntity entity) {
        CallbackEventLog.record("package-post-update");
    }

    @PreUpdate
    public void preUpdate(CallbackBook book) {
        CallbackEventLog.record("pre-update-" + book.getId());
    }

    @PostUpdate
    public void postUpdate(CallbackBook book) {
        CallbackEventLog.record("post-update-" + book.getId());
    }
}
