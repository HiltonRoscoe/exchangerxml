package com.cladonia.schema.xsd.reader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Enumeration;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.cladonia.schema.xsd.ElementDecl;
import com.cladonia.schema.xsd.Schema;
import com.cladonia.schema.xsd.SchemaException;
import com.sun.net.httpserver.HttpServer;

/**
 * Schema loading rejects DTD entities and still follows schema includes.
 */
class SchemaReaderEntityTest {

	@Test
	@DisplayName("an external DTD entity does not read a local file")
	void externalDtdEntityDoesNotReadLocalFile() throws Exception {
		Path dir = Files.createTempDirectory("schema-dtd");
		Path secret = dir.resolve("secret.txt");
		assertEquals(0, new ProcessBuilder("mkfifo", secret.toString()).start().waitFor());
		Path schema = dir.resolve("evil.xsd");
		String document = ""
				+ "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
				+ "<!DOCTYPE xs:schema [\n"
				+ "  <!ENTITY % remote SYSTEM \"" + secret.toUri() + "\">\n"
				+ "  %remote;\n"
				+ "  <!ENTITY secret SYSTEM \"" + secret.toUri() + "\">\n"
				+ "]>\n"
				+ "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">\n"
				+ "  <xs:element name=\"note\" type=\"xs:string\" default=\"&secret;\"/>\n"
				+ "</xs:schema>\n";
		Files.writeString(schema, document, StandardCharsets.UTF_8);
		try {
			Throwable thrown = assertTimeoutPreemptively(Duration.ofSeconds(3), () -> {
				try {
					new SchemaReader(schema.toUri().toString()).read();
					return null;
				} catch (Throwable failure) {
					return failure;
				}
			});
			SchemaException exception = assertInstanceOf(SchemaException.class, thrown);
			assertTrue(exception.getMessage() != null && exception.getMessage().contains("DOCTYPE is disallowed"),
					exception.getMessage());
		} finally {
			Files.deleteIfExists(schema);
			Files.deleteIfExists(secret);
			Files.deleteIfExists(dir);
		}
	}

	@Test
	@DisplayName("a local schema include still loads")
	void localIncludeStillLoads() throws Exception {
		Path dir = Files.createTempDirectory("schema-include");
		Path included = dir.resolve("included.xsd");
		Path main = dir.resolve("main.xsd");
		Files.writeString(included, ""
				+ "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
				+ "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">"
				+ "  <xs:element name=\"note\" type=\"xs:string\"/>"
				+ "</xs:schema>", StandardCharsets.UTF_8);
		Files.writeString(main, ""
				+ "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
				+ "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">"
				+ "  <xs:include schemaLocation=\"included.xsd\"/>"
				+ "</xs:schema>", StandardCharsets.UTF_8);
		try {
			assertNotNull(element(new SchemaReader(main.toUri().toString()).read(), "note"));
		} finally {
			Files.deleteIfExists(main);
			Files.deleteIfExists(included);
			Files.deleteIfExists(dir);
		}
	}

	@Test
	@DisplayName("an http schema import still loads")
	void httpImportStillLoads() throws Exception {
		AtomicInteger hits = new AtomicInteger();
		HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/imported.xsd", exchange -> {
			hits.incrementAndGet();
			byte[] body = schemaWithNote().getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/xml");
			exchange.sendResponseHeaders(200, body.length);
			try (OutputStream out = exchange.getResponseBody()) {
				out.write(body);
			}
		});
		server.start();
		Path dir = Files.createTempDirectory("schema-import");
		Path main = dir.resolve("main.xsd");
		int port = server.getAddress().getPort();
		Files.writeString(main, ""
				+ "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
				+ "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\""
				+ " targetNamespace=\"urn:main\" xmlns:imp=\"urn:imported\">"
				+ "  <xs:import namespace=\"urn:imported\""
				+ " schemaLocation=\"http://127.0.0.1:" + port + "/imported.xsd\"/>"
				+ "</xs:schema>", StandardCharsets.UTF_8);
		try {
			Schema loaded = new SchemaReader(main.toUri().toString()).read();
			boolean found = false;
			Enumeration imported = loaded.getImportedSchema();
			while (imported.hasMoreElements()) {
				Schema schema = (Schema) imported.nextElement();
				if (element(schema, "note") != null) {
					found = true;
				}
			}
			assertTrue(found);
			assertTrue(hits.get() > 0);
		} finally {
			server.stop(0);
			Files.deleteIfExists(main);
			Files.deleteIfExists(dir);
		}
	}

	private static String schemaWithNote() {
		return ""
				+ "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
				+ "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\""
				+ " targetNamespace=\"urn:imported\" elementFormDefault=\"qualified\">"
				+ "  <xs:element name=\"note\" type=\"xs:string\"/>"
				+ "</xs:schema>";
	}

	private static ElementDecl element(Schema schema, String name) {
		Enumeration elements = schema.getGlobalElements();
		while (elements.hasMoreElements()) {
			ElementDecl element = (ElementDecl) elements.nextElement();
			if (name.equals(element.getName())) {
				return element;
			}
		}
		return null;
	}
}
