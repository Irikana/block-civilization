package com.blockcivilization.compass;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CompassMarkers {
    private static final List<CompassMarker> markers = new ArrayList<>();

    public static void addMarker(CompassMarker marker) {
        markers.add(marker);
    }

    public static void removeMarker(CompassMarker marker) {
        markers.remove(marker);
    }

    public static List<CompassMarker> getMarkers() {
        return Collections.unmodifiableList(markers);
    }

    public static void clearMarkers() {
        markers.clear();
    }
}
