/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements. See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership. The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the  "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.htmlunit.xpath;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import javax.xml.transform.TransformerException;

import org.htmlunit.xpath.objects.XBoolean;
import org.htmlunit.xpath.objects.XNodeSet;
import org.htmlunit.xpath.objects.XNumber;
import org.htmlunit.xpath.objects.XObject;
import org.htmlunit.xpath.objects.XString;
import org.htmlunit.xpath.xml.utils.PrefixResolverDefault;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.traversal.NodeIterator;

/** Tests for {@link XPathAPI}. */
public class XPathAPITest extends AbstractXPathTest {

    private static final String XML =
            "<root xmlns:n='urn:n'><p id='1'>one</p><p id='2'>two</p><n:q>three</n:q></root>";

    /** @throws Exception in case of problems */
    @Test
    public void selectSingleNode() throws Exception {
        final Document doc = parse(XML);
        final Element root = doc.getDocumentElement();
        assertSame(root.getFirstChild(), XPathAPI.selectSingleNode(doc, "//p"));
        assertSame(root.getFirstChild().getNextSibling(), XPathAPI.selectSingleNode(root, "p[2]"));
        assertNull(XPathAPI.selectSingleNode(doc, "//missing"));
        assertSame(root.getLastChild(), XPathAPI.selectSingleNode(doc, "//n:q", root));
    }

    /** @throws Exception in case of problems */
    @Test
    public void selectNodeList() throws Exception {
        final Document doc = parse(XML);
        final NodeList list = XPathAPI.selectNodeList(doc, "//p");
        assertEquals(2, list.getLength());
        assertEquals("one", list.item(0).getTextContent());
        assertEquals("two", list.item(1).getTextContent());
        assertNull(list.item(2));
        assertEquals(0, XPathAPI.selectNodeList(doc, "//missing").getLength());
        assertEquals(1, XPathAPI.selectNodeList(doc, "//n:q", doc.getDocumentElement()).getLength());
    }

    /** @throws Exception in case of problems */
    @Test
    public void selectNodeIterator() throws Exception {
        final Document doc = parse(XML);
        final NodeIterator iter = XPathAPI.selectNodeIterator(doc, "/root/*");
        final StringBuilder names = new StringBuilder();
        for (Node n = iter.nextNode(); n != null; n = iter.nextNode()) {
            names.append(n.getNodeName()).append(' ');
        }
        assertEquals("p p n:q ", names.toString());
        iter.detach();

        final NodeIterator ns = XPathAPI.selectNodeIterator(doc, "//n:q", doc.getDocumentElement());
        assertEquals("three", ns.nextNode().getTextContent());
        assertNull(ns.nextNode());
    }

    /**
     * The document node as namespace node: prefixes are resolved from the document element.
     *
     * @throws Exception in case of problems
     */
    @Test
    public void namespaceNodeIsDocument() throws Exception {
        final Document doc = parse(XML);
        assertEquals("three", XPathAPI.eval(doc, "string(//n:q)", doc).str());
        assertThrows(TransformerException.class, () -> XPathAPI.eval(doc, "//m:q", doc));
    }

    /** @throws Exception in case of problems */
    @Test
    public void evalResultTypes() throws Exception {
        final Document doc = parse(XML);
        final XObject nodes = XPathAPI.eval(doc, "//p");
        assertEquals(XNodeSet.class, nodes.getClass());
        assertEquals("one", nodes.str());
        assertEquals(true, nodes.bool());

        final XObject number = XPathAPI.eval(doc, "count(//p) div 4");
        assertEquals(XNumber.class, number.getClass());
        assertEquals(0.5, number.num());

        final XObject bool = XPathAPI.eval(doc, "//p = 'two'");
        assertEquals(XBoolean.class, bool.getClass());
        assertEquals(true, bool.bool());

        final XObject string = XPathAPI.eval(doc, "concat(//p[1], '-', //n:q)", doc.getDocumentElement());
        assertEquals(XString.class, string.getClass());
        assertEquals("one-three", string.str());
    }

    /** @throws Exception in case of problems */
    @Test
    public void evalWithPrefixResolver() throws Exception {
        final Document doc = parse(XML);
        final PrefixResolverDefault resolver = new PrefixResolverDefault(doc.getDocumentElement());
        assertEquals("three", XPathAPI.eval(doc, "string(//n:q)", resolver).str());
        assertEquals("urn:n", XPathAPI.eval(doc, "namespace-uri(//n:q)", resolver).str());
    }

    /** @throws Exception in case of problems */
    @Test
    public void errors() throws Exception {
        final Document doc = parse(XML);
        assertThrows(TransformerException.class, () -> XPathAPI.eval(doc, "//p["));
        assertThrows(TransformerException.class, () -> XPathAPI.selectNodeList(doc, "1 + 1"));
        assertThrows(TransformerException.class, () -> XPathAPI.selectSingleNode(doc, "'text'"));
    }
}
