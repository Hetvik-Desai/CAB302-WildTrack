package com.wildtrack.service;

import com.wildtrack.model.CorrelatedRow;
import com.wildtrack.model.EnvironmentalData;
import com.wildtrack.model.MigrationRecord;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CorrelationServiceTest {

    private List<MigrationRecord> records;

    private MigrationRecord migration(String region, String date) {
        MigrationRecord record = new MigrationRecord();
        record.setRegion(region);
        record.setRecordDate(date);
        return record;
    }

    private EnvironmentalData env(String region, String type, double value, String unit, String date) {
        EnvironmentalData eData = new EnvironmentalData();
        eData.setRegion(region);
        eData.setVariableType(type);
        eData.setValue(value);
        eData.setUnit(unit);
        eData.setRecordedDate(date);
        return eData;
    }

    // Matching Rules

    @Test
    void sameRegionSameDay_dataMatches() {
        var records = List.of(migration("Mexico", "15-06-2024"));
        var envData = List.of(env("Mexico", "temperature", 3.0, "celsius", "15-06-2024"));

        List<CorrelatedRow> rows = CorrelationService.buildRows(records, envData, "temperature");

        assertEquals(1, rows.size());
        CorrelatedRow row = rows.get(0);
        assertEquals("Mexico", row.getRegion());
        assertEquals("15-06-2024", row.getMigrationDate());
        assertEquals("15-06-2024", row.getEnvironmentalDataDate());
        assertEquals(3.0, row.getValue(), 0.001);
        assertEquals("celsius", row.getUnit());
    }

    @Test
    void data30DaysAheadRecord_dataIncluded() {
        var records = List.of(migration("Mexico", "15-06-2024"));
        var envData = List.of(env("Mexico", "temperature", 3.0, "celsius", "15-07-2024"));

        assertEquals(1, CorrelationService.buildRows(records, envData, "temperature").size());
    }

    @Test
    void data30DaysBeforeRecord_dataIncluded() {
        var records = List.of(migration("Mexico", "15-06-2024"));
        var envData = List.of(env("Mexico", "temperature", 3.0, "celsius", "16-05-2024"));

        assertEquals(1, CorrelationService.buildRows(records, envData, "temperature").size());
    }

    @Test
    void data31DaysAheadRecord_dataExcluded() {
        var records = List.of(migration("Mexico", "15-06-2024"));
        var envData = List.of(env("Mexico", "temperature", 3.0, "celsius", "16-07-2024"));

        assertTrue(CorrelationService.buildRows(records, envData, "temperature").isEmpty());
    }

    @Test
    void data31DaysBeforeRecord_dataExcluded() {
        var records = List.of(migration("Mexico", "15-06-2024"));
        var envData = List.of(env("Mexico", "temperature", 3.0, "celsius", "15-05-2024"));

        assertTrue(CorrelationService.buildRows(records, envData, "temperature").isEmpty());
    }

    @Test
    void differentRegion_dataExcluded() {
        var records = List.of(migration("Arctic", "15-06-2023"));
        var envData = List.of(env("Mexico", "temperature", 18.3, "celsius", "15-06-2023"));

        assertTrue(CorrelationService.buildRows(records, envData, "temperature").isEmpty());
    }

    // Variable Filtering

    @Test
    void differentDataType_recordExcluded() {
        var records = List.of(migration("Mexico", "15-06-2023"));
        var envData = List.of(env("Mexico", "temperature", 18.3, "celsius", "15-06-2023"));

        assertTrue(CorrelationService.buildRows(records, envData, "rainfall").isEmpty());
    }

    @Test
    void mixedDataTypes_selectedDataTypeIncluded() {
        var records = List.of(migration("Arctic", "15-06-2023"));
        var envData = List.of(
                env("Arctic", "temperature", 4.2, "celsius", "15-06-2023"),
                env("Arctic", "rainfall", 22.0, "mm", "15-06-2023"));

        List<CorrelatedRow> rows = CorrelationService.buildRows(records, envData, "rainfall");

        assertEquals(1, rows.size());
        assertEquals("mm", rows.get(0).getUnit());
    }

    @Test
    void multipleReadings_eachMatchedReadingGetsARow() {
        var records = List.of(
                migration("Arctic", "15-06-2023"),
                migration("Arctic", "18-06-2024"));
        var envData = List.of(
                env("Arctic", "temperature", 4.2, "celsius", "15-06-2023"),
                env("Arctic", "temperature", 5.0, "celsius", "18-06-2024"));

        assertEquals(2, CorrelationService.buildRows(records, envData, "temperature").size());
    }
}
