package com.wildtrack.service;

import com.wildtrack.model.CorrelatedRow;
import com.wildtrack.model.EnvironmentalData;
import com.wildtrack.model.MigrationRecord;

import java.util.List;

public class CorrelationService {
    public static final int TIME_SCOPE = 30;

    public static List<CorrelatedRow> buildRows(List<MigrationRecord> records,
                                                List<EnvironmentalData> envData,
                                                String variableType) {
        return List.of();
    }
}
