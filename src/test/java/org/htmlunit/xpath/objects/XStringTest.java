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
package org.htmlunit.xpath.objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

/** Unit tests for {@link XString}. */
public class XStringTest {

    /** Java equality has to be consistent with hashCode(). */
    @Test
    public void equalsAndHashCode() {
        final XString a = new XString("abc");
        final XString b = new XString(new String("abc"));
        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, new XString("abd"));
        assertNotEquals(a, null);

        final Set<XString> set = new HashSet<>();
        set.add(a);
        assertTrue(set.contains(b));

        assertEquals(new XString(null), XString.EMPTYSTRING);
        assertEquals(new XString(null).hashCode(), XString.EMPTYSTRING.hashCode());
    }

    /** equals(Object) is Java equality: other types are never equal, in both directions. */
    @Test
    public void equalsObjectIsSymmetric() {
        final XString one = new XString("1");
        final Object number = new XNumber(1);
        final Object string = "1";
        final Object bool = XBoolean.S_TRUE;
        assertFalse(one.equals(number));
        assertFalse(number.equals(one));
        assertFalse(one.equals(string));
        assertFalse(one.equals(bool));
    }

    /** XPath comparison semantics are still provided by equals(XObject). */
    @Test
    public void xpathEquality() {
        final XString one = new XString("1");
        assertTrue(one.equals((XObject) new XNumber(1)));
        assertTrue(one.equals((XObject) new XString("1")));
        assertTrue(one.equals((XObject) XBoolean.S_TRUE));
        assertTrue(new XString("").equals((XObject) XBoolean.S_FALSE));
        assertFalse(new XString("1.0").equals((XObject) new XString("1")));
        assertTrue(new XString("1.0").equals((XObject) new XNumber(1)));
        assertTrue(one.equals("1"));
        assertTrue(one.equals(new XString("1")));
    }

    /** Conversion to number, see XPath 1.0 number(). */
    @Test
    public void toDouble() {
        assertEquals(12.5, new XString(" 12.5\n").toDouble());
        assertEquals(-0.5, new XString("-.5").toDouble());
        assertEquals(-0.0, new XString("-0").toDouble());
        assertTrue(Double.isNaN(new XString("\u000B1").toDouble()));
        assertTrue(Double.isNaN(new XString("1 ").toDouble()));
        assertTrue(Double.isNaN(new XString("1e5").toDouble()));
        assertTrue(Double.isNaN(new XString("").toDouble()));
        assertTrue(Double.isNaN(new XString(null).toDouble()));
        assertEquals(new XString("42").toDouble(), new XString("42").num());
    }

    /** normalize-space() helper. */
    @Test
    public void fixWhiteSpace() {
        assertEquals("a b c", new XString("  a \t\n b\r\rc  ").fixWhiteSpace().str());
        assertEquals("", new XString(" \t ").fixWhiteSpace().str());
        final XString unchanged = new XString("a b");
        assertSame(unchanged, unchanged.fixWhiteSpace());
        // non-breaking space is no XML whitespace
        assertEquals("a b", new XString(" a b ").fixWhiteSpace().str());
    }

    /** String helpers. */
    @Test
    public void stringHelpers() {
        final XString s = new XString("hello");
        assertEquals(5, s.length());
        assertEquals('e', s.charAt(1));
        assertTrue(s.startsWith(new XString("he")));
        assertTrue(s.startsWith(new XString("ll"), 2));
        assertFalse(s.startsWith(new XString("ll"), 4));
        assertFalse(s.startsWith(new XString("h"), -1));
        assertEquals(2, s.indexOf(new XString("ll")));
        assertEquals("llo", s.substring(2).str());
        assertEquals("el", s.substring(1, 3).str());
        assertTrue(s.bool());
        assertFalse(XString.EMPTYSTRING.bool());
        assertSame(s, s.xstr());
        assertEquals(XObject.CLASS_STRING, s.getType());
        assertEquals("#STRING", s.getTypeString());
    }
}
