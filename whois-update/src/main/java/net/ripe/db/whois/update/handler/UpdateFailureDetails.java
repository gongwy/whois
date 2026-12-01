package net.ripe.db.whois.update.handler;

import net.ripe.db.whois.common.Message;
import net.ripe.db.whois.common.dao.jdbc.ObjectAlreadyExistsException;
import net.ripe.db.whois.update.domain.Update;
import net.ripe.db.whois.update.domain.UpdateMessages;
import org.slf4j.Logger;

import java.sql.SQLException;
import java.util.UUID;

/** Produces operator-facing diagnostics without returning database credentials or stack traces. */
final class UpdateFailureDetails {
    private UpdateFailureDetails() {}

    static Message describe(final Update update, final RuntimeException error, final Logger logger) {
        final String reference = UUID.randomUUID().toString();
        logger.error("WHOIS update failure reference {} for {}", reference, update.getSubmittedObject().getFormattedKey(), error);
        Throwable cause = error;
        SQLException sqlError = null;
        while (cause != null) {
            if (cause instanceof ObjectAlreadyExistsException) {
                return UpdateMessages.objectAlreadyExists(update.getSubmittedObject());
            }
            if (cause instanceof SQLException sql && sqlError == null) {
                sqlError = sql;
            }
            if (cause.getCause() == cause) break;
            cause = cause.getCause();
        }
        if (sqlError != null) {
            final String state = sqlError.getSQLState();
            final String category;
            if (state != null && state.startsWith("08")) category = "Database connection failure";
            else if (state != null && state.startsWith("23")) category = "Database constraint violation";
            else if (state != null && (state.startsWith("40") || state.equals("41000"))) category = "Database transaction conflict or deadlock";
            else if (state != null && state.startsWith("22")) category = "Invalid or out-of-range database value";
            else if (state != null && state.startsWith("42")) category = "Database query or schema error";
            else if (state != null && state.startsWith("HYT")) category = "Database request timed out";
            else category = "Database operation failed";
            return UpdateMessages.diagnosticError(category, state == null ? "unknown" : state, reference);
        }
        return UpdateMessages.diagnosticError("Internal update failure (" + error.getClass().getSimpleName() + ")", "n/a", reference);
    }
}
