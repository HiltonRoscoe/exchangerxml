package com.cladonia.schema.xsd;

/**
 * The final set on a schema or type.
 */
public final class FinalList {
	private final boolean all;
	private final boolean extension;
	private final boolean restriction;

	public FinalList(boolean all, boolean extension, boolean restriction) {
		this.all = all;
		this.extension = extension;
		this.restriction = restriction;
	}

	public boolean hasAll() {
		return all;
	}

	public boolean hasExtension() {
		return extension;
	}

	public boolean hasRestriction() {
		return restriction;
	}
}
