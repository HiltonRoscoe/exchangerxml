package com.cladonia.xml.webservice.soap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * The SOAP client posts with the JDK HTTP client. These tests cover the
 * envelope, the SOAPAction header, attachments, and a SOAP fault body.
 */
class SOAPClientTest {

	private HttpServer server;

	@AfterEach
	void stopServer() {
		if (server != null) {
			server.stop(0);
		}
	}

	@Test
	@DisplayName("previews the envelope without a transport")
	void mimeMessageIsTheEnvelope() throws Exception {
		SOAPClient client = new SOAPClient(envelope("<ping/>"));
		String message = client.getMimeMessage();
		assertTrue(message.contains("<ping/>"));
		assertTrue(message.contains("Envelope"));
	}

	@Test
	@DisplayName("sends SOAPAction and returns the response envelope")
	void sendPostsSoapActionAndParsesEnvelope() throws Exception {
		String[] action = new String[1];
		String[] type = new String[1];
		String[] request = new String[1];
		server = server((exchange) -> {
			action[0] = exchange.getRequestHeaders().getFirst("SOAPAction");
			type[0] = exchange.getRequestHeaders().getFirst("Content-Type");
			request[0] = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
			byte[] response = responseEnvelope("<ok/>").getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().set("Content-Type", "text/xml; charset=utf-8");
			exchange.sendResponseHeaders(200, response.length);
			try (OutputStream out = exchange.getResponseBody()) {
				out.write(response);
			}
		});

		SOAPClient client = new SOAPClient(envelope("<ping/>"));
		client.setSOAPAction("");
		Document response = client.send(url());

		assertEquals("\"\"", action[0]);
		assertTrue(type[0].startsWith("text/xml"));
		assertTrue(request[0].contains("<ping/>"));
		assertEquals("ok", response.getElementsByTagName("ok").item(0).getLocalName());
		assertTrue(client.send2(url()).contains("<ok/>"));
	}

	@Test
	@DisplayName("posts attachments as multipart/related")
	void attachmentsUseMultipart() throws Exception {
		File attachment = File.createTempFile("soap-att", ".txt");
		attachment.deleteOnExit();
		Files.writeString(attachment.toPath(), "hello-attach");
		String[] type = new String[1];
		byte[][] request = new byte[1][];
		server = server((exchange) -> {
			type[0] = exchange.getRequestHeaders().getFirst("Content-Type");
			request[0] = exchange.getRequestBody().readAllBytes();
			byte[] response = responseEnvelope("<ok/>").getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().set("Content-Type", "text/xml; charset=utf-8");
			exchange.sendResponseHeaders(200, response.length);
			try (OutputStream out = exchange.getResponseBody()) {
				out.write(response);
			}
		});

		SOAPClient client = new SOAPClient(envelope("<ping/>"), new File[] { attachment });
		client.setSOAPAction("urn:ping");
		client.send(url());

		String body = new String(request[0], StandardCharsets.ISO_8859_1);
		assertTrue(type[0].startsWith("multipart/related"));
		assertTrue(body.contains("<ping/>"));
		assertTrue(body.contains("Content-ID: " + attachment.getName()));
		assertTrue(body.contains("hello-attach"));
		assertTrue(client.getMimeMessage().contains(attachment.getName()));
	}

	@Test
	@DisplayName("returns a SOAP fault document from HTTP 500")
	void soapFaultIsReturned() throws Exception {
		server = server((exchange) -> {
			byte[] response = responseEnvelope("<fault/>").getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().set("Content-Type", "text/xml; charset=utf-8");
			exchange.sendResponseHeaders(500, response.length);
			try (OutputStream out = exchange.getResponseBody()) {
				out.write(response);
			}
		});

		Document response = new SOAPClient(envelope("<ping/>")).send(url());
		assertEquals("fault", response.getElementsByTagName("fault").item(0).getLocalName());
	}

	@Test
	@DisplayName("rejects a non-XML error response")
	void nonXmlErrorThrows() throws Exception {
		server = server((exchange) -> {
			byte[] response = "nope".getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().set("Content-Type", "text/plain");
			exchange.sendResponseHeaders(404, response.length);
			try (OutputStream out = exchange.getResponseBody()) {
				out.write(response);
			}
		});

		SOAPException error = assertThrows(SOAPException.class,
				() -> new SOAPClient(envelope("<ping/>")).send(url()));
		assertTrue(error.getMessage().contains("404"));
	}

	private URL url() throws Exception {
		return new URL("http://127.0.0.1:" + server.getAddress().getPort() + "/soap");
	}

	private static HttpServer server(com.sun.net.httpserver.HttpHandler handler) throws Exception {
		HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0);
		server.createContext("/soap", handler);
		server.start();
		return server;
	}

	private static Document envelope(String body) throws Exception {
		String xml = "<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\">"
				+ "<soap:Body>" + body + "</soap:Body></soap:Envelope>";
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		factory.setNamespaceAware(true);
		return factory.newDocumentBuilder().parse(
				new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
	}

	private static String responseEnvelope(String body) {
		return "<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\">"
				+ "<soap:Body>" + body + "</soap:Body></soap:Envelope>";
	}
}
