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
import org.htmlunit.xpath.objects.XNumber;
import org.htmlunit.xpath.objects.XObject;

/** Execute the round() function. */
public class FuncRound extends FunctionOneArg {

  /** {@inheritDoc} */
  @Override
  public XObject execute(final XPathContext xctxt) throws javax.xml.transform.TransformerException {
    return new XNumber(round(m_arg0.execute(xctxt).num()));
  }

  /**
   * Rounds a number like the XPath round() function of the browsers: floor(val + 0.5),
   * computed in double precision. NaN, infinities and zeros (including -0) are returned
   * unchanged; values in [-0.5, 0) round to -0.
   *
   * <p>Like in the browsers, the addition is not exact for some values, e.g.
   * round(0.49999999999999994) is 1 and round(4503599627370497) is 4503599627370498.
   *
   * @param val the value to round
   * @return the rounded value
   */
  public static double round(final double val) {
    if (Double.isNaN(val) || Double.isInfinite(val) || val == 0.0) {
      return val;
    }
    if (val >= -0.5 && val < 0) {
      return -0.0;
    }
    return Math.floor(val + 0.5);
  }
}
