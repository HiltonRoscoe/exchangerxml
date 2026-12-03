package com.cladonia.schema.xsd;

/**
 * A node in the schema component tree the editor walks.
 */
public class Structure {
	public static final int UNKNOWN = 0;
	public static final int ELEMENT = 1;
	public static final int GROUP = 2;
	public static final int MODELGROUP = 3;
	public static final int WILDCARD = 4;

	private final int structureType;

	public Structure(int structureType) {
		this.structureType = structureType;
	}

	public int getStructureType() {
		return structureType;
	}
}
