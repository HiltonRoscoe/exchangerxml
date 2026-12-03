package com.cladonia.schema.xsd;

/**
 * One simple-type facet. Enumeration and pattern are the facets the editor reads.
 */
public final class Facet {
	public static final String ENUMERATION = "enumeration";
	public static final String PATTERN = "pattern";

	private final String name;
	private final String value;

	public Facet(String name, String value) {
		this.name = name;
		this.value = value == null ? "" : value;
	}

	public String getName() {
		return name;
	}

	public String getValue() {
		return value;
	}
}
