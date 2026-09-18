package com.wildtrack.dao;

import com.wildtrack.model.EnvironmentalData;
import java.util.List;

public interface EnvironmentalDataDAO {
    /**
     * Returns all environmental readings for the given regions ==> sorted by date.
     */
    List<EnvironmentalData> findByRegions(List<String> regions);
}