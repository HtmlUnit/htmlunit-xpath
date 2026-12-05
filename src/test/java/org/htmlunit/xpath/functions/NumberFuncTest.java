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
package org.htmlunit.xpath.functions;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.htmlunit.xpath.AbstractXPathTest;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;

/** Unit tests for the XPath number() function. */
public class NumberFuncTest extends AbstractXPathTest {

  /** @throws Exception in case of problems */
  @Test
  public void numberFromString() throws Exception {
    final String xml = "<root><p>42</p></root>";
    final List<?> hits = getByXpath(xml, "//p[number(.)=42]");
    assertEquals(1, hits.size());
  }

  /** @throws Exception in case of problems */
  @Test
  public void numberFromStringWithWhitespace() throws Exception {
    final String xml = "<root><p a='  4\t'/></root>";
    final List<?> hits = getByXpath(xml, "//p[@a=number('  4\t')]");
    assertEquals(1, hits.size());
  }

  /** @throws Exception in case of problems */
  @Test
  public void numberFromTrue() throws Exception {
    final String xml = "<root><p a='1'/></root>";
    final List<?> hits = getByXpath(xml, "//p[@a=number(true())]");
    assertEquals(1, hits.size());
  }

  /** @throws Exception in case of problems */
  @Test
  public void numberFromFalse() throws Exception {
    final String xml = "<root><p a='0'/></root>";
    final List<?> hits = getByXpath(xml, "//p[@a=number(false())]");
    assertEquals(1, hits.size());
  }

  /** @throws Exception in case of problems */
  @Test
  public void numberFromNonNumericString() throws Exception {
    final String xml = "<root><p>abc</p></root>";
    // number('abc') returns NaN, NaN != NaN so no match
    final List<?> hits = getByXpath(xml, "//p[number(.)=number(.)]");
    assertEquals(0, hits.size());
  }

  /** @throws Exception in case of problems */
  @Test
  public void numberFromNegative() throws Exception {
    final String xml = "<root><p a='-5'/></root>";
    final List<?> hits = getByXpath(xml, "//p[number(@a)=-5]");
    assertEquals(1, hits.size());
  }

  /** @throws Exception in case of problems */
  @Test
  public void numberFromDecimal() throws Exception {
    final String xml = "<root><p a='3.14'/></root>";
    final List<?> hits = getByXpath(xml, "//p[number(@a)=3.14]");
    assertEquals(1, hits.size());
  }

  /**
   * Only #x20, #x9, #xD and #xA are whitespace for number(); String.trim() strips more.
   *
   * @throws Exception in case of problems
   */
  @Test
  public void numberIgnoresOnlyXmlWhitespace() throws Exception {
    final Document doc = parse("<root/>");
    assertEquals("5", eval(doc, "number(' \t\r\n5 \t\r\n')"));
    assertEquals("NaN", eval(doc, "number('\u000B5')"));
    assertEquals("NaN", eval(doc, "number('\u000C5')"));
    assertEquals("NaN", eval(doc, "number('5\u0001')"));
    assertEquals("NaN", eval(doc, "number('\u00A05')"));
  }

  /**
   * Number ::= '-'? (Digits ('.' Digits?)? | '.' Digits).
   *
   * @throws Exception in case of problems
   */
  @Test
  public void numberGrammar() throws Exception {
    final Document doc = parse("<root/>");
    assertEquals("-0.5", eval(doc, "number('-.5')"));
    assertEquals("5", eval(doc, "number('5.')"));
    assertEquals("0.5", eval(doc, "number('.5')"));
    assertEquals("-12.25", eval(doc, "number('-12.25')"));
    assertEquals("NaN", eval(doc, "number('')"));
    assertEquals("NaN", eval(doc, "number('   ')"));
    assertEquals("NaN", eval(doc, "number('-')"));
    assertEquals("NaN", eval(doc, "number('.')"));
    assertEquals("NaN", eval(doc, "number('-.')"));
    assertEquals("NaN", eval(doc, "number('+5')"));
    assertEquals("NaN", eval(doc, "number('--5')"));
    assertEquals("NaN", eval(doc, "number('5-')"));
    assertEquals("NaN", eval(doc, "number('1.2.3')"));
    assertEquals("NaN", eval(doc, "number('1e3')"));
    assertEquals("NaN", eval(doc, "number('Infinity')"));
    assertEquals("NaN", eval(doc, "number('1 2')"));
    assertEquals("NaN", eval(doc, "number('\u0665')"));
  }

  /** @throws Exception in case of problems */
  @Test
  public void numberOfNodeSet() throws Exception {
    final Document doc = parse("<root><a> 7 </a><a>8</a><b>x</b></root>");
    assertEquals("7", eval(doc, "number(//a)"));
    assertEquals("NaN", eval(doc, "number(//b)"));
    assertEquals("NaN", eval(doc, "number(//missing)"));
    assertEquals("15", eval(doc, "sum(//a)"));
    assertEquals("NaN", eval(doc, "sum(//a | //b)"));
  }
}
