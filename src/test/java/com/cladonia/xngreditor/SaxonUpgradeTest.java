package com.cladonia.xngreditor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;
import java.io.StringWriter;

import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import net.sf.saxon.Version;
import net.sf.saxon.lib.FeatureKeys;

/**
 * Saxon-HE 13.1 replaces Saxon-HE 9.9 and the system-scope Saxon 6.5.4 jar.
 */
class SaxonUpgradeTest {

	@Test
	@DisplayName("the resolved processor is Saxon-HE 13.1")
	void loadsSaxon131() {
		assertEquals("13.1", Version.getProductVersion());
		String location = Version.class.getProtectionDomain().getCodeSource().getLocation().toString();
		assertTrue(location.contains("Saxon-HE-13.1"), location);
	}

	@Test
	@DisplayName("Saxon 6 is not on the classpath")
	void saxon6IsGone() {
		assertThrows(ClassNotFoundException.class, () -> Class.forName("com.icl.saxon.TransformerFactoryImpl"));
	}

	@Test
	@DisplayName("Saxon-HE 13 runs an XSLT 1.0 stylesheet")
	void runsXslt10() throws Exception {
		TransformerFactory factory = new net.sf.saxon.TransformerFactoryImpl();
		factory.setAttribute(FeatureKeys.LINE_NUMBERING, Boolean.TRUE);
		String xsl = "<?xml version=\"1.0\"?>"
				+ "<xsl:stylesheet version=\"1.0\" xmlns:xsl=\"http://www.w3.org/1999/XSL/Transform\">"
				+ "<xsl:template match=\"/\"><out><xsl:value-of select=\"doc/item\"/></out></xsl:template>"
				+ "</xsl:stylesheet>";
		Transformer transformer = factory.newTransformer(new StreamSource(new StringReader(xsl)));
		StringWriter result = new StringWriter();
		transformer.transform(new StreamSource(new StringReader("<doc><item>ok</item></doc>")), new StreamResult(result));
		assertTrue(result.toString().contains("<out>ok</out>"), result.toString());
	}
}
