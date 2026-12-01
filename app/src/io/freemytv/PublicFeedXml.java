package io.freemytv;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import javax.xml.parsers.*;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

/** Bounded public Atom XML; works with Android's DOM parser without optional Xerces flags. */
final class PublicFeedXml {
    private static final Pattern DECLARATIONS=Pattern.compile("<!\\s*(?:DOCTYPE|ENTITY)\\b",Pattern.CASE_INSENSITIVE);
    static Document parse(String body)throws Exception{
        if(body==null||body.length()>1500000)throw new IOException("Feed size limit");
        if(DECLARATIONS.matcher(body).find())throw new SAXException("DTD and entity declarations are not allowed");
        DocumentBuilderFactory factory=DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);factory.setValidating(false);factory.setExpandEntityReferences(false);
        DocumentBuilder builder=factory.newDocumentBuilder();
        builder.setEntityResolver((publicId,systemId)->{throw new SAXException("External entity resolution is disabled");});
        return builder.parse(new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8)));
    }
    static long publishedAt(String value){
        // Android 11's ISO_INSTANT parser rejects offsets such as +00:00; Atom permits them.
        return java.time.OffsetDateTime.parse(value.trim()).toInstant().toEpochMilli();
    }
    private PublicFeedXml(){}
}
