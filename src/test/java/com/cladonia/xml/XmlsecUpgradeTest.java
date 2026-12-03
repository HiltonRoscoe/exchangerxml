package com.cladonia.xml;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.util.HashSet;
import java.util.Set;

import javax.xml.parsers.DocumentBuilderFactory;

import org.apache.xml.security.c14n.Canonicalizer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

/**
 * Santuario 4.0.4 writes canonical form to an OutputStream. These checks
 * cover the subtree and XPath node-set paths in XMLUtilities.
 */
class XmlsecUpgradeTest {

	private static final String INCLUSIVE =
			"http://www.w3.org/TR/2001/REC-xml-c14n-20010315";

	@Test
	@DisplayName("the resolved xmlsec jar is Santuario 4.0.4")
	void loadsXmlsec404() {
		String location = Canonicalizer.class.getProtectionDomain().getCodeSource().getLocation().toString();
		assertTrue(location.contains("xmlsec-4.0.4"), location);
	}

	@Test
	@DisplayName("subtree canonicalization sorts attributes and drops the declaration")
	void canonicalizesSubtree() throws Exception {
		ExchangerDocument document = new ExchangerDocument("<root><child b=\"2\" a=\"1\"/></root>");
		String canonical = XMLUtilities.canonicalize(document, INCLUSIVE, null, null);

		assertNotNull(canonical);
		assertFalse(canonical.startsWith("<?xml"), canonical);
		assertTrue(canonical.contains("<child a=\"1\" b=\"2\"></child>"), canonical);
		assertTrue(canonical.contains("<root>"), canonical);
	}

	@Test
	@DisplayName("an XPath node-set is canonicalized through Set<Node>")
	void canonicalizesXPathNodeSet() throws Exception {
		// XMLUtilities selects the node-set with Xalan, then hands Santuario a
		// Set. A null namespace context makes that XPath throw, which is the
		// same Xalan behavior as xmlsec 1.1, so this checks the Set overload
		// Santuario 4 requires.
		org.apache.xml.security.Init.init();
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		factory.setNamespaceAware(true);
		Document document = factory.newDocumentBuilder().parse(
				new java.io.ByteArrayInputStream("<root><child b=\"2\" a=\"1\"/></root>".getBytes("UTF-8")));
		Set<Node> nodes = new HashSet<Node>();
		Node child = document.getDocumentElement().getFirstChild();
		nodes.add(document);
		nodes.add(document.getDocumentElement());
		nodes.add(child);
		nodes.add(child.getAttributes().item(0));
		nodes.add(child.getAttributes().item(1));
		Canonicalizer canonicalizer = Canonicalizer.getInstance(INCLUSIVE);
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		canonicalizer.canonicalizeXPathNodeSet(nodes, output);
		String canonical = output.toString("UTF-8");

		assertTrue(canonical.contains("<child a=\"1\" b=\"2\"></child>"), canonical);
	}
}
