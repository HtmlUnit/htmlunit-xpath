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

/** Tests for the node type tests node(), text(), comment() and processing-instruction(). */
public class NodeTypeTest extends AbstractXPathTest {

    private static final String XML =
            "<?pi-top data?><root><a>t1<!--c1--><?pi1 d1?>t2<![CDATA[cd]]></a>"
            + "<b><?pi2 d2?><?pi1 d3?></b><!--c2--></root><!--c3-->";

    /**
     * processing-instruction('name') used to fail with a ClassCastException (5.6.0 - 5.9.0).
     *
     * @throws Exception in case of problems
     */
    @Test
    public void processingInstructionWithLiteral() throws Exception {
        final Document doc = parse(XML);
        assertEquals("pi(pi1) pi(pi1)", select(doc, "//processing-instruction('pi1')"));
        assertEquals("pi(pi2)", select(doc, "//processing-instruction(\"pi2\")"));
        assertEquals("", select(doc, "//processing-instruction('unknown')"));
        assertEquals("pi(pi-top)", select(doc, "/processing-instruction('pi-top')"));
        assertEquals("b", select(doc, "//*[processing-instruction('pi2')]"));
        assertEquals("2", eval(doc, "count(//b/processing-instruction('pi1') | //a/processing-instruction())"));
        assertEquals("d3", eval(doc, "string(//b/processing-instruction('pi1'))"));
    }

    /** @throws Exception in case of problems */
    @Test
    public void processingInstruction() throws Exception {
        final Document doc = parse(XML);
        assertEquals("pi(pi-top) pi(pi1) pi(pi2) pi(pi1)", select(doc, "//processing-instruction()"));
        assertEquals("pi1", eval(doc, "name(//a/processing-instruction())"));
        assertEquals("pi1", eval(doc, "local-name(//a/processing-instruction())"));
        assertEquals("", eval(doc, "namespace-uri(//a/processing-instruction())"));
        assertEquals("d1", eval(doc, "string(//a/processing-instruction())"));
    }

    /**
     * A processing instruction directly after an element named 'xml' used to be dropped.
     *
     * @throws Exception in case of problems
     */
    @Test
    public void processingInstructionAfterXmlElement() throws Exception {
        final Document doc = parse("<r><xml/><?pi d?><x><?pi2 d?></x><XML>t</XML><?pi3 d?></r>");
        assertEquals("pi(pi) pi(pi2) pi(pi3)", select(doc, "//processing-instruction()"));
        assertEquals("xml x XML", select(doc, "/r/*"));
        assertEquals("pi(pi)", select(doc, "//xml/following-sibling::node()[1]"));
    }

    /** @throws Exception in case of problems */
    @Test
    public void comment() throws Exception {
        final Document doc = parse(XML);
        assertEquals("comment(c1) comment(c2) comment(c3)", select(doc, "//comment()"));
        assertEquals("comment(c3)", select(doc, "/comment()"));
        assertEquals("c2", eval(doc, "string(/root/comment())"));
        assertEquals("", eval(doc, "name(//comment())"));
    }

    /** @throws Exception in case of problems */
    @Test
    public void text() throws Exception {
        final Document doc = parse(XML);
        assertEquals("text(t1) text(t2)", select(doc, "//a/text()"));
        assertEquals("t1t2cd", eval(doc, "string(//a)"));
        // t2 and the following CDATA section form one text node
        assertEquals("2", eval(doc, "count(//text())"));
        assertEquals("t2cd", eval(doc, "string((//a/text())[2])"));
    }

    /**
     * Adjacent text and CDATA nodes are one text node in the XPath data model.
     *
     * @throws Exception in case of problems
     */
    @Test
    public void textAndCdataAreMerged() throws Exception {
        final Document doc = parse("<r>a<![CDATA[b]]>c</r>");
        assertEquals("1", eval(doc, "count(/r/text())"));
        assertEquals("abc", eval(doc, "string(/r/text())"));
    }

    /** @throws Exception in case of problems */
    @Test
    public void node() throws Exception {
        final Document doc = parse(XML);
        assertEquals("text(t1) comment(c1) pi(pi1) text(t2)", select(doc, "//a/node()"));
        assertEquals("pi(pi-top) root comment(c3)", select(doc, "/node()"));
        assertEquals("/", select(doc, "/self::node()"));
        assertEquals("", select(doc, "/self::*"));
        assertEquals("root", select(doc, "/*"));
    }
}
