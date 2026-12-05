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

import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.htmlunit.xpath.objects.XNodeSet;
import org.htmlunit.xpath.objects.XObject;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Compares the results of a broad set of expressions with the XPath engine of the JDK.
 * Both engines descend from Xalan, so a difference usually points to a regression of this fork.
 * Expressions that hit known bugs of the JDK engine do not belong here; test those against
 * the XPath 1.0 specification instead.
 */
public class JdkDifferentialTest extends AbstractXPathTest {

    private static final String XML = "<root a='1' b='x'>"
            + "<s id='s1' n='3'><p>one</p><p>two</p><p n='5'>three</p></s>"
            + "<s id='s2' n='-2.5'><p>four</p><q><p>five</p></q><!--c--><?pi d?></s>"
            + "<s id='s3'>  mixed <b>bold</b> text  </s>"
            + "<t>1</t><t>2</t><t>3</t><t>x</t><u> 4 </u><v></v>"
            + "</root>";

    private static final String[] EXPRESSIONS = {
        // location paths
        "//p", "//p[1]", "//p[last()]", "(//p)[last()]", "//p[position() > 1]", "//s/p[2]",
        "//p/ancestor::s", "//p/ancestor-or-self::*", "//q/preceding-sibling::*", "//p/following::p",
        "//p/preceding::p", "//s[2]/descendant::node()", "//s[2]/node()", "//comment()",
        "//processing-instruction()", "//processing-instruction('pi')", "//text()", "//s[3]/text()",
        "//@*", "//@n", "/root/@*", "//q/..", "//q/../@id", "//*[self::p or self::t][3]",
        "//p[count(../p) = 3]", "//p[count(preceding-sibling::p) = 1]", "//s[count(p) > 1]/@id",
        "//p[ancestor::s/@id = 's2']", "//p[position() mod 2 = 1]", "//s/p[position() = last() - 1]",
        "//p[last()][1]", "//p[1][last()]", "//t[position() = last()]", "/root/s[p][2]/p[1]",
        "//s[.//b]", "//*[not(*)]", "//*[@n][@id]", "//*[@n and not(@id)]", "/*/*[3]/*", "//v",
        // unions
        "count(//p | //t)", "count(//p | //p)", "(//p | //t)[3]", "(//t | //p)[1]", "//p[2] | //p[1]",
        "//s[1] | //s[1]/p | //t[1]",
        // node-set comparisons
        "//p[. = 'two']", "//s[p = 'two']", "//s[p != 'two']", "//s[not(p = 'two')]", "//*[@n > 0]",
        "//*[@n < 0]", "//*[@n = 3]", "//t[. > 1]", "//t[. >= 2][. <= 3]", "//t = 2", "//t != 2",
        "//t < //t", "//t > //t", "//t = //p", "//t[1] = true()", "//zz = false()", "//zz != false()",
        "//t = //u", "//u = 4", "//u = ' 4 '", "//v = ''", "//zz = ''", "//t[. = 1 or . = 3]",
        "//t[. = 1 and . = 3]", "//s[@id = 's1']/@n = //t[3]", "1 = //t", "'x' = //t", "2 < //t",
        // functions
        "count(//*)", "count(//node())", "count(//t[. = 'x'])", "sum(//t[number(.) = number(.)])",
        "sum(//@n)", "sum(//t)", "sum(//u)", "string(//s[3])", "normalize-space(//s[3])",
        "string-length(//s[3])", "string-length()", "concat(//p[1], '-', //p[2])",
        "substring-before('a/b/c','/')", "substring-after('a/b/c','/')", "substring-before('abc','x')",
        "substring-after('abc','')", "translate('abc','abc','AB')", "translate('--a--','-','')",
        "contains(//s[1], 'two')", "contains('abc', '')", "starts-with(//p[1],'on')",
        "local-name(//*[3])", "name(/*)", "namespace-uri(/*)", "boolean(//zz)", "boolean(//p)",
        "boolean('')", "boolean('0')", "boolean(0)", "boolean(0 div 0)", "not(//zz)",
        "number('  12 ')", "number(//u)", "number(true())", "number(//zz)", "string(true())",
        "string(//zz)", "string(0 div 0)", "floor(-1.5)", "ceiling(-1.5)", "floor(1.5)",
        "ceiling(1.2)", "round(-1.5)", "round(1.5)", "id('s2')", "id('s1 s3')", "lang('en')",
        "string(number('1e3'))", "string(1 div 3)", "string(100000000000000000000)",
        "string(0.1 + 0.2)", "string(-0.000001)", "string(123456789012345678)",
        "normalize-space('  a  b  ')", "normalize-space()", "concat('a', 1, true())",
        // arithmetic and logic
        "1 div 0", "-1 div 0", "0 div 0", "5 mod 2", "-5 mod 2", "5 mod -2", "5.5 mod 2", "2 + 3 * 4",
        "(2 + 3) * 4", "10 - 2 - 3", "2 * -3", "-(2)", "- //t[1]", "//t[1] + //t[2]", "//t[4] + 1",
        "1 = 1.0", "1 < 2 < 3", "3 > 2 > 1", "true() and false() or true()", "1 and 0", "'a' or ''",
        "true() = 1", "false() = 0", "'1' = 1", "'abc' = 'abc'", "'abc' != 'abd'", "2 >= '2'",
    };

    /** @throws Exception in case of problems */
    @Test
    public void sameResultsAsJdk() throws Exception {
        final Document doc = parse(XML);
        final javax.xml.xpath.XPath jdk = XPathFactory.newInstance().newXPath();
        final StringBuilder differences = new StringBuilder();
        for (final String expression : EXPRESSIONS) {
            final String expected = jdk(jdk, doc, expression);
            final String actual = ours(doc, expression);
            if (!expected.equals(actual)) {
                differences.append(expression).append(": jdk=[").append(expected)
                    .append("] htmlunit=[").append(actual).append("]\n");
            }
        }
        assertEquals("", differences.toString());
    }

    private static String ours(final Node context, final String expression) throws Exception {
        final XObject result = XPathAPI.eval(context, expression);
        if (result instanceof XNodeSet) {
            return render(result.nodelist());
        }
        return result.str();
    }

    private static String jdk(final javax.xml.xpath.XPath jdk, final Node context, final String expression)
            throws XPathExpressionException {
        try {
            return render((NodeList) jdk.evaluate(expression, context, XPathConstants.NODESET));
        }
        catch (final XPathExpressionException e) {
            // not a node-set
            return jdk.evaluate(expression, context);
        }
    }

    private static String render(final NodeList nodes) {
        final StringBuilder result = new StringBuilder("nodes:");
        for (int i = 0; i < nodes.getLength(); i++) {
            final Node node = nodes.item(i);
            result.append(' ').append(node.getNodeName()).append('=').append(node.getTextContent());
        }
        return result.toString();
    }
}
