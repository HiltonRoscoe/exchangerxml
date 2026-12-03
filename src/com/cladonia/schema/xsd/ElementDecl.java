package com.cladonia.schema.xsd;

import org.apache.xerces.xs.XSConstants;
import org.apache.xerces.xs.XSElementDeclaration;
import org.apache.xerces.xs.XSTypeDefinition;

/**
 * An element declaration. A reference points at the global element.
 */
public class ElementDecl extends Particle {
	private final Schema schema;
	private final XSElementDeclaration declaration;
	private final boolean reference;
	private ElementDecl target;

	public ElementDecl(Schema schema, XSElementDeclaration declaration, int minOccurs, int maxOccurs, boolean reference) {
		super(Structure.ELEMENT, minOccurs, maxOccurs);
		this.schema = schema;
		this.declaration = declaration;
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

	public ElementDecl getReference() {
		if (target == null && reference) {
			target = schema.globalElement(declaration);
		}
		return target;
	}

	public boolean isAbstract() {
		return declaration.getAbstract();
	}

	public boolean isNillable() {
		return declaration.getNillable();
	}

	public Form getForm() {
		String namespace = declaration.getNamespace();
		String targetNamespace = schema.getTargetNamespace();
		if (targetNamespace != null && targetNamespace.equals(namespace)) {
			return Form.Qualified;
		}
		if (namespace != null && namespace.length() > 0) {
			return Form.Qualified;
		}
		return Form.Unqualified;
	}

	public String getDefaultValue() {
		if (declaration.getConstraintType() == XSConstants.VC_DEFAULT) {
			return declaration.getConstraintValue();
		}
		return null;
	}

	public String getFixedValue() {
		if (declaration.getConstraintType() == XSConstants.VC_FIXED) {
			return declaration.getConstraintValue();
		}
		return null;
	}

	public String getSubstitutionGroup() {
		XSElementDeclaration head = declaration.getSubstitutionGroupAffiliation();
		if (head == null) {
			return null;
		}
		return head.getName();
	}

	public BlockList getBlock() {
		return Schema.blockList(declaration.getDisallowedSubstitutions());
	}

	public FinalList getFinal() {
		return Schema.finalList(declaration.getSubstitutionGroupExclusions());
	}

	public XMLType getType() {
		ElementDecl resolved = reference ? getReference() : this;
		if (resolved != null && resolved != this) {
			return resolved.getType();
		}
		XSTypeDefinition type = declaration.getTypeDefinition();
		if (type == null || SimpleType.isAnyType(type)) {
			return new AnyType();
		}
		return schema.type(type);
	}

	public String toString() {
		return getName();
	}
}
