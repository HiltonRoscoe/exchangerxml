package com.cladonia.schema.xsd;

/**
 * A schema document could not be loaded.
 */
public class SchemaException extends Exception {
	public SchemaException(String message) {
		super(message);
	}

	public SchemaException(String message, Throwable cause) {
		super(message, cause);
	}
}
