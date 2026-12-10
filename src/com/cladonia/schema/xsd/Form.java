package com.cladonia.schema.xsd;

/**
 * Qualified or unqualified form. Replaces the Castor form flag.
 */
public final class Form {
	public static final Form Qualified = new Form(true);
	public static final Form Unqualified = new Form(false);

	private final boolean qualified;

	private Form(boolean qualified) {
		this.qualified = qualified;
	}

	public boolean isQualified() {
		return qualified;
	}
}
