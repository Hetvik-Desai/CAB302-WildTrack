package com.wildtrack.service;

import com.wildtrack.model.MigrationRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


class ResearchRecordFilterTest {

    private List<MigrationRecord> records;

    private MigrationRecord make(String region, String date) {
        MigrationRecord record = new MigrationRecord();
        record.setRegion(region);
        record.setRecordDate(date);
        return record;
    }

    @BeforeEach
    void setUp() {
        //This test data is directly pulled from the database for temperature recordings of the Arctic Tern migration points
        records = List.of(
                make("Antarctic", "27-11-2024"),
                make("Arctic", "15-06-2023"),
                make("Arctic", "18-06-2024"),
                make("North Atlantic", "20-08-2023"),
                make("North Atlantic", "22-08-2024")
        );
    }

    @Test
    void allRegionsAndAllYears_returnsAllRecords(){
        assertEquals(5,ResearchRecordFilter.filter(records, "All regions", "All years").size());
    }

    @Test
    void regionFilter_returnsOnlyThatRegionRecords(){
        assertEquals(2,ResearchRecordFilter.filter(records, "Arctic", "All years").size());
    }

    @Test
    void differentRegionFilter_returnsRegionWithFewerRecords(){
        assertEquals(1,ResearchRecordFilter.filter(records, "Antarctic", "All years").size());
    }

    @Test
    void noMatchingRegion_returnEmptyList(){
        assertTrue(ResearchRecordFilter.filter(records, "Canada", "All years").isEmpty());
    }

    @Test
    void yearFilter_returnsOnlyThatYearsRecords(){
        assertEquals(2,ResearchRecordFilter.filter(records, "All regions", "2023").size());
    }

    @Test
    void otherYearFilter_returnsOtherYearsRecords(){
        assertEquals(3,ResearchRecordFilter.filter(records, "All regions", "2024").size());
    }

    @Test
    void regionAndYear_returnCombinedMatchingRecords(){
        assertEquals(1,ResearchRecordFilter.filter(records, "Arctic", "2024").size());
    }

    @Test
    void noMatchingYear_returnEmptyList(){
        assertTrue(ResearchRecordFilter.filter(records, "Antarctic", "2023").isEmpty());
    }
}
