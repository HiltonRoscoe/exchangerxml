/*
 * $Id: SOAPClient.java,v 1.3 2004/05/28 10:44:16 knesbitt Exp $
 *
 * Copyright (C) 2002-2003, Cladonia Ltd. All rights reserved.
 *
 * This software is the proprietary information of Cladonia Ltd.  
 * Use is subject to license terms.
 */
package com.cladonia.xml.webservice.soap;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;

/**
 * Sends a SOAP 1.1 envelope, with optional SwA attachments, over HTTP.
 *
 * The envelope is the DOM the editor already built. Transport is
 * {@link java.net.http.HttpClient}. Apache SOAP and SAAJ are not used.
 *
 * @version	$Revision: 1.3 $, $Date: 2004/05/28 10:44:16 $
 * @author Dogs bay
 */
public class SOAPClient {

	private static final Charset LATIN1 = StandardCharsets.ISO_8859_1;
	private static final Pattern CHARSET = Pattern.compile("(?i)charset\\s*=\\s*\"?([^\";\\s]+)");
	private static final Pattern BOUNDARY = Pattern.compile("(?i)boundary\\s*=\\s*\"?([^\";]+)\"?");
	private static final Pattern START = Pattern.compile("(?i)start\\s*=\\s*\"?<?([^\">;]+)>?\"?");
	private static final HttpClient HTTP = HttpClient.newBuilder()
			.followRedirects(HttpClient.Redirect.NORMAL)
			.build();

	private final Document envelope;
	private final List<File> attachments = new ArrayList<File>();
	private String soapAction;

	/**
	 * Constructs the SOAPClient with a dom that contains the SOAP Envelope
	 *
	 * @param doc the dom containing the SOAP Envelope
	 */
	public SOAPClient(Document doc) throws SOAPException
	{
		if (doc == null) {
			throw new SOAPException("The SOAP envelope is missing.");
		}
		envelope = doc;
	}

	/**
	 * Constructs the SOAPClient with a dom that contains the SOAP Envelope, and file array
	 * containing all the required attachments
	 *
	 * @param doc the dom containing the SOAP Envelope
	 * @param attachments The attachments
	 */
	public SOAPClient(Document doc, File[] attachments) throws SOAPException
	{
		this(doc);
		if (attachments != null) {
			addAttachments(attachments);
		}
	}

	/**
	 * adds the attachements to the SOAP message
	 *
	 * @param attachments The attachments
	 */
	public void addAttachments(File[] attachments)
	{
		for (int i = 0; i < attachments.length; i++) {
			this.attachments.add(attachments[i]);
		}
	}

	/**
	 * gets the full message i.e the SOAP Envelope and the attachments with their mime headers
	 *
	 * @return the full message (SOAP Envelope and attachments)
	 */
	public String getMimeMessage() throws SOAPException
	{
		try {
			Entity entity = buildEntity();
			if (attachments.isEmpty()) {
				return new String(entity.body, StandardCharsets.UTF_8);
			}
			StringBuilder preview = new StringBuilder();
			preview.append("Content-Type: ").append(entity.contentType).append("\r\n\r\n");
			preview.append(new String(entity.body, LATIN1));
			return preview.toString();
		}
		catch (SOAPException e) {
			throw e;
		}
		catch (Exception e) {
			throw new SOAPException("The following error occurred getting the mime message: " + e.getMessage(), e);
		}
	}

	/**
	 * sends the soap message to the web service
	 * @param endpoint The destination web service
	 * @return the response from the web service (SOAP Envelope and attachments)
	 */
	public String send2(URL endpoint) throws SOAPException
	{
		try {
			HttpResult result = post(endpoint);
			return new String(result.body, charset(result.contentType));
		}
		catch (SOAPException e) {
			throw e;
		}
		catch (Exception e) {
			throw new SOAPException("The following error occurred sending the SOAP message: " + e.getMessage(), e);
		}
	}

	/**
	 * sends the soap message to the web service
	 * @param endpoint The destination web service
	 * @return the SOAP envelope part of the web service response
	 */
	public Document send(URL endpoint) throws SOAPException
	{
		try {
			HttpResult result = post(endpoint);
			byte[] xml = soapPayload(result.body, result.contentType);
			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			factory.setNamespaceAware(true);
			return factory.newDocumentBuilder().parse(new java.io.ByteArrayInputStream(xml));
		}
		catch (SOAPException e) {
			throw e;
		}
		catch (Exception e) {
			throw new SOAPException("The following error occurred sending the SOAP message: " + e.getMessage(), e);
		}
	}

	/**
	 * sets the soap action header
	 * @param soapAction the SOAPAction header
	 */
	public void setSOAPAction(String soapAction)
	{
		if (soapAction.equals("")) {
			// if no soap action specified then put in "" for SOAPAction as Amazon soap
			// service can't handle the case when there is no value specified for
			// the SOAPAction
			soapAction = "\"\"";
		}
		this.soapAction = soapAction;
	}

	private HttpResult post(URL endpoint) throws Exception
	{
		Entity entity = buildEntity();
		HttpRequest.Builder request = HttpRequest.newBuilder(toUri(endpoint))
				.header("Content-Type", entity.contentType)
				.POST(HttpRequest.BodyPublishers.ofByteArray(entity.body));
		if (soapAction != null) {
			request.header("SOAPAction", soapAction);
		}

		HttpResponse<byte[]> response;
		try {
			response = HTTP.send(request.build(), HttpResponse.BodyHandlers.ofByteArray());
		}
		catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new SOAPException("The SOAP request was interrupted.", e);
		}

		byte[] body = response.body() == null ? new byte[0] : response.body();
		String contentType = response.headers().firstValue("Content-Type").orElse("");
		int status = response.statusCode();
		if (status == 200 || status == 202 || status == 500 || looksLikeXml(body, contentType)) {
			return new HttpResult(body, contentType);
		}
		String detail = new String(body, charset(contentType));
		throw new SOAPException("The web service returned HTTP " + status + ": " + detail);
	}

	private static URI toUri(URL endpoint) throws SOAPException
	{
		try {
			return endpoint.toURI();
		}
		catch (Exception e) {
			throw new SOAPException("Invalid target URL: " + endpoint, e);
		}
	}

	private Entity buildEntity() throws Exception
	{
		byte[] xml = serialize(envelope);
		if (attachments.isEmpty()) {
			return new Entity("text/xml; charset=utf-8", xml);
		}

		String boundary = "----=_Part_" + UUID.randomUUID().toString().replace("-", "");
		String contentType = "multipart/related; type=\"text/xml\"; boundary=\"" + boundary + "\"";
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		writePart(out, boundary, "text/xml; charset=utf-8", "soap-envelope", xml);
		for (int i = 0; i < attachments.size(); i++) {
			File file = attachments.get(i);
			String type = URLConnection.guessContentTypeFromName(file.getName());
			if (type == null) {
				type = "application/octet-stream";
			}
			writePart(out, boundary, type, file.getName(), Files.readAllBytes(file.toPath()));
		}
		out.write(("--" + boundary + "--\r\n").getBytes(LATIN1));
		return new Entity(contentType, out.toByteArray());
	}

	private static void writePart(ByteArrayOutputStream out, String boundary, String contentType,
			String contentId, byte[] body) throws java.io.IOException
	{
		out.write(("--" + boundary + "\r\n").getBytes(LATIN1));
		out.write(("Content-Type: " + contentType + "\r\n").getBytes(LATIN1));
		out.write(("Content-ID: " + contentId + "\r\n\r\n").getBytes(LATIN1));
		out.write(body);
		if (body.length == 0 || body[body.length - 1] != '\n') {
			out.write("\r\n".getBytes(LATIN1));
		}
	}

	private static byte[] serialize(Document doc) throws Exception
	{
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		javax.xml.transform.Transformer transformer = TransformerFactory.newInstance().newTransformer();
		transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
		transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
		transformer.transform(new DOMSource(doc), new StreamResult(out));
		return out.toByteArray();
	}

	static byte[] soapPayload(byte[] body, String contentType)
	{
		if (contentType == null || !contentType.toLowerCase(Locale.ROOT).contains("multipart/")) {
			return body;
		}
		Matcher boundaryMatch = BOUNDARY.matcher(contentType);
		if (!boundaryMatch.find()) {
			return body;
		}
		String startId = null;
		Matcher startMatch = START.matcher(contentType);
		if (startMatch.find()) {
			startId = stripId(startMatch.group(1));
		}

		String message = new String(body, LATIN1);
		String marker = "--" + boundaryMatch.group(1).trim();
		String[] chunks = message.split(Pattern.quote(marker));
		byte[] fallback = null;
		for (int i = 0; i < chunks.length; i++) {
			String chunk = chunks[i];
			if (chunk.isEmpty() || chunk.startsWith("--")) {
				continue;
			}
			int split = chunk.indexOf("\r\n\r\n");
			int sepLength = 4;
			if (split < 0) {
				split = chunk.indexOf("\n\n");
				sepLength = 2;
			}
			if (split < 0) {
				continue;
			}
			String headers = chunk.substring(0, split);
			String part = chunk.substring(split + sepLength);
			if (part.endsWith("\r\n")) {
				part = part.substring(0, part.length() - 2);
			} else if (part.endsWith("\n")) {
				part = part.substring(0, part.length() - 1);
			}
			byte[] bytes = part.getBytes(LATIN1);
			if (fallback == null) {
				fallback = bytes;
			}
			String type = header(headers, "Content-Type");
			String id = stripId(header(headers, "Content-ID"));
			boolean xml = type != null && (type.toLowerCase(Locale.ROOT).contains("xml")
					|| type.toLowerCase(Locale.ROOT).contains("text/xml"));
			if (startId != null && startId.equals(id)) {
				return bytes;
			}
			if (startId == null && xml) {
				return bytes;
			}
		}
		return fallback != null ? fallback : body;
	}

	private static String header(String headers, String name)
	{
		String[] lines = headers.split("\r\n|\n");
		for (int i = 0; i < lines.length; i++) {
			int colon = lines[i].indexOf(':');
			if (colon > 0 && lines[i].substring(0, colon).trim().equalsIgnoreCase(name)) {
				return lines[i].substring(colon + 1).trim();
			}
		}
		return null;
	}

	private static String stripId(String id)
	{
		if (id == null) {
			return null;
		}
		String value = id.trim();
		if (value.startsWith("<") && value.endsWith(">") && value.length() > 2) {
			value = value.substring(1, value.length() - 1);
		}
		if (value.startsWith("\"") && value.endsWith("\"") && value.length() > 1) {
			value = value.substring(1, value.length() - 1);
		}
		return value;
	}

	private static Charset charset(String contentType)
	{
		if (contentType != null) {
			Matcher matcher = CHARSET.matcher(contentType);
			if (matcher.find()) {
				try {
					return Charset.forName(matcher.group(1));
				}
				catch (Exception ignored) {
					// Fall through to UTF-8. SOAP 1.1 defaults to the Content-Type charset.
				}
			}
		}
		return StandardCharsets.UTF_8;
	}

	private static boolean looksLikeXml(byte[] body, String contentType)
	{
		if (contentType != null && contentType.toLowerCase(Locale.ROOT).contains("xml")) {
			return true;
		}
		int i = 0;
		if (body.length >= 3 && (body[0] & 0xFF) == 0xEF && (body[1] & 0xFF) == 0xBB && (body[2] & 0xFF) == 0xBF) {
			i = 3;
		}
		while (i < body.length && (body[i] == ' ' || body[i] == '\n' || body[i] == '\r' || body[i] == '\t')) {
			i++;
		}
		return i < body.length && body[i] == '<';
	}

	private static final class Entity {
		final String contentType;
		final byte[] body;

		Entity(String contentType, byte[] body) {
			this.contentType = contentType;
			this.body = body;
		}
	}

	private static final class HttpResult {
		final byte[] body;
		final String contentType;

		HttpResult(byte[] body, String contentType) {
			this.body = body;
			this.contentType = contentType;
		}
	}
}
