package com.wildtrack.service;

import com.wildtrack.model.Sighting;
import java.time.LocalDateTime;
import java.util.List;

public class MapService {

    // TODO: replace with SightingDAO once the database layer exists
    public List<Sighting> getAllSightings() {
        return List.of(
                new Sighting(1, 1, -42.88, 147.33, LocalDateTime.of(2026, 3, 12, 9, 0)),
                new Sighting(2, 1, -33.87, 151.21, LocalDateTime.of(2026, 4, 2, 14, 30)),
                new Sighting(3, 2,  35.68, 139.69, LocalDateTime.of(2026, 5, 18, 8, 15)),
                new Sighting(4, 2,  64.13, -21.90, LocalDateTime.of(2026, 6, 1, 11, 0)),
                new Sighting(5, 3, -54.42, -36.59, LocalDateTime.of(2026, 7, 9, 16, 45)),
                new Sighting(6, 3,   0.00,   0.00, LocalDateTime.of(2026, 8, 21, 12, 0))
        );
    }
}