package com.cladonia.schema.xsd.simpletypes;

import org.apache.xerces.xs.XSSimpleTypeDefinition;

import com.cladonia.schema.xsd.Schema;
import com.cladonia.schema.xsd.SimpleType;

/**
 * A list simple type.
 */
public class ListType extends SimpleType {
	public ListType(Schema schema, XSSimpleTypeDefinition definition) {
		super(schema, definition);
	}

	public SimpleType getItemType() {
		return wrap(schema, definition.getItemType());
	}
}
