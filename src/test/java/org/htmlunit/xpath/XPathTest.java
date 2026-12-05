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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.ErrorListener;
import javax.xml.transform.TransformerException;

import org.htmlunit.xpath.compiler.FunctionTable;
import org.htmlunit.xpath.functions.Function;
import org.htmlunit.xpath.functions.FunctionOneArg;
import org.htmlunit.xpath.functions.WrongNumberArgsException;
import org.htmlunit.xpath.objects.XObject;
import org.htmlunit.xpath.objects.XString;
import org.htmlunit.xpath.xml.utils.PrefixResolver;
import org.htmlunit.xpath.xml.utils.PrefixResolverDefault;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

/** Tests for the {@link XPath} class: compiling, executing, match patterns and extensions. */
public class XPathTest extends AbstractXPathTest {

    private static final String XML = "<root><p id='1' x='a'>one</p><p id='2'>two</p><q/></root>";

    /**
     * Custom function used to test {@link FunctionTable#installFunction(String, Class)}.
     * FunctionOneArg has no accessor for its argument, so it is captured in setArg().
     */
    public static class UpperCase extends FunctionOneArg {
        private Expression arg_;

        @Override
        public void setArg(final Expression arg, final int argNum) throws WrongNumberArgsException {
            super.setArg(arg, argNum);
            arg_ = arg;
        }

        @Override
        public XObject execute(final XPathContext xctxt) throws TransformerException {
            return new XString(arg_.execute(xctxt).str().toUpperCase(Locale.ROOT));
        }
    }

    private static XObject execute(final XPath xpath, final Node context) throws TransformerException {
        return xpath.execute(new XPathContext(), context, new PrefixResolverDefault(context));
    }

    /** @throws Exception in case of problems */
    @Test
    public void selectConstructors() throws Exception {
        final Document doc = parse(XML);
        final PrefixResolver pr = new PrefixResolverDefault(doc.getDocumentElement());

        assertEquals("2", execute(new XPath("count(//p)", pr, XPath.SELECT), doc).str());
        assertEquals("2", execute(new XPath("count(//p)", pr, XPath.SELECT, null), doc).str());
        assertEquals("2",
                execute(new XPath("count(//p)", pr, XPath.SELECT, null, new FunctionTable()), doc).str());

        final XPath xpath = new XPath("//p[2]", pr, XPath.SELECT);
        assertNotNull(xpath.getLocator());
        final int handle = new XPathContext().getDTMHandleFromNode(doc);
        final XPathContext ctx = new XPathContext();
        assertEquals("two", xpath.execute(ctx, ctx.getDTMHandleFromNode(doc), pr).str());
        assertTrue(handle != 0);
    }

    /** @throws Exception in case of problems */
    @Test
    public void invalidType() throws Exception {
        assertThrows(RuntimeException.class, () -> new XPath("p", null, 42));
        assertThrows(RuntimeException.class, () -> new XPath("p", null, 42, null, new FunctionTable()));
    }

    /** @throws Exception in case of problems */
    @Test
    public void syntaxErrorsThrow() throws Exception {
        final String[] invalid = {
            "", "//", "//[", "p[", "p]", "'abc", "\"abc", "foo()", "concat('a')", "substring('a')", "1 +",
            "p/", "@", "p[1]]", "(p", "p)", "ancestor::", "unknown::p", "..[1]", ".[1]", "p[]", "$var",
            "1 = = 2"};
        for (final String expr : invalid) {
            assertThrows(TransformerException.class, () -> new XPath(expr, null, XPath.SELECT), expr);
        }
    }

    /** @throws Exception in case of problems */
    @Test
    public void errorListenerReceivesFatalErrors() throws Exception {
        final List<String> errors = new ArrayList<>();
        final ErrorListener listener = new ErrorListener() {
            @Override
            public void warning(final TransformerException e) {
                errors.add("warning: " + e.getMessage());
            }

            @Override
            public void error(final TransformerException e) throws TransformerException {
                errors.add("error: " + e.getMessage());
                throw e;
            }

            @Override
            public void fatalError(final TransformerException e) throws TransformerException {
                errors.add("fatal: " + e.getMessage());
                throw e;
            }
        };
        assertThrows(TransformerException.class, () -> new XPath("foo()", null, XPath.SELECT, listener));
        assertEquals("[fatal: Could not find function: foo]", errors.toString());
    }

    /** @throws Exception in case of problems */
    @Test
    public void runtimeErrorsAreReported() throws Exception {
        final Document doc = parse(XML);
        // a number can not be converted into a node-set
        final XObject result = XPathAPI.eval(doc, "1");
        assertThrows(TransformerException.class, result::nodelist);
        assertThrows(TransformerException.class, result::nodeset);
        assertThrows(TransformerException.class, result::iter);
        assertThrows(TransformerException.class, () -> XPathAPI.selectNodeList(doc, "count(//p)"));

        final XPathContext ctx = new XPathContext();
        assertSame(ctx.getErrorListener(), ctx.getErrorListener());
        assertThrows(IllegalArgumentException.class, () -> ctx.setErrorListener(null));
    }

    /** @throws Exception in case of problems */
    @Test
    public void customFunction() throws Exception {
        final Document doc = parse(XML);
        final FunctionTable table = new FunctionTable();
        assertFalse(table.functionAvailable("upper-case"));
        final int id = table.installFunction("upper-case", UpperCase.class);
        assertTrue(table.functionAvailable("upper-case"));
        assertTrue(table.functionAvailable("concat"));

        final XPath xpath = new XPath("upper-case(//p[1])", null, XPath.SELECT, null, table);
        assertEquals("ONE", execute(xpath, doc).str());
        assertThrows(TransformerException.class, () -> new XPath("upper-case(//p[1])", null, XPath.SELECT));

        // installing again replaces the implementation but keeps the id
        assertEquals(id, table.installFunction("upper-case", UpperCase.class));
    }

    /**
     * A built-in function can be replaced for one function table only.
     *
     * @throws Exception in case of problems
     */
    @Test
    public void overrideBuiltInFunction() throws Exception {
        final Document doc = parse(XML);
        final FunctionTable table = new FunctionTable();
        table.installFunction("string", UpperCase.class);
        assertEquals("TWO", execute(new XPath("string(//p[2])", null, XPath.SELECT, null, table), doc).str());
        assertEquals("two", execute(new XPath("string(//p[2])", null, XPath.SELECT), doc).str());
    }

    /**
     * Match patterns (XSLT style): executing the pattern returns the score of its last step
     * (QName 0, NCName:* -0.25, node test -0.5, with predicates 0.5) or MATCH_SCORE_NONE.
     *
     * @throws Exception in case of problems
     */
    @Test
    public void matchPatterns() throws Exception {
        final Document doc = parse("<root xmlns:n='urn:n'><p id='1' x='a'>one</p><p id='2'/><n:q/></root>");
        final Node p1 = XPathAPI.selectSingleNode(doc, "//p[1]");
        final Node p2 = XPathAPI.selectSingleNode(doc, "//p[2]");
        final Node attr = XPathAPI.selectSingleNode(doc, "//p[1]/@x");
        final Node q = doc.getDocumentElement().getLastChild();
        final PrefixResolver pr = new PrefixResolverDefault(doc.getDocumentElement());

        assertEquals(XPath.MATCH_SCORE_QNAME, match("p", p1, pr));
        assertEquals(XPath.MATCH_SCORE_NODETEST, match("*", p1, pr));
        assertEquals(XPath.MATCH_SCORE_NODETEST, match("node()", p1, pr));
        assertEquals(XPath.MATCH_SCORE_NSWILD, match("n:*", q, pr));
        assertEquals(XPath.MATCH_SCORE_QNAME, match("n:q", q, pr));
        assertEquals(XPath.MATCH_SCORE_OTHER, match("p[@x]", p1, pr));
        assertEquals(XPath.MATCH_SCORE_NONE, match("p[@x]", p2, pr));
        assertEquals(XPath.MATCH_SCORE_QNAME, match("root/p", p1, pr));
        assertEquals(XPath.MATCH_SCORE_NONE, match("q/p", p1, pr));
        assertEquals(XPath.MATCH_SCORE_OTHER, match("/root/p[2]", p2, pr));
        assertEquals(XPath.MATCH_SCORE_NONE, match("/root/p[2]", p1, pr));
        assertEquals(XPath.MATCH_SCORE_QNAME, match("root//p", p2, pr));
        assertEquals(XPath.MATCH_SCORE_NONE, match("p//p", p2, pr));
        assertEquals(XPath.MATCH_SCORE_QNAME, match("@x", attr, pr));
        assertEquals(XPath.MATCH_SCORE_NONE, match("@y", attr, pr));
        assertEquals(XPath.MATCH_SCORE_QNAME, match("q | p", p2, pr));
        assertEquals(XPath.MATCH_SCORE_NONE, match("q | root", p2, pr));
        assertEquals(XPath.MATCH_SCORE_NONE, match("p", doc, pr));
        assertEquals(XPath.MATCH_SCORE_OTHER, match("/", doc, pr));
        assertEquals(XPath.MATCH_SCORE_NODETEST, match("text()", p1.getFirstChild(), pr));
    }

    private static double match(final String pattern, final Node node, final PrefixResolver pr)
            throws TransformerException {
        return new XPath(pattern, pr, XPath.MATCH).execute(new XPathContext(), node, pr).num();
    }

    /** @throws Exception in case of problems */
    @Test
    public void visitors() throws Exception {
        final List<String> visited = new ArrayList<>();
        final XPathVisitor visitor = new XPathVisitor() {
            @Override
            public boolean visitLocationPath() {
                visited.add("path");
                return true;
            }

            @Override
            public boolean visitFunction(final Function func) {
                visited.add("function");
                return true;
            }

            @Override
            public boolean visitBinaryOperation() {
                visited.add("binary");
                return true;
            }

            @Override
            public void visitStringLiteral() {
                visited.add("string");
            }

            @Override
            public void visitNumberLiteral() {
                visited.add("number");
            }
        };
        new XPath("count(//p) = 2 and 'a'", null, XPath.SELECT).callVisitors(visitor);
        assertTrue(visited.contains("path"), visited.toString());
        assertTrue(visited.contains("function"), visited.toString());
        assertTrue(visited.contains("binary"), visited.toString());
        assertTrue(visited.contains("number"), visited.toString());
        assertTrue(visited.contains("string"), visited.toString());
    }

    /**
     * A compiled expression can be executed repeatedly, with different context nodes.
     *
     * @throws Exception in case of problems
     */
    @Test
    public void reuseCompiledExpression() throws Exception {
        final Document doc = parse("<root><s><p>1</p><p>2</p></s><s><p>3</p></s></root>");
        final XPath xpath = new XPath("sum(p) + count(p[last()])", null, XPath.SELECT);
        final List<Node> sections = new ArrayList<>();
        for (Node n = doc.getDocumentElement().getFirstChild(); n != null; n = n.getNextSibling()) {
            sections.add(n);
        }
        for (int i = 0; i < 20; i++) {
            assertEquals("4", execute(xpath, sections.get(0)).str());
            assertEquals("4", execute(xpath, sections.get(1)).str());
        }
        // the same context can be used for several evaluations
        final XPathContext ctx = new XPathContext();
        assertEquals("4", xpath.execute(ctx, sections.get(0), null).str());
        assertEquals("4", xpath.execute(ctx, sections.get(1), null).str());
        ctx.reset();
        assertEquals("4", xpath.execute(ctx, sections.get(1), null).str());
    }

    /**
     * One compiled expression, executed concurrently with one XPathContext per execution.
     *
     * @throws Exception in case of problems
     */
    @Test
    public void concurrentExecution() throws Exception {
        final StringBuilder xml = new StringBuilder("<root>");
        for (int i = 0; i < 200; i++) {
            xml.append("<s><p>").append(i).append("</p><p>b</p></s>");
        }
        xml.append("</root>");
        // the JDK DOM expands nodes lazily and is therefore not safe for concurrent reads
        final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/dom/defer-node-expansion", false);
        final Document doc = factory.newDocumentBuilder()
                .parse(new ByteArrayInputStream(xml.toString().getBytes(StandardCharsets.UTF_8)));
        final XPath xpath = new XPath("count(//s[p[2] = 'b'][count(p) = 2]/p[1][. >= 0])", null, XPath.SELECT);

        final ExecutorService executor = Executors.newFixedThreadPool(8);
        try {
            final List<Future<String>> results = new ArrayList<>();
            for (int i = 0; i < 200; i++) {
                results.add(executor.submit(() -> execute(xpath, doc).str()));
            }
            for (final Future<String> result : results) {
                assertEquals("200", result.get());
            }
        }
        finally {
            executor.shutdownNow();
        }
    }

    /**
     * Match patterns with positional predicates and with id().
     *
     * @throws Exception in case of problems
     */
    @Test
    public void matchPatternsWithPositionAndId() throws Exception {
        final Document doc = parse("<!DOCTYPE root [<!ATTLIST p id ID #IMPLIED>]>"
                + "<root><p id='p1'/><p id='p2'/><p id='p3'/></root>");
        final Node p1 = XPathAPI.selectSingleNode(doc, "//p[1]");
        final Node p2 = XPathAPI.selectSingleNode(doc, "//p[2]");
        final Node p3 = XPathAPI.selectSingleNode(doc, "//p[3]");

        assertEquals(XPath.MATCH_SCORE_OTHER, match("p[2]", p2, null));
        assertEquals(XPath.MATCH_SCORE_NONE, match("p[2]", p1, null));
        assertEquals(XPath.MATCH_SCORE_OTHER, match("p[last()]", p3, null));
        assertEquals(XPath.MATCH_SCORE_NONE, match("p[last()]", p2, null));
        assertEquals(XPath.MATCH_SCORE_OTHER, match("p[position() > 1]", p3, null));
        assertEquals(XPath.MATCH_SCORE_OTHER, match("id('p2')", p2, null));
        assertEquals(XPath.MATCH_SCORE_NONE, match("id('p2')", p1, null));
        assertEquals(XPath.MATCH_SCORE_OTHER, match("id('p1 p3')", p3, null));
    }
}
