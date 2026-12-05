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

/** Unit test for substring() function. */
public class SubstringTest extends AbstractXPathTest {

  /** @throws Exception in case of problems */
  @Test
  public void substringOfNumber() throws Exception {
    final List<?> hits = getByXpath("substring(1234, 3)");
    assertEquals(1, hits.size());
    assertEquals("34", hits.get(0));
  }

  /** @throws Exception in case of problems */
  @Test
  public void substringOfNumber2() throws Exception {
    final List<?> hits = getByXpath("substring(1234, 2, 3)");
    assertEquals(1, hits.size());
    assertEquals("234", hits.get(0));
  }

  /** @throws Exception in case of problems */
  @Test
  public void unusualSubstring1() throws Exception {
    final List<?> hits = getByXpath("substring('12345', 1.5, 2.6)");
    assertEquals(1, hits.size());
    assertEquals("234", hits.get(0));
  }

  /** @throws Exception in case of problems */
  @Test
  public void unusualSubstring2() throws Exception {
    final List<?> hits = getByXpath("substring('12345', 0, 3)");
    assertEquals(1, hits.size());
    assertEquals("12", hits.get(0));
  }

  /** @throws Exception in case of problems */
  @Test
  public void unusualSubstring3() throws Exception {
    final List<?> hits = getByXpath("substring('12345', 0 div 0, 3)");
    assertEquals(1, hits.size());
    assertEquals("", hits.get(0));
  }

  /** @throws Exception in case of problems */
  @Test
  public void unusualSubstring4() throws Exception {
    final List<?> hits = getByXpath("substring('12345', 1, 0 div 0)");
    assertEquals(1, hits.size());
    assertEquals("", hits.get(0));
  }

  /** @throws Exception in case of problems */
  @Test
  public void unusualSubstring5() throws Exception {
    final List<?> hits = getByXpath("substring('12345', -42, 1 div 0)");
    assertEquals(1, hits.size());
    assertEquals("12345", hits.get(0));
  }

  /** @throws Exception in case of problems */
  @Test
  public void unusualSubstring6() throws Exception {
    final List<?> hits = getByXpath("substring('12345', -1 div 0, 1 div 0)");
    assertEquals(1, hits.size());
    assertEquals("", hits.get(0));
  }

  /** @throws Exception in case of problems */
  @Test
  public void substringOfNaN() throws Exception {
    final List<?> hits = getByXpath("substring(0 div 0, 2)");
    assertEquals(1, hits.size());
    assertEquals("aN", hits.get(0));
  }

  /** @throws Exception in case of problems */
  @Test
  public void substringOfEmptyString() throws Exception {
    final List<?> hits = getByXpath("substring('', 2)");
    assertEquals(1, hits.size());
    assertEquals("", hits.get(0));
  }

  /** @throws Exception in case of problems */
  @Test
  public void substringLengthZero() throws Exception {
    final List<?> hits = getByXpath("substring('12345', 2, 0)");
    assertEquals(1, hits.size());
    assertEquals("", hits.get(0));
  }

  /** @throws Exception in case of problems */
  @Test
  public void substringWithNegativeLength() throws Exception {
    final List<?> hits = getByXpath("substring('12345', 2, -3)");
    assertEquals(1, hits.size());
    assertEquals("", hits.get(0));
  }

  /** @throws Exception in case of problems */
  @Test
  public void substringWithNegativeLength2() throws Exception {
    final List<?> hits = getByXpath("substring('12345', 2, -1)");
    assertEquals(1, hits.size());
    assertEquals("", hits.get(0));
  }

  /** @throws Exception in case of problems */
  @Test
  public void substringWithExcessiveLength() throws Exception {
    final List<?> hits = getByXpath("substring('12345', 2, 32)");
    assertEquals(1, hits.size());
    assertEquals("2345", hits.get(0));
  }

  /** @throws Exception in case of problems */
  @Test
  public void substringNegativeStartNoLength() throws Exception {
    final List<?> hits = getByXpath("substring('Hello', -50)");
    assertEquals(1, hits.size());
    assertEquals("Hello", hits.get(0));
  }

  /** @throws Exception in case of problems */
  @Test
  public void substringNegativeStartWithLength() throws Exception {
    final List<?> hits = getByXpath("substring('Hello', -50, 20)");
    assertEquals(1, hits.size());
    assertEquals("", hits.get(0));
  }

  /** @throws Exception in case of problems */
  @Test
  public void substringFunctionRequiresAtLeastTwoArguments() throws Exception {
    assertGetByXpathException(
        "substring('a')",
        "Could not retrieve XPath >substring('a')< on [#document: null]",
        "FuncSubstring only allows 2 or 3 arguments");
  }

  /** @throws Exception in case of problems */
  @Test
  public void substringFunctionRequiresAtMostThreeArguments() throws Exception {
    assertGetByXpathException(
        "substring('a', 1, 1, 4)",
        "Could not retrieve XPath >substring('a', 1, 1, 4)< on [#document: null]",
        "FuncSubstring only allows 2 or 3 arguments");
  }

  /**
   * The length is rounded before it is compared (XPath 1.0 section 4.2).
   *
   * @throws Exception in case of problems
   */
  @Test
  public void substringLengthRoundsUpToOne() throws Exception {
    assertEquals("2", eval(parse("<root/>"), "substring('12345', 1.5, 0.6)"));
    assertEquals("2", eval(parse("<root/>"), "substring('12345', 2, 0.5)"));
    assertEquals("", eval(parse("<root/>"), "substring('12345', 2, 0.49)"));
  }

  /**
   * A NaN start never selects anything, independent of the length.
   *
   * @throws Exception in case of problems
   */
  @Test
  public void substringNaNStartWithHugeLength() throws Exception {
    assertEquals("", eval(parse("<root/>"), "substring('12345', 0 div 0, 2000000)"));
    assertEquals("", eval(parse("<root/>"), "substring('12345', 0 div 0)"));
  }

  /** @throws Exception in case of problems */
  @Test
  public void substringSpecExamples() throws Exception {
    final Document doc = parse("<root/>");
    assertEquals("234", eval(doc, "substring('12345', 1.5, 2.6)"));
    assertEquals("12", eval(doc, "substring('12345', 0, 3)"));
    assertEquals("", eval(doc, "substring('12345', 0 div 0, 3)"));
    assertEquals("", eval(doc, "substring('12345', 1, 0 div 0)"));
    assertEquals("12345", eval(doc, "substring('12345', -42, 1 div 0)"));
    assertEquals("", eval(doc, "substring('12345', -1 div 0, 1 div 0)"));
  }

  /** @throws Exception in case of problems */
  @Test
  public void substringBoundaries() throws Exception {
    final Document doc = parse("<root/>");
    assertEquals("", eval(doc, "substring('', 1, 2)"));
    assertEquals("", eval(doc, "substring('12345', 6)"));
    assertEquals("5", eval(doc, "substring('12345', 5)"));
    assertEquals("", eval(doc, "substring('12345', 1 div 0)"));
    assertEquals("12345", eval(doc, "substring('12345', -1 div 0)"));
    assertEquals("", eval(doc, "substring('12345', 3, -1)"));
    assertEquals("", eval(doc, "substring('12345', 3, -1 div 0)"));
    assertEquals("345", eval(doc, "substring('12345', 3, 1 div 0)"));
    assertEquals("12345", eval(doc, "substring('12345', -1, 100)"));
    assertEquals("1", eval(doc, "substring('12345', -1, 3)"));
    assertEquals("45", eval(doc, "substring('12345', 3.5, 2)"));
    assertEquals("34", eval(doc, "substring('12345', 2.5, 2)"));
  }
}
