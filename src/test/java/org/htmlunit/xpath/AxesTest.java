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
 * Tests for all XPath axes, location paths and unions. The expected values were cross-checked
 * with the XPath engine of the JDK.
 */
public class AxesTest extends AbstractXPathTest {

    private static final String XML =
            "<root id=\"r\">"
            + "<a id=\"a1\"><b id=\"b1\"><c id=\"c1\"/><c id=\"c2\"/></b><b id=\"b2\"><c id=\"c3\"/></b></a>"
            + "<a id=\"a2\" x=\"1\"><b id=\"b3\"><c id=\"c4\"/><d id=\"d1\"/><c id=\"c5\"/></b></a>"
            + "<e id=\"e1\"/></root>";

    private static Node node(final Document doc, final String xPath) throws Exception {
        return XPathAPI.selectSingleNode(doc, xPath);
    }

    /**
     * Forward axes, including positional predicates (document order).
     *
     * @throws Exception in case of problems
     */
    @Test
    public void forwardAxes() throws Exception {
        final Document doc = parse(XML);
        assertEquals("c#c3", select(node(doc, "//b[@id='b2']"), "child::*"), "//b[@id='b2'] -> child::*");
        assertEquals("b#b1 c#c1 c#c2 b#b2 c#c3",
                select(node(doc, "//a[@id='a1']"), "descendant::*"),
                "//a[@id='a1'] -> descendant::*");
        assertEquals("c#c2",
                select(node(doc, "//a[@id='a1']"), "descendant::c[2]"),
                "//a[@id='a1'] -> descendant::c[2]");
        assertEquals("a#a1 b#b1 c#c1 c#c2 b#b2 c#c3",
                select(node(doc, "//a[@id='a1']"), "descendant-or-self::*"),
                "//a[@id='a1'] -> descendant-or-self::*");
        assertEquals("a#a1",
                select(node(doc, "//a[@id='a1']"), "descendant-or-self::a"),
                "//a[@id='a1'] -> descendant-or-self::a");
        assertEquals("b#b2 c#c3 a#a2 b#b3 c#c4 d#d1 c#c5 e#e1",
                select(node(doc, "//c[@id='c2']"), "following::*"),
                "//c[@id='c2'] -> following::*");
        assertEquals("b#b2", select(node(doc, "//c[@id='c2']"), "following::*[1]"), "//c[@id='c2'] -> following::*[1]");
        assertEquals("c#c5",
                select(node(doc, "//c[@id='c2']"), "following::c[last()]"),
                "//c[@id='c2'] -> following::c[last()]");
        assertEquals("d#d1 c#c5",
                select(node(doc, "//c[@id='c4']"), "following-sibling::*"),
                "//c[@id='c4'] -> following-sibling::*");
        assertEquals("c#c5",
                select(node(doc, "//c[@id='c4']"), "following-sibling::c"),
                "//c[@id='c4'] -> following-sibling::c");
        assertEquals("c#c5",
                select(node(doc, "//c[@id='c4']"), "following-sibling::*[last()]"),
                "//c[@id='c4'] -> following-sibling::*[last()]");
    }

    /**
     * Reverse axes: positional predicates count in reverse document order, results are in document order.
     *
     * @throws Exception in case of problems
     */
    @Test
    public void reverseAxes() throws Exception {
        final Document doc = parse(XML);
        assertEquals("root#r a#a1 b#b2",
                select(node(doc, "//c[@id='c3']"), "ancestor::*"),
                "//c[@id='c3'] -> ancestor::*");
        assertEquals("b#b2", select(node(doc, "//c[@id='c3']"), "ancestor::*[1]"), "//c[@id='c3'] -> ancestor::*[1]");
        assertEquals("root#r",
                select(node(doc, "//c[@id='c3']"), "ancestor::*[last()]"),
                "//c[@id='c3'] -> ancestor::*[last()]");
        assertEquals("root#r a#a1 b#b2 c#c3",
                select(node(doc, "//c[@id='c3']"), "ancestor-or-self::*"),
                "//c[@id='c3'] -> ancestor-or-self::*");
        assertEquals("b#b2",
                select(node(doc, "//c[@id='c3']"), "ancestor-or-self::*[2]"),
                "//c[@id='c3'] -> ancestor-or-self::*[2]");
        assertEquals("a#a1 b#b1 c#c1 c#c2 b#b2 c#c3",
                select(node(doc, "//c[@id='c4']"), "preceding::*"),
                "//c[@id='c4'] -> preceding::*");
        assertEquals("c#c3", select(node(doc, "//c[@id='c4']"), "preceding::*[1]"), "//c[@id='c4'] -> preceding::*[1]");
        assertEquals("c#c3", select(node(doc, "//c[@id='c4']"), "preceding::c[1]"), "//c[@id='c4'] -> preceding::c[1]");
        assertEquals("c#c1",
                select(node(doc, "//c[@id='c4']"), "preceding::c[last()]"),
                "//c[@id='c4'] -> preceding::c[last()]");
        assertEquals("c#c1",
                select(node(doc, "//c[@id='c4']"), "(preceding::c)[1]"),
                "//c[@id='c4'] -> (preceding::c)[1]");
        assertEquals("b#b1",
                select(node(doc, "//b[@id='b2']"), "preceding-sibling::*"),
                "//b[@id='b2'] -> preceding-sibling::*");
        assertEquals("d#d1",
                select(node(doc, "//c[@id='c5']"), "preceding-sibling::*[1]"),
                "//c[@id='c5'] -> preceding-sibling::*[1]");
        assertEquals("c#c4",
                select(node(doc, "//c[@id='c5']"), "preceding-sibling::*[2]"),
                "//c[@id='c5'] -> preceding-sibling::*[2]");
        assertEquals("c#c1 c#c2",
                select(node(doc, "//c[@id='c3']"), "../preceding-sibling::b/c"),
                "//c[@id='c3'] -> ../preceding-sibling::b/c");
        assertEquals("a#a2",
                select(node(doc, "//e"), "preceding::*[@id='c5']/ancestor::a"),
                "//e -> preceding::*[@id='c5']/ancestor::a");
    }

    /**
     * self, attribute and parent steps.
     *
     * @throws Exception in case of problems
     */
    @Test
    public void otherAxes() throws Exception {
        final Document doc = parse(XML);
        assertEquals("a#a1", select(node(doc, "//b[@id='b2']"), "parent::*"), "//b[@id='b2'] -> parent::*");
        assertEquals("b#b1", select(node(doc, "//b[@id='b1']"), "self::b"), "//b[@id='b1'] -> self::b");
        assertEquals("", select(node(doc, "//b[@id='b1']"), "self::c"), "//b[@id='b1'] -> self::c");
        assertEquals("@id @x", select(node(doc, "//a[@id='a2']"), "attribute::*"), "//a[@id='a2'] -> attribute::*");
        assertEquals("a#a2", select(node(doc, "//a[@id='a2']"), "@x/.."), "//a[@id='a2'] -> @x/..");
        assertEquals("root#r", select(node(doc, "//c[@id='c1']"), "../../.."), "//c[@id='c1'] -> ../../..");
        assertEquals("c#c1", select(node(doc, "//c[@id='c1']"), "./self::node()"), "//c[@id='c1'] -> ./self::node()");
    }

    /**
     * Abbreviated location paths, nested predicates and positional predicates per parent.
     *
     * @throws Exception in case of problems
     */
    @Test
    public void locationPaths() throws Exception {
        final Document doc = parse(XML);
        assertEquals("c#c1 c#c2 c#c3 c#c4 c#c5", select(doc, "//c"), "//c");
        assertEquals("c#c1 c#c3 c#c4", select(doc, "//c[1]"), "//c[1]");
        assertEquals("c#c1", select(doc, "(//c)[1]"), "(//c)[1]");
        assertEquals("c#c2 c#c3 c#c5", select(doc, "//c[last()]"), "//c[last()]");
        assertEquals("c#c5", select(doc, "(//c)[last()]"), "(//c)[last()]");
        assertEquals("c#c2 c#c5", select(doc, "//b/c[2]"), "//b/c[2]");
        assertEquals("b#b1 b#b2 b#b3", select(doc, "//b[c]"), "//b[c]");
        assertEquals("b#b2", select(doc, "//b[not(c[2])]"), "//b[not(c[2])]");
        assertEquals("c#c4 c#c5", select(doc, "//b[d]/c"), "//b[d]/c");
        assertEquals("c#c3", select(doc, "//a/b[2]/c"), "//a/b[2]/c");
        assertEquals("d#d1", select(doc, "/root/a[2]/b/*[2]"), "/root/a[2]/b/*[2]");
        assertEquals("a#a1", select(doc, "//a[b/c[@id='c3']]"), "//a[b/c[@id='c3']]");
        assertEquals("a#a2", select(doc, "//a[.//d]"), "//a[.//d]");
        assertEquals("c#c4 c#c5", select(doc, "//c[../../@x]"), "//c[../../@x]");
        assertEquals("a#a1 b#b1", select(doc, "//*[count(*) = 2]"), "//*[count(*) = 2]");
        assertEquals("@id @id", select(doc, "//*[count(c) > 1]/@id"), "//*[count(c) > 1]/@id");
        assertEquals("b#b2 b#b3", select(doc, "//b[position() = last()]"), "//b[position() = last()]");
        assertEquals("b#b2 b#b3", select(doc, "//b[c][last()]"), "//b[c][last()]");
        assertEquals("c#c1 c#c4", select(doc, "//c[following-sibling::c]"), "//c[following-sibling::c]");
        assertEquals("c#c1 c#c3 c#c4", select(doc, "//c[not(preceding-sibling::*)]"), "//c[not(preceding-sibling::*)]");
        assertEquals("c#c3", select(doc, "/descendant::c[3]"), "/descendant::c[3]");
        assertEquals("c#c3", select(doc, "//descendant::c[3]"), "//descendant::c[3]");
        assertEquals("b#b2", select(doc, "/root//b[2]"), "/root//b[2]");
        assertEquals("b#b2", select(doc, "/root/descendant::b[2]"), "/root/descendant::b[2]");
        assertEquals("b#b2", select(doc, "//b[@id = //c[@id='c3']/../@id]"), "//b[@id = //c[@id='c3']/../@id]");
        assertEquals("c#c2 d#d1",
                select(doc, "//*[self::c or self::d][position() mod 2 = 0]"),
                "//*[self::c or self::d][position() mod 2 = 0]");
    }

    /**
     * Unions are returned in document order without duplicates.
     *
     * @throws Exception in case of problems
     */
    @Test
    public void unions() throws Exception {
        final Document doc = parse(XML);
        assertEquals("c#c1 c#c2 c#c4 c#c5",
                select(doc, "//*[@id='b1']/c | //*[@id='b3']/c"),
                "//*[@id='b1']/c | //*[@id='b3']/c");
        assertEquals("a#a1 c#c1 a#a2 c#c5",
                select(doc, "//c[@id='c5'] | //c[@id='c1'] | //a"),
                "//c[@id='c5'] | //c[@id='c1'] | //a");
        assertEquals("c#c4 d#d1 c#c5", select(doc, "(//c | //d)[position() > 3]"), "(//c | //d)[position() > 3]");
    }

    /**
     * Steps on attributes and on the document node.
     *
     * @throws Exception in case of problems
     */
    @Test
    public void attributeAndRootContext() throws Exception {
        final Document doc = parse(XML);
        final Node attr = node(doc, "//a[@id='a2']/@x");
        assertEquals("@x", select(attr, "."));
        assertEquals("a#a2", select(attr, ".."));
        assertEquals("root#r a#a2", select(attr, "ancestor::*"));
        assertEquals("", select(attr, "child::node()"));
        assertEquals("", select(attr, "following-sibling::node()"));
        assertEquals("b#b3 c#c4 d#d1 c#c5 e#e1", select(attr, "following::*"));
        assertEquals("", select(doc, "parent::node()"));
        assertEquals("", select(doc, "ancestor::node()"));
        assertEquals("root#r", select(doc, "child::*"));
        assertEquals("1", eval(attr, "count(ancestor-or-self::node()) - 3"));
    }

    /**
     * Unions of child steps, also inside predicates (UnionChildIterator).
     *
     * @throws Exception in case of problems
     */
    @Test
    public void unionsOfChildSteps() throws Exception {
        final Document doc = parse(XML);
        final Node root = doc.getDocumentElement();
        assertEquals("a#a1 a#a2 e#e1", select(root, "a | e"));
        assertEquals("a#a1 e#e1", select(root, "e | a[1]"));
        assertEquals("b#b1 b#b2 b#b3 e#e1", select(root, "a/b | e"));
        assertEquals("c#c4 d#d1 c#c5", select(node(doc, "//a[@id='a2']"), "b/c | b/d"));
        assertEquals("a#a1 a#a2 e#e1", select(root, "*[self::a | self::e]"));
        assertEquals("a#a1 a#a2", select(root, "a[b/c[@id='c3'] | @x]"));
        assertEquals("b#b2 b#b3", select(doc, "//b[c[@id='c3'] | d]"));
        assertEquals("b#b2 b#b3", select(doc, "//b[c | d][last()]"));
        assertEquals("b#b3", select(doc, "//b[(c | d)[3]]"));
        assertEquals("9", eval(doc, "count(//a/b | //a/b/c | //e)"));
    }
}
