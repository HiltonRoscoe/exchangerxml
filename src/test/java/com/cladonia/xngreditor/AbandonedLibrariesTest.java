package com.cladonia.xngreditor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Enumeration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.cladonia.schema.xsd.ElementDecl;
import com.cladonia.schema.xsd.Schema;
import com.cladonia.schema.xsd.reader.SchemaReader;
import com.cladonia.xml.HTMLUtilities;

/**
 * JDIC, BSF, Slide, NekoHTML 1.9, Castor, and MM.MySQL are off the classpath.
 * HTML cleanup uses CyberNeko, and schema reading uses Xerces.
 */
class AbandonedLibrariesTest {

	@Test
	@DisplayName("abandoned library classes are not on the classpath")
	void abandonedClassesAreGone() {
		assertThrows(ClassNotFoundException.class, () -> Class.forName("org.exolab.castor.xml.schema.Schema"));
		assertThrows(ClassNotFoundException.class, () -> Class.forName("org.apache.bsf.BSFManager"));
		assertThrows(ClassNotFoundException.class, () -> Class.forName("org.jdesktop.jdic.browser.WebBrowser"));
		assertThrows(ClassNotFoundException.class, () -> Class.forName("org.cyberneko.html.parsers.SAXParser"));
		assertThrows(ClassNotFoundException.class, () -> Class.forName("org.gjt.mm.mysql.Driver"));
		assertThrows(ClassNotFoundException.class, () -> Class.forName("org.apache.webdav.lib.WebdavResource"));
	}

	@Test
	@DisplayName("Xerces schema reader exposes a global element")
	void readsGlobalElement() throws Exception {
		String schema = ""
				+ "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
				+ "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\" elementFormDefault=\"qualified\">"
				+ "  <xs:element name=\"note\" type=\"xs:string\"/>"
				+ "</xs:schema>";
		Path file = Files.createTempFile("note", ".xsd");
		Files.writeString(file, schema, StandardCharsets.UTF_8);
		try {
			Schema loaded = new SchemaReader(file.toUri().toString()).read();
			ElementDecl note = null;
			Enumeration elements = loaded.getGlobalElements();
			while (elements.hasMoreElements()) {
				ElementDecl element = (ElementDecl) elements.nextElement();
				if ("note".equals(element.getName())) {
					note = element;
				}
			}
			assertTrue(note != null, "note element");
			assertEquals("qualified", loaded.getElementFormDefault().isQualified() ? "qualified" : "unqualified");
		} finally {
			Files.deleteIfExists(file);
		}
	}

	@Test
	@DisplayName("HTML cleanup well-forms a fragment with CyberNeko")
	void cleansHtml() throws Exception {
		String xml = HTMLUtilities.cleanUpHTML("<p>Hello<br>World");
		assertTrue(xml.contains("<p"), xml);
		assertTrue(xml.contains("</p>"), xml);
		assertTrue(xml.contains("Hello"), xml);
		assertTrue(xml.contains("<br"), xml);
	}
}
