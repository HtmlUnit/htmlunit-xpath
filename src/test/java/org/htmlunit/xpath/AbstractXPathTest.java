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

import java.nio.charset.StandardCharsets;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Assertions;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/** Parent for our tests */
public abstract class AbstractXPathTest {

  public <T> List<T> getByXpath(final String xml, final String xPath) throws Exception {
    final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
    final DocumentBuilder builder = factory.newDocumentBuilder();
    final Document doc = builder.parse(IOUtils.toInputStream(xml, StandardCharsets.UTF_8));

    return XPathHelper.getByXPath(doc, xPath, null, false);
  }

  public <T> List<T> getByXpath(final String xPath) throws Exception {
    return getByXpath("<root></root>", xPath);
  }

  public void assertGetByXpathException(
      final String xml, final String xPath, final String exMsg, final String exCauseMsg)
      throws Exception {
    final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
    final DocumentBuilder builder = factory.newDocumentBuilder();
    final Document doc = builder.parse(IOUtils.toInputStream(xml, StandardCharsets.UTF_8));

    final Exception exception =
        Assertions.assertThrows(
            RuntimeException.class, () -> XPathHelper.getByXPath(doc, xPath, null, false));
    Assertions.assertEquals(exMsg, exception.getMessage());
    Assertions.assertEquals(exCauseMsg, exception.getCause().getMessage());
  }

  public void assertGetByXpathException(
      final String xPath, final String exMsg, final String exCauseMsg) throws Exception {
    assertGetByXpathException("<root></root>", xPath, exMsg, exCauseMsg);
  }

  /**
   * Parses the given xml into a namespace aware DOM document.
   *
   * @param xml the xml source
   * @return the document
   * @throws Exception in case of problems
   */
  public static Document parse(final String xml) throws Exception {
    final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
    factory.setNamespaceAware(true);
    return factory.newDocumentBuilder().parse(IOUtils.toInputStream(xml, StandardCharsets.UTF_8));
  }

  /**
   * Evaluates the expression with {@link XPathAPI} and returns the string value of the result.
   *
   * @param context the context node
   * @param xPath the expression
   * @return the string value of the result
   * @throws Exception in case of problems
   */
  public static String eval(final Node context, final String xPath) throws Exception {
    return XPathAPI.eval(context, xPath).str();
  }

  /**
   * Evaluates the node-set expression with {@link XPathAPI} and renders the selected nodes
   * in result order, separated by a blank. Elements render as their name, followed by
   * '#' and the value of the 'id' attribute if there is one; attributes as '@name';
   * text nodes as 'text(value)'; comments as 'comment(value)'; processing instructions
   * as 'pi(target)'; the document node as '/'.
   *
   * @param context the context node
   * @param xPath the expression
   * @return the rendered node list
   * @throws Exception in case of problems
   */
  public static String select(final Node context, final String xPath) throws Exception {
    final NodeList nodes = XPathAPI.selectNodeList(context, xPath);
    final StringBuilder result = new StringBuilder();
    for (int i = 0; i < nodes.getLength(); i++) {
      if (i > 0) {
        result.append(' ');
      }
      result.append(render(nodes.item(i)));
    }
    return result.toString();
  }

  private static String render(final Node node) {
    switch (node.getNodeType()) {
      case Node.ELEMENT_NODE:
        final String id = ((Element) node).getAttribute("id");
        return id.isEmpty() ? node.getNodeName() : node.getNodeName() + "#" + id;
      case Node.ATTRIBUTE_NODE:
        return "@" + ((Attr) node).getName();
      case Node.TEXT_NODE:
      case Node.CDATA_SECTION_NODE:
        return "text(" + node.getNodeValue() + ")";
      case Node.COMMENT_NODE:
        return "comment(" + node.getNodeValue() + ")";
      case Node.PROCESSING_INSTRUCTION_NODE:
        return "pi(" + node.getNodeName() + ")";
      case Node.DOCUMENT_NODE:
        return "/";
      default:
        return node.getNodeName();
    }
  }
}
