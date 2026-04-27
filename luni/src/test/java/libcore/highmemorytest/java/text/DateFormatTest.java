/*
 * Copyright (C) 2016 The Android Open Source Project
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

package libcore.highmemorytest.java.text;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import androidx.test.filters.LargeTest;

import org.junit.Test;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Tests {@link DateFormat} but runs in a separate java package because loading data in all locales
 * creates a lot of garbage / permanent heap growth in ICU4J and causes gcstress test failing
 * in ART test environment. See http://b/161420453. No known users/apps load all locale data like
 * this test.
 */
@LargeTest
public class DateFormatTest {

    // 1 January 2022 00:00:00 GMT+00:00
    private static final Date TEST_DATE = new Date(1640995200000L);

    /**
     * Test {@link DateFormat#format(Date)} does not crash on available locales.
     */
    @Test
    public void test_format_allLocales() {
        for (Locale locale : Locale.getAvailableLocales()) {
            for (int formatStyle = DateFormat.FULL; formatStyle <= DateFormat.SHORT;
                    formatStyle++) {
                try {
                    String msg = "locale: " + locale
                            + " style: " + formatStyle;

                    DateFormat dfDate = DateFormat.getDateInstance(formatStyle, locale);
                    assertNonEmpty(
                            "Date instance format failed for " + msg,
                            dfDate.format(TEST_DATE));

                    DateFormat dfTime = DateFormat.getTimeInstance(formatStyle, locale);
                    assertNonEmpty(
                            "Time instance format failed for " + msg,
                            dfTime.format(TEST_DATE));

                    DateFormat dfDateTime = DateFormat.getDateTimeInstance(
                            formatStyle, formatStyle, locale);
                    assertNonEmpty(
                            "DateTime instance format failed for " + msg,
                            dfDateTime.format(TEST_DATE));
                } catch (RuntimeException cause) {
                    throw new RuntimeException("locale:" + locale +
                            " formatStyle:" + formatStyle, cause);
                }
            }
        }
    }

    /**
     * Test {@link SimpleDateFormat#toPattern()} contains only supported symbols.
     */
    @Test
    public void test_toPattern_allLocales() {
        for (Locale locale : Locale.getAvailableLocales()) {
            for (int formatStyle = DateFormat.FULL; formatStyle <= DateFormat.SHORT;
                    formatStyle++) {
                try {
                    DateFormat dfDate = DateFormat.getDateInstance(formatStyle, locale);
                    assertSupportedSymbols(dfDate, locale);

                    DateFormat dfTime = DateFormat.getTimeInstance(formatStyle, locale);
                    assertSupportedSymbols(dfTime, locale);

                    DateFormat dfDateTime = DateFormat.getDateTimeInstance(
                            formatStyle, formatStyle, locale);
                    assertSupportedSymbols(dfDateTime, locale);
                } catch (RuntimeException cause) {
                    throw new RuntimeException("locale:" + locale +
                            " formatStyle:" + formatStyle, cause);
                }
            }
        }
    }

    private static final Set<Character> SUPPORTED_SYMBOLS = "GyYMLwWDdFEuaHkKhmsSzZXLc".chars()
            .mapToObj(c -> (char)c)
            .collect(Collectors.toSet());

    private static void assertSupportedSymbols(DateFormat dateFormat, Locale locale) {
        SimpleDateFormat simpleDateFormat = (SimpleDateFormat) dateFormat;
        String pattern = simpleDateFormat.toPattern();
        // The string in the quotation is not interpreted.
        boolean inQuotation = false;
        for (int i = 0; i < pattern.length(); i++) {
            char curr = pattern.charAt(i);
            if (curr == '\'') {
                inQuotation = !inQuotation;
                continue;
            }
            if (inQuotation) {
                continue;
            }

            if ((curr >= 'a' && curr <= 'z') || (curr >= 'A' && curr <= 'Z')) { // ASCII alphabets
                assertTrue("Locale:" + locale + " Pattern:" + pattern + " has unsupported symbol "
                                + curr, SUPPORTED_SYMBOLS.contains(curr));
            }
        }
    }

    private static void assertNonEmpty(String message, String s) {
        assertNotNull(message, s);
        assertTrue(message, s.length() > 0);
    }
}
