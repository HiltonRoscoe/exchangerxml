package com.cladonia.schema.xsd;

import java.util.Enumeration;
import java.util.Vector;

import org.apache.xerces.xs.XSElementDeclaration;
import org.apache.xerces.xs.XSModelGroup;
import org.apache.xerces.xs.XSObjectList;
import org.apache.xerces.xs.XSParticle;
import org.apache.xerces.xs.XSTerm;
import org.apache.xerces.xs.XSWildcard;

/**
 * A sequence, choice, or all group. Named group references are already expanded.
 */
public class Group extends Particle {
	private final Schema schema;
	private final Order order;
	private final Vector children;

	public Group(Schema schema, XSParticle particle) {
		super(Structure.GROUP, occursMin(particle), occursMax(particle));
		this.schema = schema;
		XSTerm term = particle == null ? null : particle.getTerm();
		if (term instanceof XSModelGroup) {
			XSModelGroup group = (XSModelGroup) term;
			this.order = order(group.getCompositor());
			this.children = children(schema, group.getParticles());
		} else {
			this.order = Order.seq;
			this.children = new Vector();
			Structure child = child(schema, particle);
			if (child != null) {
				this.children.addElement(child);
			}
		}
	}

	public Order getOrder() {
		return order;
	}

	public String getName() {
		return null;
	}

	public String getId() {
		return null;
	}

	public Enumeration enumerate() {
		return children.elements();
	}

	public boolean hasReference() {
		return false;
	}

	public Group getReference() {
		return null;
	}

	public String getReferenceId() {
		return null;
	}

	static int occursMin(XSParticle particle) {
		if (particle == null) {
			return 1;
		}
		return particle.getMinOccurs();
	}

	static int occursMax(XSParticle particle) {
		if (particle == null) {
			return 1;
		}
		if (particle.getMaxOccursUnbounded()) {
			return -1;
		}
		return particle.getMaxOccurs();
	}

	private static Order order(short compositor) {
		if (compositor == XSModelGroup.COMPOSITOR_CHOICE) {
			return Order.choice;
		}
		if (compositor == XSModelGroup.COMPOSITOR_ALL) {
			return Order.all;
		}
		return Order.seq;
	}

	private static Vector children(Schema schema, XSObjectList particles) {
		Vector values = new Vector();
		if (particles == null) {
			return values;
		}
		for (int i = 0; i < particles.getLength(); i++) {
			Object item = particles.item(i);
			if (item instanceof XSParticle) {
				Structure child = child(schema, (XSParticle) item);
				if (child != null) {
					values.addElement(child);
				}
			}
		}
		return values;
	}

	static Structure child(Schema schema, XSParticle particle) {
		if (particle == null || particle.getTerm() == null) {
			return null;
		}
		XSTerm term = particle.getTerm();
		if (term instanceof XSElementDeclaration) {
			return schema.element((XSElementDeclaration) term, particle);
		}
		if (term instanceof XSModelGroup) {
			return new Group(schema, particle);
		}
		if (term instanceof XSWildcard) {
			return new Wildcard((XSWildcard) term, occursMin(particle), occursMax(particle), false);
		}
		return null;
	}
}
