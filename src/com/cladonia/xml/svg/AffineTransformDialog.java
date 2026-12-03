package com.cladonia.xml.svg;

import java.awt.Component;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.geom.AffineTransform;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Batik 1.20 no longer ships JAffineTransformChooser. This dialog collects
 * the same translate, scale, and rotate values and returns the transform.
 */
final class AffineTransformDialog {

	private AffineTransformDialog() {
	}

	static Dialog createDialog(Component parent, String title) {
		Frame frame = null;
		if (parent instanceof Frame) {
			frame = (Frame) parent;
		}
		return new Dialog(frame, title);
	}

	static final class Dialog extends JDialog {
		private final JTextField tx = new JTextField("0");
		private final JTextField ty = new JTextField("0");
		private final JTextField sx = new JTextField("1");
		private final JTextField sy = new JTextField("1");
		private final JTextField degrees = new JTextField("0");
		private AffineTransform result;

		Dialog(Frame owner, String title) {
			super(owner, title, true);
			JPanel fields = new JPanel(new GridLayout(5, 2, 4, 4));
			fields.add(new JLabel("Translate X"));
			fields.add(tx);
			fields.add(new JLabel("Translate Y"));
			fields.add(ty);
			fields.add(new JLabel("Scale X"));
			fields.add(sx);
			fields.add(new JLabel("Scale Y"));
			fields.add(sy);
			fields.add(new JLabel("Rotate degrees"));
			fields.add(degrees);
			JPanel buttons = new JPanel();
			JButton ok = new JButton("OK");
			JButton cancel = new JButton("Cancel");
			ok.addActionListener(event -> {
				result = readTransform();
				setVisible(false);
			});
			cancel.addActionListener(event -> {
				result = null;
				setVisible(false);
			});
			buttons.add(ok);
			buttons.add(cancel);
			getContentPane().add(fields, "Center");
			getContentPane().add(buttons, "South");
			pack();
			setLocationRelativeTo(owner);
		}

		AffineTransform showDialog() {
			result = null;
			setVisible(true);
			return result;
		}

		private AffineTransform readTransform() {
			AffineTransform transform = new AffineTransform();
			transform.translate(number(tx, 0), number(ty, 0));
			transform.scale(number(sx, 1), number(sy, 1));
			transform.rotate(Math.toRadians(number(degrees, 0)));
			return transform;
		}

		private static double number(JTextField field, double fallback) {
			try {
				return Double.parseDouble(field.getText().trim());
			} catch (NumberFormatException ignored) {
				return fallback;
			}
		}
	}
}
