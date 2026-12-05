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
import org.w3c.dom.Node;

/** Unit test for last() function. */
public class LastTest extends AbstractXPathTest {

  /** @throws Exception in case of problems */
  @Test
  public void last() throws Exception {
    final String xml =
        "<root>"
            + "<a>"
            + "<x>2</x>"
            + "</a>"
            + "<b>"
            + "<x>3</x>"
            + "<x>4</x>"
            + "</b>"
            + "</root>";
    final List<?> hits = getByXpath(xml, "//x[position()=last()]");
    assertEquals(2, hits.size());
    assertEquals("2", ((Node) hits.get(0)).getTextContent());
    assertEquals("4", ((Node) hits.get(1)).getTextContent());
  }

  /** @throws Exception in case of problems */
  @Test
  public void lastEmptyList() throws Exception {
    final List<?> hits = getByXpath("//x[position()=last()]");
    assertEquals(0, hits.size());
  }

  /** @throws Exception in case of problems */
  @Test
  public void falseFunctionRequiresNoArgument() throws Exception {
    assertGetByXpathException(
        "//x[position()=last(.)]",
        "Could not retrieve XPath >//x[position()=last(.)]< on [#document: null]",
        "FuncLast only allows 0 arguments");
  }

  /**
   * Outside of a predicate the context is the single initial node: size 1.
   *
   * @throws Exception in case of problems
   */
  @Test
  public void lastAtTopLevel() throws Exception {
    final Document doc = parse("<root><p/><p/></root>");
    assertEquals("1", eval(doc, "last()"));
    assertEquals("true", eval(doc, "position() = last()"));
  }

  /** @throws Exception in case of problems */
  @Test
  public void lastInNestedPredicates() throws Exception {
    final Document doc =
        parse("<root><s id='1'><p/><p/></s><s id='2'><p/></s><s id='3'><p/><p/><p/></s></root>");
    assertEquals("s#3", select(doc, "//s[last()]"));
    assertEquals("s#1 s#3", select(doc, "//s[p[last()] and count(p) > 1]"));
    assertEquals("s#2", select(doc, "//s[count(p) = 1][last()]"));
    assertEquals("3", eval(doc, "count(//s[p[last() = 3]]/p)"));
  }
}
