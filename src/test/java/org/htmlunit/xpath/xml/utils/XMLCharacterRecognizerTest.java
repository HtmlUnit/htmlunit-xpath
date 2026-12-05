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
package org.htmlunit.xpath.xml.utils;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Tests for {@link XMLCharacterRecognizer}. */
public class XMLCharacterRecognizerTest {

    /** Only #x20, #x9, #xD and #xA are XML whitespace. */
    @Test
    public void isWhiteSpace() {
        assertTrue(XMLCharacterRecognizer.isWhiteSpace(' '));
        assertTrue(XMLCharacterRecognizer.isWhiteSpace('\t'));
        assertTrue(XMLCharacterRecognizer.isWhiteSpace('\r'));
        assertTrue(XMLCharacterRecognizer.isWhiteSpace('\n'));
        assertFalse(XMLCharacterRecognizer.isWhiteSpace('\u000B'));
        assertFalse(XMLCharacterRecognizer.isWhiteSpace('\f'));
        assertFalse(XMLCharacterRecognizer.isWhiteSpace(' '));
        assertFalse(XMLCharacterRecognizer.isWhiteSpace('a'));

        assertTrue(XMLCharacterRecognizer.isWhiteSpace(" \t\r\n"));
        assertTrue(XMLCharacterRecognizer.isWhiteSpace(""));
        assertFalse(XMLCharacterRecognizer.isWhiteSpace(" a "));
        assertFalse(XMLCharacterRecognizer.isWhiteSpace(new StringBuilder("  ")));
    }
}
