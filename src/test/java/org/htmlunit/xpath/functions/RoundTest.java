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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.htmlunit.xpath.AbstractXPathTest;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;

/** Unit test for round() function. */
public class RoundTest extends AbstractXPathTest {

  /** @throws Exception in case of problems */
  @Test
  public void round() throws Exception {
    final List<?> hits = getByXpath("round(1.5)");
    assertEquals(1, hits.size());
    assertEquals(2, ((Double) hits.get(0)).doubleValue(), 0.0001);
  }

  /** @throws Exception in case of problems */
  @Test
  public void negativeRound() throws Exception {
    final List<?> hits = getByXpath("round(-1.5)");
    assertEquals(1, hits.size());
    assertEquals(-1, ((Double) hits.get(0)).doubleValue(), 0.0001);
  }

  /** @throws Exception in case of problems */
  @Test
  public void negativeRound2() throws Exception {
    final List<?> hits = getByXpath("round(-0.49)");
    assertEquals(1, hits.size());
    assertEquals(0, ((Double) hits.get(0)).doubleValue(), 0.0001);
  }

  /** @throws Exception in case of problems */
  @Test
  public void roundZero() throws Exception {
    final List<?> hits = getByXpath("round(0)");
    assertEquals(1, hits.size());
    assertEquals(0.0, ((Double) hits.get(0)).doubleValue(), 0.0001);
  }

  /** @throws Exception in case of problems */
  @Test
  public void naNRoundIsNaN() throws Exception {
    final List<?> hits = getByXpath("round(1.0 div 0.0 - 2.0 div 0.0)");
    assertEquals(1, hits.size());
    final double result = ((Double) hits.get(0)).doubleValue();
    assertTrue(Double.isNaN(result));
  }

  /** @throws Exception in case of problems */
  @Test
  public void infRoundIsInf() throws Exception {
    final List<?> hits = getByXpath("round(1.0 div 0.0)");
    assertEquals(1, hits.size());
    final double result = ((Double) hits.get(0)).doubleValue();
    assertTrue(Double.isInfinite(result));
    assertTrue(result > 0);
  }

  /** @throws Exception in case of problems */
  @Test
  public void negativeInfRoundIsNegativeInf() throws Exception {
    final List<?> hits = getByXpath("round(-11.0 div 0.0)");
    assertEquals(1, hits.size());
    final double result = ((Double) hits.get(0)).doubleValue();
    assertTrue(Double.isInfinite(result));
    assertTrue(result < 0);
  }

  /** @throws Exception in case of problems */
  @Test
  public void roundFunctionRequiresAtLeastOneArgument() throws Exception {
    assertGetByXpathException(
        "round()",
        "Could not retrieve XPath >round()< on [#document: null]",
        "FuncRound only allows 1 arguments");
  }

  /** @throws Exception in case of problems */
  @Test
  public void roundFunctionRequiresExactlyOneArgument() throws Exception {
    assertGetByXpathException(
        "round(2.2, 1.2)",
        "Could not retrieve XPath >round(2.2, 1.2)< on [#document: null]",
        "FuncRound only allows 1 arguments");
  }

  /**
   * The browsers compute round() as floor(x + 0.5) in double precision, including the
   * rounding error of the addition (see HtmlUnitXPath2Test in HtmlUnit).
   *
   * @throws Exception in case of problems
   */
  @Test
  public void roundLikeBrowsers() throws Exception {
    final Document doc = parse("<root/>");
    assertEquals("1", eval(doc, "round(0.49999999999999994)"));
    assertEquals("4503599627370498", eval(doc, "round(4503599627370497)"));
    assertEquals("-4503599627370496", eval(doc, "round(-4503599627370497)"));
    assertEquals("4503599627370496", eval(doc, "round(4503599627370496)"));
  }

  /** @throws Exception in case of problems */
  @Test
  public void roundSpecialValues() throws Exception {
    final Document doc = parse("<root/>");
    assertEquals("NaN", eval(doc, "round(0 div 0)"));
    assertEquals("Infinity", eval(doc, "round(1 div 0)"));
    assertEquals("-Infinity", eval(doc, "round(-1 div 0)"));
    assertEquals("3", eval(doc, "round(2.5)"));
    assertEquals("-2", eval(doc, "round(-2.5)"));
    assertEquals("-1", eval(doc, "round(-0.5000001)"));
    // -0 can only be told apart from 0 by dividing by it
    assertEquals("-Infinity", eval(doc, "1 div round(-0.5)"));
    assertEquals("-Infinity", eval(doc, "1 div round(-0.25)"));
    assertEquals("-Infinity", eval(doc, "1 div round(-0)"));
    assertEquals("Infinity", eval(doc, "1 div round(0.25)"));
  }

  /** Direct test of the helper shared with substring(). */
  @Test
  public void roundHelper() {
    assertEquals(2.0, FuncRound.round(1.5));
    assertEquals(-1.0, FuncRound.round(-1.5));
    assertEquals(1.0e300, FuncRound.round(1.0e300));
    assertTrue(Double.isNaN(FuncRound.round(Double.NaN)));
    assertEquals(-0.0, FuncRound.round(-0.0));
  }
}
