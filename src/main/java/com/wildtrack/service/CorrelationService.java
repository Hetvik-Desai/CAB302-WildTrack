package com.wildtrack.service;

import com.wildtrack.model.CorrelatedRow;
import com.wildtrack.model.EnvironmentalData;
import com.wildtrack.model.MigrationRecord;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class CorrelationService {
    public static final int TIME_SCOPE = 30; //Input for current time scope on days either side of migration movement compared to environmental data

    public static List<CorrelatedRow> buildRows(List<MigrationRecord> records,
                                                List<EnvironmentalData> envData,
                                                String variableType) {
        List<CorrelatedRow> relevant = new ArrayList<>();

        // Only look at readings of the selected type (temperature or rainfall)
        List<EnvironmentalData> filteredByType = envData.stream()
                .filter(e -> e.getVariableType().equalsIgnoreCase(variableType))
                .toList();

        for (EnvironmentalData env : filteredByType) {
            for (MigrationRecord record : records) {
                boolean sameRegion = env.getRegion().equalsIgnoreCase(record.getRegion());
                boolean datesClose = env.getParsedDate() != null && record.getParsedDate() != null
                        && Math.abs(ChronoUnit.DAYS.between(env.getParsedDate(), record.getParsedDate())) <= TIME_SCOPE;

                if (sameRegion && datesClose) {
                    relevant.add(new CorrelatedRow(
                            env.getRegion(), record.getRecordDate(), env.getRecordedDate(),
                            env.getValue(), env.getUnit()));
                    break; // one row per reading, even if several migration records match
                }
            }
        }
        return relevant;
    }
}