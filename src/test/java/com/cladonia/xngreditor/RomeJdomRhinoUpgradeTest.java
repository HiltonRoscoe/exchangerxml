package com.cladonia.xngreditor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;

import org.jdom2.Document;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.Scriptable;
import org.xml.sax.InputSource;

import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;

/**
 * Rome 2.1.0 replaces the fetcher that pulled Commons HttpClient 3 back in.
 * JDOM 2 and Rhino 1.9.2 land in the same change.
 */
class RomeJdomRhinoUpgradeTest {

	@Test
	@DisplayName("Rome 2 reads a feed and refuses doctypes")
	void parsesRss() throws Exception {
		String rss = "<?xml version=\"1.0\"?>"
				+ "<rss version=\"2.0\"><channel><title>Tips</title>"
				+ "<item><title>One</title><description>Body</description></item>"
				+ "</channel></rss>";
		SyndFeedInput parser = new SyndFeedInput();
		assertFalse(parser.isAllowDoctypes());
		parser.setAllowDoctypes(false);
		SyndFeed feed = parser.build(new InputSource(new StringReader(rss)));
		assertEquals("Tips", feed.getTitle());
		assertEquals("One", feed.getEntries().get(0).getTitle());
		String location = SyndFeed.class.getProtectionDomain().getCodeSource().getLocation().toString();
		assertTrue(location.contains("rome-2.1.0"), location);
	}

	@Test
	@DisplayName("JDOM 1 is gone and JDOM 2 is 2.0.6.1")
	void jdom2ReplacesJdom1() {
		assertThrows(ClassNotFoundException.class, () -> Class.forName("org.jdom.Document"));
		String location = Document.class.getProtectionDomain().getCodeSource().getLocation().toString();
		assertTrue(location.contains("jdom2-2.0.6.1"), location);
	}

	@Test
	@DisplayName("Rhino 1.9.2 evaluates a script")
	void rhinoEvaluates() {
		Context context = Context.enter();
		try {
			Scriptable scope = context.initStandardObjects();
			Object result = context.evaluateString(scope, "1 + 1", "upgrade", 1, null);
			assertEquals(2.0, Context.toNumber(result));
		} finally {
			Context.exit();
		}
		String location = Context.class.getProtectionDomain().getCodeSource().getLocation().toString();
		assertTrue(location.contains("rhino-1.9.2"), location);
	}
}
