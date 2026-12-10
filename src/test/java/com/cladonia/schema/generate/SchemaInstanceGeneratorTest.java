package com.cladonia.schema.generate;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Schema instance generation compiles the XSD with XMLBeans at runtime.
 * This covers the 5.4.1 compileXsd and Factory.parse entry points.
 */
class SchemaInstanceGeneratorTest {

	@Test
	@DisplayName("compiles an XSD and fills simple content from the builtin type")
	void compilesSchemaAndFillsSimpleContent() throws Exception {
		String schema = ""
				+ "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
				+ "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">"
				+ "  <xs:element name=\"note\">"
				+ "    <xs:complexType>"
				+ "      <xs:simpleContent>"
				+ "        <xs:extension base=\"xs:string\"/>"
				+ "      </xs:simpleContent>"
				+ "    </xs:complexType>"
				+ "  </xs:element>"
				+ "</xs:schema>";
		Path file = Files.createTempFile("note", ".xsd");
		Files.writeString(file, schema, StandardCharsets.UTF_8);
		try {
			String xml = new SchemaInstanceGenerator().processXSD(
					file.toUri().toURL(), "note", false, false, true);
			assertTrue(xml.contains("<note>HelloWorld</note>"), xml);
		} finally {
			Files.deleteIfExists(file);
		}
	}
}
