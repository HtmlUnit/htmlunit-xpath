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
package org.htmlunit.xpath.xml.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.htmlunit.xpath.AbstractXPathTest;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/** Tests for {@link PrefixResolverDefault}. */
public class PrefixResolverDefaultTest {

    /** @throws Exception in case of problems */
    @Test
    public void resolveFromAncestors() throws Exception {
        final Document doc = AbstractXPathTest.parse(
                "<root xmlns='urn:d' xmlns:a='urn:a'><x xmlns:a='urn:a2' xmlns:b='urn:b'><b:y/></x></root>");
        final Element root = doc.getDocumentElement();
        final Node x = root.getFirstChild();
        final Node y = x.getFirstChild();

        final PrefixResolverDefault resolver = new PrefixResolverDefault(y);
        assertEquals("urn:a2", resolver.getNamespaceForPrefix("a"));
        assertEquals("urn:b", resolver.getNamespaceForPrefix("b"));
        assertEquals("urn:d", resolver.getNamespaceForPrefix(""));
        assertNull(resolver.getNamespaceForPrefix("c"));
        assertEquals("http://www.w3.org/XML/1998/namespace", resolver.getNamespaceForPrefix("xml"));

        assertEquals("urn:a", resolver.getNamespaceForPrefix("a", root));
        assertNull(resolver.getNamespaceForPrefix("b", root));
        assertNull(resolver.getNamespaceForPrefix("a", doc));
        assertFalse(resolver.handlesNullPrefixes());
    }
}
