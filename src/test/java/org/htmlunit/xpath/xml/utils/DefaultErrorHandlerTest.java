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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import javax.xml.transform.TransformerException;

import org.junit.jupiter.api.Test;

/** Tests for {@link DefaultErrorHandler}. */
public class DefaultErrorHandlerTest {

    /** @throws Exception in case of problems */
    @Test
    public void throwingHandler() throws Exception {
        final DefaultErrorHandler handler = new DefaultErrorHandler();
        final TransformerException ex = new TransformerException("boom");
        assertSame(ex, assertThrows(TransformerException.class, () -> handler.error(ex)));
        assertSame(ex, assertThrows(TransformerException.class, () -> handler.fatalError(ex)));
    }

    /** @throws Exception in case of problems */
    @Test
    public void reportingHandler() throws Exception {
        final PrintStream saved = System.err;
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            System.setErr(new PrintStream(out, true, StandardCharsets.UTF_8));
            final DefaultErrorHandler handler = new DefaultErrorHandler(false);
            handler.warning(new TransformerException("w"));
            handler.error(new TransformerException("e"));
            handler.fatalError(new TransformerException("f"));
            new DefaultErrorHandler().warning(new TransformerException("w2"));
        }
        finally {
            System.setErr(saved);
        }
        assertEquals("w\ne\nf\nw2\n", out.toString(StandardCharsets.UTF_8).replace("\r", ""));
    }
}
