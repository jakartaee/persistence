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

package ee.jakarta.tck.persistence.jpa32.booleanrestriction;

import ee.jakarta.tck.persistence.common.PMClientBase;
import jakarta.persistence.EntityTransaction;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Jpa32BooleanRestrictionClient extends PMClientBase {

    public JavaArchive createDeployment() throws Exception {
        String packageName = Jpa32BooleanRestrictionClient.class.getPackageName();
        String[] classes = {packageName + ".BooleanFraction"};
        return createDeploymentJar("jpa_jpa32_booleanrestriction.jar", packageName, classes);
    }

    @BeforeEach
    public void setup() throws Exception {
        super.setup();
        createDeployment();
        removeTestData();
        createTestData();
    }

    /**
     * Tests a {@code boolean} attribute compared to a {@code boolean} parameter
     * in a {@code WHERE} clause together with another condition. The test
     * verifies that a {@code LIKE} condition and a {@code boolean} comparison
     * combined with {@code AND} select only the matching entities, for both
     * {@code true} and {@code false} parameter values, and that the result is
     * ordered by the requested attributes.
     */
    @Test
    public void booleanParameterWithLikeRestrictionTest() {
        List<Integer> reduced = getEntityManager()
                .createQuery("SELECT e.id FROM Jpa32BooleanFraction e "
                        + "WHERE e.name LIKE ?1 ESCAPE ?2 AND e.reduced = ?3 "
                        + "ORDER BY e.denominator, e.numerator DESC", Integer.class)
                .setParameter(1, "%Four%")
                .setParameter(2, "\\")
                .setParameter(3, true)
                .getResultList();
        assertEquals(List.of(3, 1), reduced);

        List<Integer> notReduced = getEntityManager()
                .createQuery("SELECT e.id FROM Jpa32BooleanFraction e "
                        + "WHERE e.name LIKE ?1 ESCAPE ?2 AND e.reduced = ?3 "
                        + "ORDER BY e.denominator, e.numerator DESC", Integer.class)
                .setParameter(1, "%Four%")
                .setParameter(2, "\\")
                .setParameter(3, false)
                .getResultList();
        assertEquals(List.of(2), notReduced);
    }

    private void createTestData() {
        EntityTransaction transaction = getEntityTransaction();
        transaction.begin();
        getEntityManager().persist(new BooleanFraction(1, "One Fourth", 1, 4, true));
        getEntityManager().persist(new BooleanFraction(2, "Two Fourths", 2, 4, false));
        getEntityManager().persist(new BooleanFraction(3, "Three Fourths", 3, 4, true));
        getEntityManager().persist(new BooleanFraction(4, "One Half", 1, 2, true));
        transaction.commit();
        getEntityManager().clear();
    }
}
