package com.cladonia.schema.xsd;

/**
 * Model-group compositor. Replaces the Castor order flag.
 */
public final class Order {
	public static final Order seq = new Order();
	public static final Order choice = new Order();
	public static final Order all = new Order();

	private Order() {
	}
}
