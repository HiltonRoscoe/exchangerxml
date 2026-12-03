package com.cladonia.xml;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.dom4j.Document;
import org.dom4j.DocumentFactory;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * dom4j 2.2.0 still builds XElement trees, answers XPath, and formats
 * a document. SAXReader.createDefault() is the 2.x reader that leaves
 * external entities off.
 */
class Dom4jUpgradeTest {

	@Test
	@DisplayName("the resolved dom4j jar is 2.2.0")
	void loadsDom4j220() {
		String location = Document.class.getProtectionDomain().getCodeSource().getLocation().toString();
		assertTrue(location.contains("dom4j-2.2.0"), location);
		assertInstanceOf(DocumentFactory.class, XDocumentFactory.getInstance());
	}

	@Test
	@DisplayName("XPath and the formatter use the XElement factory")
	void xpathAndFormatter() throws Exception {
		SAXReader reader = new SAXReader();
		reader.setDocumentFactory(XDocumentFactory.getInstance());
		Document document = reader.read(new StringReader(
				"<root><item id=\"1\">text</item></root>"));

		assertInstanceOf(XElement.class, document.getRootElement());
		List<?> matches = document.selectNodes("/root/item");
		assertEquals(1, matches.size());
		Element item = (Element) matches.get(0);
		assertEquals("1", item.attributeValue("id"));
		assertEquals("text", item.getText());

		ExchangerOutputFormat format = new ExchangerOutputFormat("  ", true, "UTF-8");
		format.setSuppressDeclaration(true);
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		new XMLFormatter(out, format).write(document);
		String xml = out.toString(StandardCharsets.UTF_8);
		assertTrue(xml.contains("<item"), xml);
		assertTrue(xml.contains("text"), xml);
	}

	@Test
	@DisplayName("a general external entity is not expanded")
	void externalEntityIsNotExpanded() throws Exception {
		Path secret = Files.createTempFile("dom4j-entity", ".txt");
		Files.writeString(secret, "SENTINEL-VALUE", StandardCharsets.UTF_8);
		String xml = "<!DOCTYPE root [<!ENTITY xxe SYSTEM \"" + secret.toUri() + "\">]>"
				+ "<root>&xxe;</root>";
		SAXReader reader = SAXReader.createDefault();
		reader.setDocumentFactory(XDocumentFactory.getInstance());
		try {
			Document document = reader.read(new StringReader(xml));
			assertFalse(document.getRootElement().getText().contains("SENTINEL-VALUE"));
		} catch (Exception blocked) {
			assertFalse(blocked.toString().contains("SENTINEL-VALUE"));
		} finally {
			Files.deleteIfExists(secret);
		}
	}
}
