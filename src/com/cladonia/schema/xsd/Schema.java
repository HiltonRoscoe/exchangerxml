package com.cladonia.schema.xsd;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import org.apache.xerces.impl.xs.SchemaGrammar;
import org.apache.xerces.xs.XSAttributeDeclaration;
import org.apache.xerces.xs.XSAttributeUse;
import org.apache.xerces.xs.XSConstants;
import org.apache.xerces.xs.XSElementDeclaration;
import org.apache.xerces.xs.XSNamedMap;
import org.apache.xerces.xs.XSObject;
import org.apache.xerces.xs.XSParticle;
import org.apache.xerces.xs.XSTypeDefinition;

/**
 * One schema document, including components that were included into it.
 * Imported namespaces are separate {@link Schema} objects.
 */
public class Schema {
	private static final String SCHEMA_NS = "http://www.w3.org/2001/XMLSchema";

	private final SchemaGrammar grammar;
	private final String location;
	private final Map<Object, Object> cache = new IdentityHashMap<Object, Object>();
	private final Map<String, Schema> byNamespace;
	private final List<Schema> imports = new ArrayList<Schema>();
	private Form elementForm = Form.Unqualified;
	private Form attributeForm = Form.Unqualified;
	private String id;
	private String version;
	private BlockList blockDefault;
	private FinalList finalDefault;

	public Schema(SchemaGrammar grammar, String location, Map<String, Schema> byNamespace) {
		this.grammar = grammar;
		this.location = location;
		this.byNamespace = byNamespace;
		String namespace = grammar.getTargetNamespace();
		byNamespace.put(namespace == null ? "" : namespace, this);
	}

	public void addImport(Schema schema) {
		if (schema != null && schema != this && !imports.contains(schema)) {
			imports.add(schema);
		}
	}

	public void setElementForm(Form form) {
		this.elementForm = form;
	}

	public void setAttributeForm(Form form) {
		this.attributeForm = form;
	}

	public void setId(String id) {
		this.id = id;
	}

	public void setVersion(String version) {
		this.version = version;
	}

	public void setBlockDefault(BlockList blockDefault) {
		this.blockDefault = blockDefault;
	}

	public void setFinalDefault(FinalList finalDefault) {
		this.finalDefault = finalDefault;
	}

	public String getTargetNamespace() {
		return grammar.getTargetNamespace();
	}

	public String getSchemaLocation() {
		return location;
	}

	public String getId() {
		return id;
	}

	public String getVersion() {
		return version;
	}

	public Form getElementFormDefault() {
		return elementForm;
	}

	public Form getAttributeFormDefault() {
		return attributeForm;
	}

	public BlockList getBlockDefault() {
		return blockDefault;
	}

	public FinalList getFinalDefault() {
		return finalDefault;
	}

	public Enumeration getIncludedSchemas() {
		return Collections.enumeration(Collections.emptyList());
	}

	public Enumeration getImportedSchema() {
		return Collections.enumeration(imports);
	}

	public Enumeration getGlobalElements() {
		return elements(grammar.getComponents(XSConstants.ELEMENT_DECLARATION)).elements();
	}

	public ElementDecl getElementDecl(String name) {
		XSElementDeclaration declaration = grammar.getElementDeclaration(name);
		if (declaration == null) {
			return null;
		}
		return globalElement(declaration);
	}

	public XMLType getType(String name) {
		XSTypeDefinition type = grammar.getTypeDefinition(name);
		if (type == null || SimpleType.isAnyType(type)) {
			return type == null ? null : new AnyType();
		}
		return type(type);
	}

	public Enumeration getComplexTypes() {
		Vector values = new Vector();
		XSNamedMap types = grammar.getComponents(XSConstants.TYPE_DEFINITION);
		for (int i = 0; i < types.getLength(); i++) {
			XSObject item = types.item(i);
			if (item instanceof XSTypeDefinition && ((XSTypeDefinition) item).getTypeCategory() == XSTypeDefinition.COMPLEX_TYPE
					&& !SimpleType.isAnyType((XSTypeDefinition) item)) {
				values.addElement(type((XSTypeDefinition) item));
			}
		}
		return values.elements();
	}

	public Enumeration getSimpleTypes() {
		Vector values = new Vector();
		XSNamedMap types = grammar.getComponents(XSConstants.TYPE_DEFINITION);
		for (int i = 0; i < types.getLength(); i++) {
			XSObject item = types.item(i);
			if (item instanceof XSTypeDefinition && ((XSTypeDefinition) item).getTypeCategory() == XSTypeDefinition.SIMPLE_TYPE) {
				values.addElement(type((XSTypeDefinition) item));
			}
		}
		return values.elements();
	}

	Object cached(Object key) {
		return cache.get(key);
	}

	void cache(Object key, Object value) {
		cache.put(key, value);
	}

	ElementDecl globalElement(XSElementDeclaration declaration) {
		Schema owner = owner(declaration.getNamespace());
		Object existing = owner.cache.get(declaration);
		if (existing instanceof ElementDecl) {
			return (ElementDecl) existing;
		}
		ElementDecl created = new ElementDecl(owner, declaration, 1, 1, false);
		owner.cache.put(declaration, created);
		return created;
	}

	ElementDecl element(XSElementDeclaration declaration, XSParticle particle) {
		boolean reference = declaration.getScope() == XSConstants.SCOPE_GLOBAL;
		if (!reference) {
			return new ElementDecl(this, declaration, Group.occursMin(particle), Group.occursMax(particle), false);
		}
		ElementDecl created = new ElementDecl(this, declaration, Group.occursMin(particle), Group.occursMax(particle), true);
		return created;
	}

	AttributeDecl globalAttribute(XSAttributeDeclaration declaration) {
		Schema owner = owner(declaration.getNamespace());
		Object existing = owner.cache.get(declaration);
		if (existing instanceof AttributeDecl) {
			return (AttributeDecl) existing;
		}
		AttributeDecl created = new AttributeDecl(owner, declaration, null, false);
		owner.cache.put(declaration, created);
		return created;
	}

	AttributeDecl attribute(XSAttributeUse use) {
		XSAttributeDeclaration declaration = use.getAttrDeclaration();
		boolean reference = declaration.getScope() == XSConstants.SCOPE_GLOBAL;
		return new AttributeDecl(this, declaration, use, reference);
	}

	XMLType type(XSTypeDefinition type) {
		if (type == null || SimpleType.isAnyType(type)) {
			return new AnyType();
		}
		Schema owner = owner(type.getNamespace());
		Object existing = owner.cache.get(type);
		if (existing instanceof XMLType) {
			return (XMLType) existing;
		}
		XMLType created;
		if (type.getTypeCategory() == XSTypeDefinition.COMPLEX_TYPE) {
			created = new ComplexType(owner, (org.apache.xerces.xs.XSComplexTypeDefinition) type);
		} else {
			created = SimpleType.wrap(owner, (org.apache.xerces.xs.XSSimpleTypeDefinition) type);
		}
		owner.cache.put(type, created);
		return created;
	}

	private Schema owner(String namespace) {
		Schema schema = byNamespace.get(namespace == null ? "" : namespace);
		return schema == null ? this : schema;
	}

	private Vector elements(XSNamedMap map) {
		Vector values = new Vector();
		for (int i = 0; i < map.getLength(); i++) {
			XSObject item = map.item(i);
			if (item instanceof XSElementDeclaration) {
				values.addElement(globalElement((XSElementDeclaration) item));
			}
		}
		return values;
	}

	static BlockList blockList(short bits) {
		return new BlockList(false,
				(bits & XSConstants.DERIVATION_EXTENSION) != 0,
				(bits & XSConstants.DERIVATION_RESTRICTION) != 0,
				(bits & XSConstants.DERIVATION_SUBSTITUTION) != 0);
	}

	static FinalList finalList(short bits) {
		return new FinalList(false,
				(bits & XSConstants.DERIVATION_EXTENSION) != 0,
				(bits & XSConstants.DERIVATION_RESTRICTION) != 0);
	}
}
