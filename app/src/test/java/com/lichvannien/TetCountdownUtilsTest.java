
package com.lichvannien;

import com.lichvannien.utilities.TetCountdownUtils;

import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

public class TetCountdownUtilsTest {

    // TC01: Kiem tra ngay Tet nam 2027
    @Test
    public void testNextTetDate() {

        assertArrayEquals(
                new int[]{6, 2, 2027},
                TetCountdownUtils.getNextTetDate(
                        6, 12, 2026
                )
        );
    }

    // TC02: Dem nguoc tu ngay 06/12/2026
    @Test
    public void testCountdownDecember2026() {

        assertEquals(
                62,
                TetCountdownUtils.getDaysUntilTet(
                        6, 12, 2026
                )
        );
    }

    // TC03: Dem nguoc tu dau nam 2027
    @Test
    public void testCountdownJanuary2027() {

        assertEquals(
                36,
                TetCountdownUtils.getDaysUntilTet(
                        1, 1, 2027
                )
        );
    }

    // TC04: Mot ngay truoc Tet
    @Test
    public void testOneDayBeforeTet() {

        assertEquals(
                1,
                TetCountdownUtils.getDaysUntilTet(
                        5, 2, 2027
                )
        );
    }

    // TC05: Dung ngay mung 1 Tet
    @Test
    public void testOnTetDay() {

        assertEquals(
                0,
                TetCountdownUtils.getDaysUntilTet(
                        6, 2, 2027
                )
        );
    }

    // TC06: Sau Tet, chuyen sang nam tiep theo
    @Test
    public void testAfterTet() {

        assertArrayEquals(
                new int[]{26, 1, 2028},
                TetCountdownUtils.getNextTetDate(
                        7, 2, 2027
                )
        );
    }

    // TC07: Kiem tra ngay khong hop le
    @Test(expected = IllegalArgumentException.class)
    public void testInvalidDate() {

        TetCountdownUtils.getDaysUntilTet(
                31, 2, 2027
        );
    }

    // TC08: Kiem tra gioi han nam
    @Test(expected = IllegalArgumentException.class)
    public void testYearOutOfRange() {

        TetCountdownUtils.getDaysUntilTet(
                1, 1, 2101
        );
    }

    // TC09: Tet tiep theo vuot pham vi ho tro
    @Test(expected = IllegalArgumentException.class)
    public void testNextTetOutOfRange() {

        TetCountdownUtils.getNextTetDate(
                31, 12, 2100
        );
    }
}
