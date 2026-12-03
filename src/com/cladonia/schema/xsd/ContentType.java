package com.cladonia.schema.xsd;

/**
 * Complex-type content kind. Identity is compared with ==.
 */
public final class ContentType {
	public static final ContentType empty = new ContentType();
	public static final ContentType simple = new ContentType();
	public static final ContentType elemOnly = new ContentType();
	public static final ContentType mixed = new ContentType();

	private ContentType() {
	}
}
