package smartloc.truckphone.features.tracking.modelTest;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import androidx.annotation.Nullable;
import smartloc.truckphone.features.tracking.model.Position;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;


public class PositionTest_01 {

    @Nullable
    private Position pos;

    @Before
    public void setUp() throws Exception {
        pos = new Position("1000000", "2.22", "3.33");
    }

    @After
    public void tearDown() throws Exception {
        pos = null;
    }

    @Test
    public void getLongitude_test() {
        assertSame("2.22", pos.getLongitude());
    }

    @Test
    public void getLatitude() {
        assertEquals("3.33", pos.getLatitude());
    }
}