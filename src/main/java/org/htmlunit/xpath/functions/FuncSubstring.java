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

import org.htmlunit.xpath.XPathContext;
import org.htmlunit.xpath.objects.XObject;
import org.htmlunit.xpath.objects.XString;
import org.htmlunit.xpath.res.XPATHErrorResources;
import org.htmlunit.xpath.res.XPATHMessages;

/** Execute the Substring() function. */
public class FuncSubstring extends Function3Args {

  /** {@inheritDoc} */
  @Override
  public XObject execute(final XPathContext xctxt) throws javax.xml.transform.TransformerException {
    final XString s1 = m_arg0.execute(xctxt).xstr();
    final double start = FuncRound.round(m_arg1.execute(xctxt).num());

    final int lenOfS1 = s1.length();
    if (lenOfS1 == 0) {
      return XString.EMPTYSTRING;
    }

    // XPath 1.0: the characters at (1-based) positions p with
    // round(start) <= p < round(start) + round(length); all comparisons with NaN are false
    final double end;
    if (null == arg2_) {
      end = Double.POSITIVE_INFINITY;
    }
    else {
      end = start + FuncRound.round(arg2_.num(xctxt));
    }
    if (Double.isNaN(start) || Double.isNaN(end)) {
      return XString.EMPTYSTRING;
    }

    final int startIndex = (start <= 1) ? 0 : (int) Math.min(start - 1, lenOfS1);
    final int endIndex = (end <= 1) ? 0 : (int) Math.min(end - 1, lenOfS1);
    if (endIndex <= startIndex) {
      return XString.EMPTYSTRING;
    }
    return s1.substring(startIndex, endIndex);
  }

  /** {@inheritDoc} */
  @Override
  public void checkNumberArgs(final int argNum) throws WrongNumberArgsException {
    if (argNum < 2) {
        reportWrongNumberArgs();
    }
  }

  /** {@inheritDoc} */
  @Override
  protected void reportWrongNumberArgs() throws WrongNumberArgsException {
    throw new WrongNumberArgsException(
        XPATHMessages.createXPATHMessage(XPATHErrorResources.ER_TWO_OR_THREE, null));
  }
}
