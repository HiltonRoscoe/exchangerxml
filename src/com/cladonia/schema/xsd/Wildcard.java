package com.cladonia.schema.xsd;

import java.util.Enumeration;
import java.util.Vector;

import org.apache.xerces.xs.StringList;
import org.apache.xerces.xs.XSWildcard;

/**
 * An element or attribute wildcard.
 */
public class Wildcard extends Particle {
	private final boolean attribute;
	private final String process;
	private final Vector namespaces;

	public Wildcard(XSWildcard wildcard, int minOccurs, int maxOccurs, boolean attribute) {
		super(Structure.WILDCARD, minOccurs, maxOccurs);
		this.attribute = attribute;
		this.process = process(wildcard);
		this.namespaces = namespaces(wildcard);
	}

	public Enumeration getNamespaces() {
		return namespaces.elements();
	}

	public String getProcessContent() {
		return process;
	}

	public boolean isAttributeWildcard() {
		return attribute;
	}

	private static String process(XSWildcard wildcard) {
		if (wildcard == null) {
			return "strict";
		}
		switch (wildcard.getProcessContents()) {
			case XSWildcard.PC_LAX:
				return "lax";
			case XSWildcard.PC_SKIP:
				return "skip";
			default:
				return "strict";
		}
	}

	private static Vector namespaces(XSWildcard wildcard) {
		Vector values = new Vector();
		if (wildcard == null) {
			return values;
		}
		short constraint = wildcard.getConstraintType();
		if (constraint == XSWildcard.NSCONSTRAINT_ANY) {
			values.addElement("##any");
			return values;
		}
		StringList list = wildcard.getNsConstraintList();
		if (list != null) {
			for (int i = 0; i < list.getLength(); i++) {
				values.addElement(list.item(i));
			}
		}
		if (constraint == XSWildcard.NSCONSTRAINT_NOT) {
			values.insertElementAt("##other", 0);
		}
		return values;
	}
}
