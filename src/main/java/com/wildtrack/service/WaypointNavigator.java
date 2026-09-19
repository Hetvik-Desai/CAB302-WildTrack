package com.wildtrack.service;

/**
 * Works out the logic for, which waypoint index the scrub bar/Play button should move to.
 * It is separate from TimelineController so this logic can be unit tested.
 */
public class WaypointNavigator {

    private final int waypointCount;

    public WaypointNavigator(int waypointCount) {
        // Never let this be negative - a species with zero records still needs
        // "no waypoints" navigator instead of throwing.
        this.waypointCount = Math.max(waypointCount, 0);
    }

    public int getWaypointCount() {
        return waypointCount;
    }

    /** Highest valid waypoint index - 0 if there are no waypoints at all. */
    public int getMaxIndex() {
        return waypointCount == 0 ? 0 : waypointCount - 1;
    }

    /** Forces an index to stay within the valid waypoint range. */
    public int clampIndex(int index) {
        if (index < 0) {
            return 0;
        }
        if (index > getMaxIndex()) {
            return getMaxIndex();
        }
        return index;
    }

    /** True, if we're not on the last waypoint yet. */
    public boolean hasNext(int currentIndex) {
        return waypointCount > 1 && currentIndex < getMaxIndex();
    }

    /**
     * The next index play should move to, Stop at the last waypoint instead of wrapping back to the start.
     */
    public int nextIndex(int currentIndex) {
        if (!hasNext(currentIndex)) {
            return clampIndex(currentIndex);
        }
        return currentIndex + 1;
    }
}
