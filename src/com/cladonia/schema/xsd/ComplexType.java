package com.cladonia.schema.xsd;

import java.util.Enumeration;
import java.util.Vector;

import org.apache.xerces.xs.XSAttributeUse;
import org.apache.xerces.xs.XSComplexTypeDefinition;
import org.apache.xerces.xs.XSConstants;
import org.apache.xerces.xs.XSObjectList;
import org.apache.xerces.xs.XSTypeDefinition;
import org.apache.xerces.xs.XSWildcard;

/**
 * A complex type backed by an Xerces complex-type definition.
 */
public class ComplexType extends XMLType {
	private final Schema schema;
	private final XSComplexTypeDefinition definition;
	private Vector attributes;
	private Vector content;

	public ComplexType(Schema schema, XSComplexTypeDefinition definition) {
		super(definition.getName());
		this.schema = schema;
		this.definition = definition;
	}

	@Override
	public boolean isComplexType() {
		return true;
	}

	@Override
	public XMLType getBaseType() {
		XSTypeDefinition base = definition.getBaseType();
		if (base == null || base == definition || SimpleType.isAnyType(base)) {
			return null;
		}
		return schema.type(base);
	}

	public boolean isRestricted() {
		return definition.getDerivationMethod() == XSConstants.DERIVATION_RESTRICTION;
	}

	public boolean isAbstract() {
		return definition.getAbstract();
	}

	public boolean isSimpleContent() {
		return definition.getContentType() == XSComplexTypeDefinition.CONTENTTYPE_SIMPLE;
	}

	public boolean isTopLevel() {
		return getName() != null;
	}

	public SimpleType getSimpleType() {
		if (!isSimpleContent() || definition.getSimpleType() == null) {
			return null;
		}
		return SimpleType.wrap(schema, definition.getSimpleType());
	}

	public ContentType getContentType() {
		switch (definition.getContentType()) {
			case XSComplexTypeDefinition.CONTENTTYPE_MIXED:
				return ContentType.mixed;
			case XSComplexTypeDefinition.CONTENTTYPE_SIMPLE:
				return ContentType.simple;
			case XSComplexTypeDefinition.CONTENTTYPE_EMPTY:
				return ContentType.empty;
			default:
				return ContentType.elemOnly;
		}
	}

	public BlockList getBlock() {
		return Schema.blockList(definition.getProhibitedSubstitutions());
	}

	public FinalList getFinal() {
		return new FinalList(false, false, false);
	}

	public Wildcard getAnyAttribute() {
		XSWildcard wildcard = definition.getAttributeWildcard();
		if (wildcard == null) {
			return null;
		}
		return new Wildcard(wildcard, 1, 1, true);
	}

	public Enumeration getAttributeDecls() {
		if (attributes == null) {
			attributes = new Vector();
			XSObjectList uses = definition.getAttributeUses();
			if (uses != null) {
				for (int i = 0; i < uses.getLength(); i++) {
					Object item = uses.item(i);
					if (item instanceof XSAttributeUse) {
						attributes.addElement(schema.attribute((XSAttributeUse) item));
					}
				}
			}
		}
		return attributes.elements();
	}

	public Enumeration enumerate() {
		if (content == null) {
			content = new Vector();
			if (definition.getParticle() != null) {
				content.addElement(new Group(schema, definition.getParticle()));
			}
		}
		return content.elements();
	}
}
