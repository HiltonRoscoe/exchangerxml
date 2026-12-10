package com.cladonia.schema.xsd.reader;

import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.xerces.impl.xs.SchemaGrammar;
import org.apache.xerces.impl.xs.XMLSchemaLoader;
import org.apache.xerces.impl.xs.XSDDescription;
import org.apache.xerces.xni.XMLResourceIdentifier;
import org.apache.xerces.xni.parser.XMLEntityResolver;
import org.apache.xerces.xni.parser.XMLErrorHandler;
import org.apache.xerces.xni.parser.XMLInputSource;
import org.apache.xerces.xni.parser.XMLParseException;
import org.apache.xerces.xni.XNIException;
import org.xml.sax.InputSource;

import com.cladonia.schema.xsd.BlockList;
import com.cladonia.schema.xsd.FinalList;
import com.cladonia.schema.xsd.Form;
import com.cladonia.schema.xsd.Schema;
import com.cladonia.schema.xsd.SchemaException;

/**
 * Loads a schema with Xerces. Validation failures are reported as
 * {@link SchemaException}; {@link #setValidation(boolean)} false still parses
 * the components.
 */
public class SchemaReader {
	private static final Pattern ROOT = Pattern.compile("<[^!?]?[^>]*schema\\b[^>]*>", Pattern.DOTALL);
	private static final String DISALLOW_DOCTYPE_DECL =
			"http://apache.org/xml/features/disallow-doctype-decl";

	private final XMLInputSource source;
	private boolean validation = true;

	public SchemaReader(String systemId) {
		this.source = new XMLInputSource(null, systemId, null);
	}

	public SchemaReader(InputSource input) {
		this.source = new XMLInputSource(input.getPublicId(), input.getSystemId(), null, input.getCharacterStream() != null
				? input.getCharacterStream() : null, input.getEncoding());
		if (input.getCharacterStream() == null && input.getByteStream() != null) {
			source.setByteStream(input.getByteStream());
		}
	}

	public SchemaReader(Reader reader) {
		this(reader, null);
	}

	public SchemaReader(Reader reader, String systemId) {
		this.source = new XMLInputSource(null, systemId, null, reader, null);
	}

	public void setValidation(boolean validation) {
		this.validation = validation;
	}

	public Schema read() throws SchemaException {
		try {
			XMLSchemaLoader loader = new XMLSchemaLoader();
			// This Xerces build does not honor ACCESS_EXTERNAL_DTD on
			// XMLSchemaLoader. Reject the DOCTYPE, and refuse every external
			// resource that is not an xs:include, xs:import, or xs:redefine.
			loader.setFeature(DISALLOW_DOCTYPE_DECL, true);
			loader.setEntityResolver(SCHEMA_RESOLVER);
			loader.setErrorHandler(new XMLErrorHandler() {
				public void warning(String domain, String key, XMLParseException exception) {
				}

				public void error(String domain, String key, XMLParseException exception) throws XNIException {
					if (validation) {
						throw new XNIException(exception);
					}
				}

				public void fatalError(String domain, String key, XMLParseException exception) throws XNIException {
					throw new XNIException(exception);
				}
			});
			SchemaGrammar grammar = (SchemaGrammar) loader.loadGrammar(source);
			if (grammar == null) {
				throw new SchemaException("Could not read schema " + source.getSystemId());
			}
			Map<String, Schema> byNamespace = new HashMap<String, Schema>();
			Schema schema = build(grammar, source.getSystemId(), byNamespace, new HashSet<SchemaGrammar>());
			return schema;
		} catch (SchemaException exception) {
			throw exception;
		} catch (IOException exception) {
			throw new SchemaException(exception.getMessage(), exception);
		} catch (XNIException exception) {
			throw new SchemaException(exception.getMessage(), exception);
		}
	}

	private static Schema build(SchemaGrammar grammar, String location, Map<String, Schema> byNamespace, Set<SchemaGrammar> seen) {
		if (grammar == null || !seen.add(grammar)) {
			String namespace = grammar == null ? "" : grammar.getTargetNamespace();
			return byNamespace.get(namespace == null ? "" : namespace);
		}
		String resolvedLocation = location;
		if ((resolvedLocation == null || resolvedLocation.length() == 0) && grammar.getDocumentLocations() != null
				&& grammar.getDocumentLocations().getLength() > 0) {
			resolvedLocation = grammar.getDocumentLocations().item(0);
		}
		Schema schema = new Schema(grammar, resolvedLocation, byNamespace);
		applyRootAttributes(schema, resolvedLocation);
		Vector imported = grammar.getImportedGrammars();
		if (imported != null) {
			for (int i = 0; i < imported.size(); i++) {
				Object item = imported.elementAt(i);
				if (item instanceof SchemaGrammar) {
					SchemaGrammar child = (SchemaGrammar) item;
					String namespace = child.getTargetNamespace();
					if ("http://www.w3.org/2001/XMLSchema".equals(namespace)
							|| "http://www.w3.org/2001/XMLSchema-instance".equals(namespace)) {
						continue;
					}
					Schema importedSchema = build(child, null, byNamespace, seen);
					schema.addImport(importedSchema);
				}
			}
		}
		return schema;
	}

	private static void applyRootAttributes(Schema schema, String location) {
		if (location == null || location.length() == 0) {
			return;
		}
		try {
			java.io.InputStream stream = new java.net.URL(location).openStream();
			try {
				byte[] buffer = new byte[4096];
				int read = stream.read(buffer);
				if (read <= 0) {
					return;
				}
				String head = new String(buffer, 0, read, "UTF-8");
				Matcher matcher = ROOT.matcher(head);
				if (!matcher.find()) {
					return;
				}
				String tag = matcher.group();
				schema.setElementForm(form(tag, "elementFormDefault"));
				schema.setAttributeForm(form(tag, "attributeFormDefault"));
				schema.setId(attribute(tag, "id"));
				schema.setVersion(attribute(tag, "version"));
				schema.setBlockDefault(block(attribute(tag, "blockDefault")));
				schema.setFinalDefault(fin(attribute(tag, "finalDefault")));
			} finally {
				stream.close();
			}
		} catch (IOException ignored) {
			// The component model is already loaded. Form defaults stay unqualified.
		}
	}

	private static final XMLEntityResolver SCHEMA_RESOLVER = new XMLEntityResolver() {
		public XMLInputSource resolveEntity(XMLResourceIdentifier identifier) throws XNIException, IOException {
			if (identifier instanceof XSDDescription) {
				return null;
			}
			throw new IOException("External DTD and parameter entities are not resolved");
		}
	};

	private static Form form(String tag, String name) {
		return "qualified".equals(attribute(tag, name)) ? Form.Qualified : Form.Unqualified;
	}

	private static String attribute(String tag, String name) {
		Matcher matcher = Pattern.compile(name + "\\s*=\\s*['\"]([^'\"]*)['\"]").matcher(tag);
		if (matcher.find()) {
			return matcher.group(1);
		}
		return null;
	}

	private static BlockList block(String value) {
		if (value == null || value.length() == 0) {
			return null;
		}
		return new BlockList(value.indexOf("#all") >= 0,
				value.indexOf("extension") >= 0,
				value.indexOf("restriction") >= 0,
				value.indexOf("substitution") >= 0);
	}

	private static FinalList fin(String value) {
		if (value == null || value.length() == 0) {
			return null;
		}
		return new FinalList(value.indexOf("#all") >= 0,
				value.indexOf("extension") >= 0,
				value.indexOf("restriction") >= 0);
	}
}
