package com.wildtrack.controller;
import org.junit.jupiter.api.Test;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;

class MapControllerTest {

    @Test
    void emptyRouteProducesErrorMessage() {
        String error = MapController.errorMessage(Collections.emptyList());
        assertNotNull(error);
    }
}