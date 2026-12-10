package com.cladonia.schema.xsd;

import org.apache.xerces.xs.XSParticle;

/**
 * A named model group. Xerces expands group references, so the editor
 * walks {@link Group} particles and this type stays available for the
 * old reference branch.
 */
public class ModelGroup extends Group {
	public ModelGroup(Schema schema, XSParticle particle) {
		super(schema, particle);
	}

	@Override
	public ModelGroup getReference() {
		return null;
	}
}
