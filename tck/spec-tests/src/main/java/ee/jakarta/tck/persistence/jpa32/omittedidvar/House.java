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

import jakarta.persistence.Basic;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/**
 * Entity with embeddable attributes (garage, kitchen), where the garage embeds
 * a further embeddable (door). Used to verify JPQL UPDATE statements that
 * perform arithmetic on nested embeddable attributes.
 */
@Entity
public class House {

    @Id
    private String parcelId;

    @Basic(optional = false)
    private double area;

    @Embedded
    private Garage garage;

    @Embedded
    private Kitchen kitchen;

    @Basic(optional = false)
    private int numBedrooms;

    public House() {
    }

    public static House of(String parcelId, double area, int numBedrooms, Garage garage, Kitchen kitchen) {
        House h = new House();
        h.parcelId = parcelId;
        h.area = area;
        h.numBedrooms = numBedrooms;
        h.garage = garage;
        h.kitchen = kitchen;
        return h;
    }

    public String getParcelId() {
        return parcelId;
    }

    public void setParcelId(String parcelId) {
        this.parcelId = parcelId;
    }

    public double getArea() {
        return area;
    }

    public void setArea(double area) {
        this.area = area;
    }

    public Garage getGarage() {
        return garage;
    }

    public void setGarage(Garage garage) {
        this.garage = garage;
    }

    public Kitchen getKitchen() {
        return kitchen;
    }

    public void setKitchen(Kitchen kitchen) {
        this.kitchen = kitchen;
    }

    public int getNumBedrooms() {
        return numBedrooms;
    }

    public void setNumBedrooms(int numBedrooms) {
        this.numBedrooms = numBedrooms;
    }
}
