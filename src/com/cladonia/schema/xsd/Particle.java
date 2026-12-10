package com.cladonia.schema.xsd;

/**
 * A schema particle with occurrence bounds. Unbounded max is -1.
 */
public class Particle extends Structure {
	private int minOccurs;
	private int maxOccurs;

	public Particle(int structureType, int minOccurs, int maxOccurs) {
		super(structureType);
		this.minOccurs = minOccurs;
		this.maxOccurs = maxOccurs;
	}

	public int getMinOccurs() {
		return minOccurs;
	}

	public int getMaxOccurs() {
		return maxOccurs;
	}

	public void setMinOccurs(int minOccurs) {
		this.minOccurs = minOccurs;
	}

	public void setMaxOccurs(int maxOccurs) {
		this.maxOccurs = maxOccurs;
	}
}
