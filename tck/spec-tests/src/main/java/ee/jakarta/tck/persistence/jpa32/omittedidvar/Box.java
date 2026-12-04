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
 * Simple entity used to verify JPQL arithmetic expressions in UPDATE SET
 * clauses.
 */
@Entity
public class Box {

    @Id
    private String boxIdentifier;

    private int depth;

    private int width;

    private int height;

    public Box() {
    }

    public static Box of(String id, int depth, int width, int height) {
        Box box = new Box();
        box.boxIdentifier = id;
        box.depth = depth;
        box.width = width;
        box.height = height;
        return box;
    }

    public String getBoxIdentifier() {
        return boxIdentifier;
    }

    public void setBoxIdentifier(String boxIdentifier) {
        this.boxIdentifier = boxIdentifier;
    }

    public int getDepth() {
        return depth;
    }

    public void setDepth(int depth) {
        this.depth = depth;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    @Override
    public String toString() {
        return "Box(" + boxIdentifier + "):" + depth + "x" + width + "x" + height;
    }
}
