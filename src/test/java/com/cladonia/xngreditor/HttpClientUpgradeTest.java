package com.cladonia.xngreditor;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpServer;

/**
 * HttpClient 5.6.5 replaces Commons HttpClient 3. The 3.x jar was the
 * dependency that put JUnit 3.8.1 on the compile classpath.
 */
class HttpClientUpgradeTest {

	@Test
	@DisplayName("the resolved client is httpclient5 5.6.5")
	void loadsHttpClient565() {
		String location = CloseableHttpClient.class.getProtectionDomain().getCodeSource().getLocation().toString();
		assertTrue(location.contains("httpclient5-5.6.5"), location);
	}

	@Test
	@DisplayName("junit 3.8.1 is not on the classpath")
	void junit381IsGone() throws Exception {
		try {
			Class<?> testCase = Class.forName("junit.framework.TestCase");
			String location = testCase.getProtectionDomain().getCodeSource().getLocation().toString();
			assertFalse(location.contains("3.8.1"), location);
			assertFalse(location.contains("commons-httpclient"), location);
		} catch (ClassNotFoundException gone) {
			// Commons CLI 1.11 no longer pulls commons-lang 1.0, so JUnit 3.7 left with 3.8.1.
		}
	}

	@Test
	@DisplayName("save and the HTTP fallback transfer the document")
	void saveAndRead() throws Exception {
		AtomicReference<byte[]> stored = new AtomicReference<>();
		HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/doc.xml", exchange -> {
			try {
				String authorization = exchange.getRequestHeaders().getFirst("Authorization");
				if (authorization == null) {
					exchange.sendResponseHeaders(401, -1);
					return;
				}
				if ("PUT".equals(exchange.getRequestMethod())) {
					stored.set(exchange.getRequestBody().readAllBytes());
					exchange.sendResponseHeaders(204, -1);
				} else {
					byte[] body = stored.get();
					exchange.sendResponseHeaders(200, body.length);
					exchange.getResponseBody().write(body);
				}
			} finally {
				exchange.close();
			}
		});
		server.start();
		try {
			int port = server.getAddress().getPort();
			String uri = "http://127.0.0.1:" + port + "/doc.xml";
			byte[] document = "<root/>".getBytes(StandardCharsets.UTF_8);
			URLUtilities.save(URI.create("http://user:secret@127.0.0.1:" + port + "/doc.xml").toURL(),
					new ByteArrayInputStream(document), "UTF-8");
			assertArrayEquals(document, stored.get());
			assertArrayEquals(document, URLUtilities.readHttp(uri, "user", "secret"));
		} finally {
			server.stop(0);
		}
	}
}
