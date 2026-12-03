package com.cladonia.xngreditor;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.collections4.ComparatorUtils;
import org.apache.commons.logging.LogFactory;
import org.apache.commons.net.ftp.FTPReply;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Commons bumps stay on the coordinates named for this slice.
 */
class CommonsBumpTest {

	@Test
	@DisplayName("CLI, Net, Logging, Codec, and Collections4 resolve at the bumped versions")
	void versions() throws Exception {
		assertTrue(location(org.apache.commons.cli.Options.class).contains("commons-cli-1.11.0"));
		assertTrue(location(org.apache.commons.net.ftp.FTPClient.class).contains("commons-net-3.13.0"));
		assertTrue(location(LogFactory.class).contains("commons-logging-1.4.0"));
		assertTrue(location(Base64.class).contains("commons-codec-1.23.0"));
		assertTrue(location(ComparatorUtils.class).contains("commons-collections4-4.6.0"));
		assertTrue(location(Test.class).contains("junit-jupiter-api-6.1.3"));
		assertTrue(FTPReply.isPositiveCompletion(200));
		try {
			Class.forName("org.apache.commons.collections.ComparatorUtils");
			fail("commons-collections 3.x is still on the classpath");
		} catch (ClassNotFoundException expected) {
			// 3.2.2 was the direct caller dependency. 20040616 is not a target.
		}
	}

	private static String location(Class<?> type) {
		return type.getProtectionDomain().getCodeSource().getLocation().toString();
	}
}
