package com.cladonia.schema.xsd;

import org.apache.xerces.xs.XSAttributeDeclaration;
import org.apache.xerces.xs.XSAttributeUse;
import org.apache.xerces.xs.XSConstants;

/**
 * An attribute declaration. A reference points at the global attribute.
 */
public class AttributeDecl extends Structure {
	public static final int USE_OPTIONAL = 0;
	public static final int USE_PROHIBITED = 1;
	public static final int USE_REQUIRED = 2;

	private final Schema schema;
	private final XSAttributeDeclaration declaration;
	private final XSAttributeUse use;
	private final boolean reference;
	private AttributeDecl target;

	public AttributeDecl(Schema schema, XSAttributeDeclaration declaration, XSAttributeUse use, boolean reference) {
		super(Structure.UNKNOWN);
		this.schema = schema;
		this.declaration = declaration;
		this.use = use;
		this.reference = reference;
	}

	public String getName() {
		return declaration.getName();
	}

	public String getId() {
		return null;
	}

	public Schema getSchema() {
		return schema;
	}

	public boolean isReference() {
		return reference;
	}

	public AttributeDecl getReference() {
		if (target == null && reference) {
			target = schema.globalAttribute(declaration);
		}
		return target;
	}

	public SimpleType getSimpleType() {
		AttributeDecl resolved = reference ? getReference() : this;
		if (resolved != null && resolved != this) {
			return resolved.getSimpleType();
		}
		if (declaration.getTypeDefinition() instanceof org.apache.xerces.xs.XSSimpleTypeDefinition) {
			return SimpleType.wrap(schema, (org.apache.xerces.xs.XSSimpleTypeDefinition) declaration.getTypeDefinition());
		}
		return null;
	}

	public Form getForm() {
		String namespace = declaration.getNamespace();
		if (namespace != null && namespace.length() > 0) {
			return Form.Qualified;
		}
		return Form.Unqualified;
	}

	public int getUse() {
		if (use == null) {
			return USE_OPTIONAL;
		}
		if (use.getRequired()) {
			return USE_REQUIRED;
		}
		return USE_OPTIONAL;
	}

	public boolean isDefault() {
		return constraint() == XSConstants.VC_DEFAULT;
	}

	public boolean isFixed() {
		return constraint() == XSConstants.VC_FIXED;
	}

	public String getDefaultValue() {
		return isDefault() ? constraintValue() : null;
	}

	public String getFixedValue() {
		return isFixed() ? constraintValue() : null;
	}

	private short constraint() {
		if (use != null && use.getConstraintType() != XSConstants.VC_NONE) {
			return use.getConstraintType();
		}
		return declaration.getConstraintType();
	}

	private String constraintValue() {
		if (use != null && use.getConstraintType() != XSConstants.VC_NONE) {
			return use.getConstraintValue();
		}
		return declaration.getConstraintValue();
	}
}
