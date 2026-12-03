package com.cladonia.schema.xsd;

/**
 * An element or attribute type.
 */
public class XMLType {
	private final String name;

	public XMLType(String name) {
		this.name = name;
	}

	public String getName() {
		return name;
	}

	public String getId() {
		return null;
	}

	public boolean isComplexType() {
		return false;
	}

	public boolean isSimpleType() {
		return false;
	}

	public XMLType getBaseType() {
		return null;
	}
}
