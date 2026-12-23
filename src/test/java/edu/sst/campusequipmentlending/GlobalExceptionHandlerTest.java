package edu.sst.campusequipmentlending;

import edu.sst.campusequipmentlending.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {
    @Test
    void unexpectedFailureDoesNotExposeDetails() {
        var request = new MockHttpServletRequest("GET", "/api/profiles");
        var response = new GlobalExceptionHandler().catchAll(new IllegalStateException("private detail"), request);
        assertEquals(500, response.getStatusCode().value());
        var body = response.getBody();
        assertNotNull(body);
        assertEquals(500, body.status());
        assertEquals("/api/profiles", body.path());
        assertEquals("Internal server error", body.message());
        assertTrue(body.errors().isEmpty());
    }
}
