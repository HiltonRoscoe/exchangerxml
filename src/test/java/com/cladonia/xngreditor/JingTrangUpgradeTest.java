package com.cladonia.xngreditor;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.xml.sax.InputSource;

import com.cladonia.schema.converter.input.XmlInputFormat;
import com.thaiopensource.relaxng.edit.SchemaCollection;
import com.thaiopensource.relaxng.input.parse.sax.SAXParseInputFormat;
import com.thaiopensource.resolver.BasicResolver;
import com.thaiopensource.validate.ValidationDriver;

import net.sf.saxon.Version;

/**
 * Jing and Trang 20241231 replace the unpublished jars. Saxon stays at 13.1.
 */
class JingTrangUpgradeTest {

	private static final String RNG = "<?xml version=\"1.0\"?>"
			+ "<grammar xmlns=\"http://relaxng.org/ns/structure/1.0\">"
			+ "<start><element name=\"doc\"><text/></element></start>"
			+ "</grammar>";

	@Test
	@DisplayName("Jing 20241231 validates an instance")
	void jingValidates() throws Exception {
		String location = ValidationDriver.class.getProtectionDomain().getCodeSource().getLocation().toString();
		assertTrue(location.contains("jing-20241231"), location);
		ValidationDriver driver = new ValidationDriver();
		assertTrue(driver.loadSchema(new InputSource(new StringReader(RNG))));
		assertTrue(driver.validate(new InputSource(new StringReader("<doc>ok</doc>"))));
	}

	@Test
	@DisplayName("Trang 20241231 reads a schema and infers one")
	void trangReadsAndInfers() throws Exception {
		String location = SAXParseInputFormat.class.getProtectionDomain().getCodeSource().getLocation().toString();
		assertTrue(location.contains("trang-20241231"), location);
		Path dir = Files.createTempDirectory("jing-trang");
		Path schema = dir.resolve("doc.rng");
		Path instance = dir.resolve("doc.xml");
		Files.writeString(schema, RNG, StandardCharsets.UTF_8);
		Files.writeString(instance, "<doc>ok</doc>", StandardCharsets.UTF_8);
		SchemaCollection loaded = new SAXParseInputFormat().load(
				schema.toUri().toString(), new String[0], "xsd", null, BasicResolver.getInstance());
		assertNotNull(loaded.getMainUri());
		SchemaCollection inferred = new XmlInputFormat().load(
				new String[] { instance.toUri().toString() }, new String[0], "xsd", null, BasicResolver.getInstance());
		assertNotNull(inferred.getMainUri());
	}

	@Test
	@DisplayName("Jing does not pull Saxon 9 back onto the classpath")
	void saxonStaysAt131() {
		assertTrue(Version.getProductVersion().startsWith("13.1"), Version.getProductVersion());
	}
}
