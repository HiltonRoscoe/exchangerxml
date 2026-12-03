package com.cladonia.schema.xsd;

/**
 * The block set on an element, type, or schema.
 */
public final class BlockList {
	private final boolean all;
	private final boolean extension;
	private final boolean restriction;
	private final boolean substitution;

	public BlockList(boolean all, boolean extension, boolean restriction, boolean substitution) {
		this.all = all;
		this.extension = extension;
		this.restriction = restriction;
		this.substitution = substitution;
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

	public boolean hasSubstitution() {
		return substitution;
	}
}
