/*
 * Copyright (C) 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package libcore.java.nio.charset;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class StandardCharsetsTest {

    private static final String ASCII_TEXT = "AB";
    private static final byte[] ASCII_BE_BYTES = new byte[] { 0, 0, 0, 0x41, 0, 0, 0, 0x42 };
    private static final byte[] ASCII_LE_BYTES = new byte[] { 0x41, 0, 0, 0, 0x42, 0, 0, 0 };
    private static final byte[] ASCII_UTF32_BOM_BE_BYTES = new byte[] {
        0, 0, (byte) 0xFE, (byte) 0xFF, 0, 0, 0, 0x41, 0, 0, 0, 0x42
    };
    private static final byte[] ASCII_UTF32_BOM_LE_BYTES = new byte[] {
        (byte) 0xFF, (byte) 0xFE, 0, 0, 0x41, 0, 0, 0, 0x42, 0, 0, 0
    };

    // Supplementary character U+10000 (Linear B Syllable B008 A),
    // represented in UTF-16 as surrogate pair \uD800\uDC00
    private static final String SUPPL_TEXT = "\uD800\uDC00";
    private static final byte[] SUPPL_BE_BYTES = new byte[] { 0x00, 0x01, 0x00, 0x00 };
    private static final byte[] SUPPL_LE_BYTES = new byte[] { 0x00, 0x00, 0x01, 0x00 };

    // Emoji supplementary character U+1F600 (Grinning Face 😀),
    // represented in UTF-16 as surrogate pair \uD83D\uDE00
    private static final String EMOJI_TEXT = "\uD83D\uDE00";
    // 0xF6 in byte is -10 (246 - 256)
    private static final byte[] EMOJI_BE_BYTES = new byte[] { 0x00, 0x01, (byte) 0xF6, 0x00 };
    private static final byte[] EMOJI_LE_BYTES = new byte[] { 0x00, (byte) 0xF6, 0x01, 0x00 };

    @Test
    public void test_UTF_32BE_hardcodedBytes() {
        assertNotNull(StandardCharsets.UTF_32BE);
        assertEquals("UTF-32BE", StandardCharsets.UTF_32BE.name());

        // Test ASCII encoding and decoding against hardcoded BE bytes
        assertArrayEquals(ASCII_BE_BYTES, ASCII_TEXT.getBytes(StandardCharsets.UTF_32BE));
        assertEquals(ASCII_TEXT, new String(ASCII_BE_BYTES, StandardCharsets.UTF_32BE));

        // Test supplementary character U+10000
        assertArrayEquals(SUPPL_BE_BYTES, SUPPL_TEXT.getBytes(StandardCharsets.UTF_32BE));
        assertEquals(SUPPL_TEXT, new String(SUPPL_BE_BYTES, StandardCharsets.UTF_32BE));

        // Test emoji character U+1F600
        assertArrayEquals(EMOJI_BE_BYTES, EMOJI_TEXT.getBytes(StandardCharsets.UTF_32BE));
        assertEquals(EMOJI_TEXT, new String(EMOJI_BE_BYTES, StandardCharsets.UTF_32BE));
    }

    @Test
    public void test_UTF_32LE_hardcodedBytes() {
        assertNotNull(StandardCharsets.UTF_32LE);
        assertEquals("UTF-32LE", StandardCharsets.UTF_32LE.name());

        // Test ASCII encoding and decoding against hardcoded LE bytes
        assertArrayEquals(ASCII_LE_BYTES, ASCII_TEXT.getBytes(StandardCharsets.UTF_32LE));
        assertEquals(ASCII_TEXT, new String(ASCII_LE_BYTES, StandardCharsets.UTF_32LE));

        // Test supplementary character U+10000
        assertArrayEquals(SUPPL_LE_BYTES, SUPPL_TEXT.getBytes(StandardCharsets.UTF_32LE));
        assertEquals(SUPPL_TEXT, new String(SUPPL_LE_BYTES, StandardCharsets.UTF_32LE));

        // Test emoji character U+1F600
        assertArrayEquals(EMOJI_LE_BYTES, EMOJI_TEXT.getBytes(StandardCharsets.UTF_32LE));
        assertEquals(EMOJI_TEXT, new String(EMOJI_LE_BYTES, StandardCharsets.UTF_32LE));
    }

    @Test
    public void test_UTF_32_hardcodedBytes() {
        assertNotNull(StandardCharsets.UTF_32);
        assertEquals("UTF-32", StandardCharsets.UTF_32.name());

        // Encoding with UTF-32 produces a BOM prefixed byte sequence
        // (LE BOM on little-endian platforms, BE on big-endian platforms).
        byte[] encoded = ASCII_TEXT.getBytes(StandardCharsets.UTF_32);
        assertEquals(ASCII_TEXT, new String(encoded, StandardCharsets.UTF_32));
        boolean matchesLe = Arrays.equals(ASCII_UTF32_BOM_LE_BYTES, encoded);
        boolean matchesBe = Arrays.equals(ASCII_UTF32_BOM_BE_BYTES, encoded);
        assertTrue("Encoded bytes must match either LE BOM or BE BOM sequence",
                matchesLe || matchesBe);

        // Decoding should recognize BE BOM and decode correctly
        assertEquals(ASCII_TEXT, new String(ASCII_UTF32_BOM_BE_BYTES, StandardCharsets.UTF_32));

        // Decoding should recognize LE BOM (0xFF, 0xFE, 0x00, 0x00) and decode LE bytes correctly
        assertEquals(ASCII_TEXT, new String(ASCII_UTF32_BOM_LE_BYTES, StandardCharsets.UTF_32));

        // Decoding without BOM should default to Big-Endian
        assertEquals(ASCII_TEXT, new String(ASCII_BE_BYTES, StandardCharsets.UTF_32));
        assertEquals(SUPPL_TEXT, new String(SUPPL_BE_BYTES, StandardCharsets.UTF_32));
    }
}
