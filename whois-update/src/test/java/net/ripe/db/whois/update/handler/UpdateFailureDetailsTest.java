package net.ripe.db.whois.update.handler;

import net.ripe.db.whois.common.rpsl.RpslObject;
import net.ripe.db.whois.update.domain.Update;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UpdateFailureDetailsTest {
    @Test
    void reportsSqlStateAndReferenceWithoutExposingExceptionDetails() {
        final Update update = mock(Update.class);
        when(update.getSubmittedObject()).thenReturn(RpslObject.parse("inetnum: 192.0.2.0 - 192.0.2.255"));
        final String result = UpdateFailureDetails.describe(update,
                new IllegalStateException("wrapper", new SQLException("password=secret", "23000")), mock(Logger.class))
                .getFormattedText();
        assertTrue(result.contains("Database constraint violation"));
        assertTrue(result.contains("23000"));
        assertTrue(result.contains("reference:"));
        assertFalse(result.contains("secret"));
    }
}
