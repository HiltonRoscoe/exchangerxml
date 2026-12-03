package com.cladonia.schema.xsd;

import java.util.HashMap;
import java.util.Map;

/**
 * Type codes for the built-in simple types the instance generator switches on.
 * The numeric values only have to match these constants.
 */
public final class SimpleTypesFactory {
	public static final int INTEGER_TYPE = 1;
	public static final int LONG_TYPE = 2;
	public static final int NEGATIVE_INTEGER_TYPE = 3;
	public static final int NON_NEGATIVE_INTEGER_TYPE = 4;
	public static final int POSITIVE_INTEGER_TYPE = 5;
	public static final int NON_POSITIVE_INTEGER_TYPE = 6;
	public static final int INT_TYPE = 7;
	public static final int SHORT_TYPE = 8;
	public static final int BYTE_TYPE = 9;
	public static final int UNSIGNED_INT_TYPE = 10;
	public static final int UNSIGNED_LONG_TYPE = 11;
	public static final int UNSIGNED_SHORT_TYPE = 12;
	public static final int UNSIGNED_BYTE_TYPE = 13;
	public static final int STRING_TYPE = 14;
	public static final int DECIMAL_TYPE = 15;
	public static final int BOOLEAN_TYPE = 16;
	public static final int FLOAT_TYPE = 17;
	public static final int DOUBLE_TYPE = 18;
	public static final int DURATION_TYPE = 19;
	public static final int DATETIME_TYPE = 20;
	public static final int TIME_TYPE = 21;
	public static final int DATE_TYPE = 22;
	public static final int GYEARMONTH_TYPE = 23;
	public static final int GYEAR_TYPE = 24;
	public static final int GMONTH_TYPE = 25;
	public static final int GMONTHDAY_TYPE = 26;
	public static final int GDAY_TYPE = 27;
	public static final int HEXBINARY_TYPE = 28;
	public static final int BASE64BINARY_TYPE = 29;
	public static final int ANYURI_TYPE = 30;
	public static final int NMTOKEN_TYPE = 31;
	public static final int NMTOKENS_TYPE = 32;
	public static final int ENTITY_TYPE = 33;
	public static final int ENTITIES_TYPE = 34;
	public static final int ID_TYPE = 35;
	public static final int IDREF_TYPE = 36;
	public static final int IDREFS_TYPE = 37;

	private static final Map<String, Integer> CODES = new HashMap<String, Integer>();

	static {
		CODES.put("integer", INTEGER_TYPE);
		CODES.put("long", LONG_TYPE);
		CODES.put("negativeInteger", NEGATIVE_INTEGER_TYPE);
		CODES.put("nonNegativeInteger", NON_NEGATIVE_INTEGER_TYPE);
		CODES.put("positiveInteger", POSITIVE_INTEGER_TYPE);
		CODES.put("nonPositiveInteger", NON_POSITIVE_INTEGER_TYPE);
		CODES.put("int", INT_TYPE);
		CODES.put("short", SHORT_TYPE);
		CODES.put("byte", BYTE_TYPE);
		CODES.put("unsignedInt", UNSIGNED_INT_TYPE);
		CODES.put("unsignedLong", UNSIGNED_LONG_TYPE);
		CODES.put("unsignedShort", UNSIGNED_SHORT_TYPE);
		CODES.put("unsignedByte", UNSIGNED_BYTE_TYPE);
		CODES.put("string", STRING_TYPE);
		CODES.put("decimal", DECIMAL_TYPE);
		CODES.put("boolean", BOOLEAN_TYPE);
		CODES.put("float", FLOAT_TYPE);
		CODES.put("double", DOUBLE_TYPE);
		CODES.put("duration", DURATION_TYPE);
		CODES.put("dateTime", DATETIME_TYPE);
		CODES.put("time", TIME_TYPE);
		CODES.put("date", DATE_TYPE);
		CODES.put("gYearMonth", GYEARMONTH_TYPE);
		CODES.put("gYear", GYEAR_TYPE);
		CODES.put("gMonth", GMONTH_TYPE);
		CODES.put("gMonthDay", GMONTHDAY_TYPE);
		CODES.put("gDay", GDAY_TYPE);
		CODES.put("hexBinary", HEXBINARY_TYPE);
		CODES.put("base64Binary", BASE64BINARY_TYPE);
		CODES.put("anyURI", ANYURI_TYPE);
		CODES.put("NMTOKEN", NMTOKEN_TYPE);
		CODES.put("NMTOKENS", NMTOKENS_TYPE);
		CODES.put("ENTITY", ENTITY_TYPE);
		CODES.put("ENTITIES", ENTITIES_TYPE);
		CODES.put("ID", ID_TYPE);
		CODES.put("IDREF", IDREF_TYPE);
		CODES.put("IDREFS", IDREFS_TYPE);
	}

	private SimpleTypesFactory() {
	}

	public static int codeFor(String localName) {
		Integer code = CODES.get(localName);
		return code == null ? -1 : code.intValue();
	}
}
