package anon.def9a2a4.blockships.ship;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Where a falling hull stops, one column at a time. Solid ground fills everything up to block 63, top at 64. */
class ShipFallTest {
    private static float land(double bottom, float vy) { return ShipPhysics.fallStep(y -> y <= 63, bottom, vy); }

    @Test void fallsFreelyInAir() { assertEquals(-0.5f, land(70, -0.5f)); }

    @Test void stopsOnTheSurface() {
        assertEquals(-0.3f, land(64.3, -0.5f), 1e-5);
        assertEquals(0f, land(64, -0.08f));
    }

    @Test void neverSkipsAThinFloor() {
        assertEquals(-1f, ShipPhysics.fallStep(y -> y == 63, 65, -5f), 1e-5);
    }

    /** Parking rounds the height to a quarter block, up to an eighth into the floor. It used to sink a whole block. */
    @Test void aHullSlightlyInItsFloorComesBackUp() {
        assertEquals(0.05f, land(63.95, -0.08f), 1e-5);
        assertEquals(0.125f, ShipPhysics.fallStep(y -> y == 63, 63.875, -0.08f), 1e-5);
    }

    /** Buried deep in a hillside: it may settle to the next block, never through solid ground. */
    @Test void aBuriedHullStopsAtTheNextBlock() {
        assertEquals(-0.08f, land(60.3, -0.08f), 1e-5);
        assertEquals(-0.3f, land(60.3, -0.5f), 1e-5);
        assertEquals(0f, land(60, -0.5f));
    }

    @Test void parkingAgainAndAgainDoesNotSink() {
        double keel = -1.3, y = 64 - keel;
        for (int park = 0; park < 20; park++) {
            y = Math.round(y * 4) / 4.0;
            for (int tick = 0; tick < 40; tick++) y += land(y + keel, -0.08f);
        }
        assertEquals(64, y + keel, 0.01);
    }
}
