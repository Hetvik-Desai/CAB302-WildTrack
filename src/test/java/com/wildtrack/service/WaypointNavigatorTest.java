package com.wildtrack.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for WaypointNavigator, which keeps the timeline slider and Play button on a valid waypoint.
 * Checks the last index, keeping an index within range, and stepping forward without going past the end.
 */
class WaypointNavigatorTest {

    private WaypointNavigator navigator;

    // A navigator with 5 waypoints (indexes 0 to 4) is created before each test
    @BeforeEach
    void setUp() {
        navigator = new WaypointNavigator(5);
    }

    @Test
    void maxIndex_isCountMinusOne() {
        assertEquals(4, navigator.getMaxIndex());
    }

    @Test
    void maxIndex_isZero_whenNoWaypoints() {
        WaypointNavigator emptyNavigator = new WaypointNavigator(0);
        assertEquals(0, emptyNavigator.getMaxIndex());
    }

    // clampIndex keeps an index within 0 and the last waypoint
    @Test
    void clampIndex_pullsNegativeValuesUpToZero() {
        assertEquals(0, navigator.clampIndex(-3));
    }

    @Test
    void clampIndex_pullsTooLargeValuesDownToMax() {
        assertEquals(4, navigator.clampIndex(99));
    }

    @Test
    void clampIndex_leavesValidValuesUnchanged() {
        assertEquals(2, navigator.clampIndex(2));
    }

    @Test
    void hasNext_isTrue_whenNotOnLastWaypoint() {
        assertTrue(navigator.hasNext(2));
    }

    @Test
    void hasNext_isFalse_whenOnLastWaypoint() {
        assertFalse(navigator.hasNext(4));
    }

    @Test
    void hasNext_isFalse_whenOnlyOneWaypoint() {
        WaypointNavigator singleWaypointNavigator = new WaypointNavigator(1);
        assertFalse(singleWaypointNavigator.hasNext(0));
    }

    @Test
    void nextIndex_stepsForwardByOne() {
        assertEquals(3, navigator.nextIndex(2));
    }

    @Test
    void nextIndex_staysOnLastWaypoint_insteadOfWrapping() {
        assertEquals(4, navigator.nextIndex(4));
    }
}