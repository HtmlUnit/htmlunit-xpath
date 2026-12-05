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

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

/** Tests for namespaces: namespace axis, prefixed name tests and the namespace functions. */
public class NamespaceTest extends AbstractXPathTest {

    private static final String XML =
            "<root xmlns='urn:default' xmlns:a='urn:a' xmlns:b='urn:b'>"
            + "<a:x a:att='1' att='2'><b:y/><z xmlns='' xmlns:a='urn:other'><a:w/></z></a:x></root>";

    private static Node root(final Document doc) {
        return doc.getDocumentElement();
    }

    /**
     * Every element has the in-scope namespaces as namespace nodes, including the implicit
     * xml namespace.
     *
     * @throws Exception in case of problems
     */
    @Test
    public void namespaceAxis() throws Exception {
        final Document doc = parse(XML);
        final Node root = root(doc);
        assertEquals("4", eval(root, "count(namespace::*)"));
        assertEquals("urn:a", eval(root, "string(namespace::a)"));
        assertEquals("urn:default", eval(root, "string(namespace::*[name() = ''])"));
        assertEquals("http://www.w3.org/XML/1998/namespace", eval(root, "string(namespace::xml)"));
        assertEquals("a", eval(root, "name(namespace::*[. = 'urn:a'])"));
        assertEquals("a", eval(root, "local-name(namespace::*[. = 'urn:a'])"));
        assertEquals("", eval(root, "namespace-uri(namespace::*[. = 'urn:a'])"));
        // the parent of a namespace node is its element
        assertEquals("1", eval(root, "count(namespace::*/..)"));
        assertEquals("true", eval(root, "namespace::a/.. = ."));
    }

    /** @throws Exception in case of problems */
    @Test
    public void prefixedNameTests() throws Exception {
        final Document doc = parse(XML);
        final Node root = root(doc);
        assertEquals("a:x", select(root, "a:x"));
        assertEquals("b:y", select(root, "//b:y"));
        // a:w is declared inside z, where the prefix 'a' is bound to 'urn:other'
        assertEquals("a:x b:y", select(root, "//a:* | //b:*"));
        assertEquals("@a:att", select(root, "//@a:*"));
        assertEquals("@att", select(root, "//a:x/@att"));
        // unprefixed names never match elements in a namespace (XPath 1.0)
        assertEquals("", select(root, "/root"));
        assertEquals("z", select(root, "//z"));
        // XPathAPI resolves prefixes against the context node: inside z, 'a' is 'urn:other'
        final Node z = doc.getElementsByTagName("z").item(0);
        assertEquals("a:w", select(z, "a:w"));
        assertEquals("urn:other", eval(z, "namespace-uri(a:w)"));
        assertEquals("", select(z, "*[namespace-uri() = 'urn:a']"));
    }

    /** @throws Exception in case of problems */
    @Test
    public void namespaceFunctions() throws Exception {
        final Document doc = parse(XML);
        final Node root = root(doc);
        assertEquals("urn:default", eval(root, "namespace-uri(/*)"));
        assertEquals("root", eval(root, "local-name(/*)"));
        assertEquals("root", eval(root, "name(/*)"));
        assertEquals("a:x", eval(root, "name(a:x)"));
        assertEquals("x", eval(root, "local-name(a:x)"));
        assertEquals("urn:a", eval(root, "namespace-uri(a:x)"));
        assertEquals("urn:a", eval(root, "namespace-uri(a:x/@a:att)"));
        assertEquals("", eval(root, "namespace-uri(a:x/@att)"));
        assertEquals("a:att", eval(root, "name(a:x/@a:att)"));
        assertEquals("", eval(root, "namespace-uri(//z)"));
        assertEquals("", eval(root, "name(//missing)"));
        assertEquals("", eval(root, "local-name(//missing)"));
        assertEquals("", eval(root, "namespace-uri(//missing)"));
        assertEquals("", eval(root, "namespace-uri(//text())"));
    }

    /**
     * Without namespace awareness the DOM has no local names; names still match as QNames.
     *
     * @throws Exception in case of problems
     */
    @Test
    public void nonNamespaceAwareDom() throws Exception {
        assertEquals(1, getByXpath("<root><a:x xmlns:a='urn:a'/><y/></root>", "//y").size());
        assertEquals("a:x", getByXpath("<root><a:x xmlns:a='urn:a'/></root>", "name(/root/*)").get(0));
    }

    /**
     * The implicit xml namespace node has no DOM counterpart; a synthetic attribute node is returned.
     *
     * @throws Exception in case of problems
     */
    @Test
    public void xmlNamespaceNodeAsDom() throws Exception {
        final Document doc = parse("<root xmlns:a='urn:a'><x/></root>");
        final Node ns = XPathAPI.selectSingleNode(doc, "/root/namespace::xml");
        assertEquals(Node.ATTRIBUTE_NODE, ns.getNodeType());
        assertEquals("xmlns:xml", ns.getNodeName());
        assertEquals("xml", ns.getLocalName());
        assertEquals("http://www.w3.org/2000/xmlns/", ns.getNamespaceURI());
        assertEquals("http://www.w3.org/XML/1998/namespace", ns.getNodeValue());
        assertEquals("http://www.w3.org/XML/1998/namespace", ns.getTextContent());
        assertEquals("root", ((org.w3c.dom.Attr) ns).getOwnerElement().getNodeName());
        assertEquals(null, ns.getParentNode());
        assertEquals(false, ns.hasChildNodes());
        assertEquals("urn:a", ns.lookupNamespaceURI("a"));
        assertEquals("a", ns.lookupPrefix("urn:a"));
        assertEquals(true, ns.isEqualNode(XPathAPI.selectSingleNode(doc, "/root/namespace::xml")));
        // every element has its own xml namespace node
        assertEquals("1", eval(doc, "count(//x/namespace::xml)"));
        assertEquals("urn:a", eval(doc, "string(//x/namespace::a)"));
    }
}
