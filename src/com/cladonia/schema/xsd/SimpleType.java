package com.cladonia.schema.xsd;

import java.util.Enumeration;
import java.util.Vector;

import org.apache.xerces.xs.StringList;
import org.apache.xerces.xs.XSSimpleTypeDefinition;
import org.apache.xerces.xs.XSTypeDefinition;

/**
 * A simple type backed by an Xerces simple-type definition.
 */
public class SimpleType extends XMLType {
	public static final String FINAL_RESTRICTION = "restriction";
	public static final String FINAL_LIST = "list";
	public static final String FINAL_UNION = "union";

	private static final String SCHEMA_NS = "http://www.w3.org/2001/XMLSchema";

	protected final Schema schema;
	protected final XSSimpleTypeDefinition definition;

	public SimpleType(Schema schema, XSSimpleTypeDefinition definition) {
		super(definition.getName());
		this.schema = schema;
		this.definition = definition;
	}

	public static SimpleType wrap(Schema schema, XSSimpleTypeDefinition definition) {
		if (definition == null || schema == null) {
			return null;
		}
		Object existing = schema.cached(definition);
		if (existing instanceof SimpleType) {
			return (SimpleType) existing;
		}
		SimpleType created;
		short variety = definition.getVariety();
		if (variety == XSSimpleTypeDefinition.VARIETY_LIST) {
			created = new com.cladonia.schema.xsd.simpletypes.ListType(schema, definition);
		} else if (variety == XSSimpleTypeDefinition.VARIETY_UNION) {
			created = new Union(schema, definition);
		} else {
			created = new SimpleType(schema, definition);
		}
		schema.cache(definition, created);
		return created;
	}

	@Override
	public boolean isSimpleType() {
		return true;
	}

	@Override
	public XMLType getBaseType() {
		XSTypeDefinition base = definition.getBaseType();
		if (!(base instanceof XSSimpleTypeDefinition) || base == definition) {
			return null;
		}
		if (base.getName() != null && "anySimpleType".equals(base.getName()) && SCHEMA_NS.equals(base.getNamespace())) {
			return null;
		}
		return wrap(schema, (XSSimpleTypeDefinition) base);
	}

	public String getDerivationMethod() {
		short variety = definition.getVariety();
		if (variety == XSSimpleTypeDefinition.VARIETY_LIST) {
			return "list";
		}
		if (variety == XSSimpleTypeDefinition.VARIETY_UNION) {
			return "union";
		}
		return "restriction";
	}

	public String getFinal() {
		return "";
	}

	public SimpleType getBuiltInBaseType() {
		XSSimpleTypeDefinition type = definition;
		SimpleType nearest = null;
		while (type != null) {
			if (SCHEMA_NS.equals(type.getNamespace()) && SimpleTypesFactory.codeFor(type.getName()) >= 0) {
				nearest = wrap(schema, type);
				break;
			}
			XSTypeDefinition base = type.getBaseType();
			if (!(base instanceof XSSimpleTypeDefinition) || base == type) {
				break;
			}
			type = (XSSimpleTypeDefinition) base;
		}
		return nearest;
	}

	public int getTypeCode() {
		SimpleType builtin = getBuiltInBaseType();
		if (builtin == null || builtin.definition.getName() == null) {
			return -1;
		}
		return SimpleTypesFactory.codeFor(builtin.definition.getName());
	}

	public Enumeration getFacets() {
		return facets(null);
	}

	public Enumeration getFacets(String name) {
		return facets(name);
	}

	public Facet getFacet(String name) {
		Enumeration enumeration = facets(name);
		if (enumeration.hasMoreElements()) {
			return (Facet) enumeration.nextElement();
		}
		return null;
	}

	public Enumeration getLocalFacets() {
		return getFacets();
	}

	private Enumeration facets(String name) {
		Vector result = new Vector();
		if (name == null || Facet.ENUMERATION.equals(name)) {
			StringList values = definition.getLexicalEnumeration();
			if (values != null) {
				for (int i = 0; i < values.getLength(); i++) {
					result.addElement(new Facet(Facet.ENUMERATION, values.item(i)));
				}
			}
		}
		if (name == null || Facet.PATTERN.equals(name)) {
			StringList patterns = definition.getLexicalPattern();
			if (patterns != null) {
				for (int i = 0; i < patterns.getLength(); i++) {
					result.addElement(new Facet(Facet.PATTERN, patterns.item(i)));
				}
			}
		}
		return result.elements();
	}

	static boolean isAnyType(XSTypeDefinition type) {
		return type != null && "anyType".equals(type.getName())
				&& SCHEMA_NS.equals(type.getNamespace());
	}
}
