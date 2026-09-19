package com.wildtrack.service;

/**
 * Works out which waypoint index the scrub bar/Play button should move to.
 * Kept separate from TimelineController so this logic can be unit tested
 * without touching any JavaFX classes - same idea as the AuthResult split
 * used for LoginController.
 */
public class WaypointNavigator {

    private final int waypointCount;

    public WaypointNavigator(int waypointCount) {
        // Never let this go negative - a species with zero records still needs
        // a sensible "no waypoints" navigator instead of throwing.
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

    /** True if Play can still step forward from this index - i.e. we're not on the last waypoint yet. */
    public boolean hasNext(int currentIndex) {
        return waypointCount > 1 && currentIndex < getMaxIndex();
    }

    /**
     * The next index Play should move to. Stops at the last waypoint instead of
     * wrapping back to the start - a replay that loops forever isn't obviously
     * "finished" to the user, a replay that stops is.
     */
    public int nextIndex(int currentIndex) {
        if (!hasNext(currentIndex)) {
            return clampIndex(currentIndex);
        }
        return currentIndex + 1;
    }
}
