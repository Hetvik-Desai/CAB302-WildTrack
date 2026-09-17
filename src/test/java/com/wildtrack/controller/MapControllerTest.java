package com.wildtrack.controller;

import com.wildtrack.model.MigrationRecord;
import org.junit.jupiter.api.Test;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class MapControllerTest {

    @Test
    void emptyRouteProducesErrorMessage() {
        String error = MapController.errorMessageFor(Collections.emptyList());
        assertNotNull(error);
    }

}