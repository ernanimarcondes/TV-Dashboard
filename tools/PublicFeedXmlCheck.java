package io.freemytv;
import org.w3c.dom.*;
public final class PublicFeedXmlCheck {
    static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    static void rejected(String value)throws Exception{try{PublicFeedXml.parse(value);throw new AssertionError("Unsafe XML accepted");}catch(org.xml.sax.SAXException|java.io.IOException expected){}}
    public static void main(String[] args)throws Exception{
        Document d=PublicFeedXml.parse("<feed xmlns='http://www.w3.org/2005/Atom' xmlns:yt='http://www.youtube.com/xml/schemas/2015'><entry><yt:videoId>abcdefghijk</yt:videoId><title>Corrida &amp; classificaÃ§Ã£o</title><published>2026-11-30T19:30:09Z</published></entry></feed>");
        check(d.getElementsByTagNameNS("http://www.w3.org/2005/Atom","entry").getLength()==1,"Atom namespace");
        check(d.getElementsByTagNameNS("http://www.youtube.com/xml/schemas/2015","videoId").item(0).getTextContent().equals("abcdefghijk"),"YouTube namespace");
        check(d.getElementsByTagNameNS("http://www.w3.org/2005/Atom","title").item(0).getTextContent().equals("Corrida & classificaÃ§Ã£o"),"UTF-8 and standard escapes");
        check(PublicFeedXml.publishedAt("2026-11-30T19:30:09+00:00")==PublicFeedXml.publishedAt("2026-11-30T19:30:09Z"),"Atom UTC offset compatible with Android 11");
        check(PublicFeedXml.publishedAt(" 2026-11-30T16:30:09-03:00 ")==PublicFeedXml.publishedAt("2026-11-30T19:30:09Z"),"offset and whitespace normalization");
        rejected("<!DOCTYPE feed SYSTEM 'https://example.invalid/feed.dtd'><feed/>");
        rejected("<!DOCTYPE feed [<!ENTITY x SYSTEM 'file:///unavailable'>]><feed>&x;</feed>");
        rejected("<!ENTITY x 'expanded'><feed/>");
        rejected(new String(new char[1500001]));
        System.out.println("PASS: Android-compatible Atom DOM, UTF-8, namespaces, bounded input and rejected DTD/external entities.");
    }
}
