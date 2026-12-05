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

/**
 * Documents with more than 65536 nodes need more than one DTM identity
 * (DTMManager.IDENT_DTM_NODE_BITS = 16), the so called overflow addressing.
 */
public class LargeDocumentTest extends AbstractXPathTest {

    private static final int ELEMENTS = 70_000;

    private static Document largeDocument() throws Exception {
        final StringBuilder xml = new StringBuilder(ELEMENTS * 20);
        xml.append("<root>");
        for (int i = 0; i < ELEMENTS; i++) {
            xml.append("<e i='").append(i).append("'/>");
        }
        xml.append("<last>end</last></root>");
        return parse(xml.toString());
    }

    /** @throws Exception in case of problems */
    @Test
    public void countAcrossIdentities() throws Exception {
        final Document doc = largeDocument();
        assertEquals("70000", eval(doc, "count(//e)"));
        assertEquals("140001", eval(doc, "count(//@i) + count(//e) + count(//last)"));
        assertEquals("69999", eval(doc, "string(//e[last()]/@i)"));
        assertEquals("end", eval(doc, "string(/root/last)"));
        assertEquals("e", select(doc, "//e[@i = '65535']"));
        assertEquals("65536", eval(doc, "string(//e[65537]/@i)"));
    }

    /**
     * Context nodes behind the first 65536 nodes.
     *
     * @throws Exception in case of problems
     */
    @Test
    public void contextNodeInOverflowIdentity() throws Exception {
        final Document doc = largeDocument();
        final Node last = doc.getDocumentElement().getLastChild();
        final Node e = last.getPreviousSibling();
        assertEquals("69999", eval(e, "string(@i)"));
        assertEquals("69999", eval(e, "count(preceding-sibling::e)"));
        assertEquals("last", select(e, "following-sibling::*"));
        assertEquals("root", select(e, ".."));
        assertEquals("69998", eval(e, "string(preceding-sibling::e[1]/@i)"));
        assertEquals("0", eval(e, "string(preceding-sibling::e[last()]/@i)"));
        assertEquals("end", eval(last, "string(.)"));
        assertEquals("true", eval(last, "preceding::e[1] = preceding-sibling::e[1]"));
    }
}
