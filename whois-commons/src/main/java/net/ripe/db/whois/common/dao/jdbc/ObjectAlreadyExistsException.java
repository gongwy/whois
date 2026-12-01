package net.ripe.db.whois.common.dao.jdbc;

/** A create operation encountered an existing object of the same type and key. */
public class ObjectAlreadyExistsException extends IllegalStateException {
    public ObjectAlreadyExistsException(final int objectTypeId, final String key) {
        super("Object with type: " + objectTypeId + " and pkey: " + key + " already exists");
    }
}
