package com.cladonia.schema.xsd;

import java.util.Enumeration;
import java.util.Vector;

import org.apache.xerces.xs.XSObjectList;
import org.apache.xerces.xs.XSSimpleTypeDefinition;

/**
 * A union simple type.
 */
public class Union extends SimpleType {
	public Union(Schema schema, XSSimpleTypeDefinition definition) {
		super(schema, definition);
	}

	public Enumeration getMemberTypes() {
		Vector members = new Vector();
		XSObjectList list = definition.getMemberTypes();
		if (list != null) {
			for (int i = 0; i < list.getLength(); i++) {
				Object item = list.item(i);
				if (item instanceof XSSimpleTypeDefinition) {
					SimpleType type = wrap(schema, (XSSimpleTypeDefinition) item);
					if (type != null) {
						members.addElement(type);
					}
				}
			}
		}
		return members.elements();
	}
}
