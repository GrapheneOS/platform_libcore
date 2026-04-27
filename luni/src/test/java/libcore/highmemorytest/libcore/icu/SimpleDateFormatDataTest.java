/*
 * Copyright (C) 2012 The Android Open Source Project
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

package libcore.highmemorytest.libcore.icu;

import static org.junit.Assert.assertNotEquals;

import java.text.DateFormat;

import libcore.icu.SimpleDateFormatData;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import java.util.Locale;

@RunWith(JUnit4.class)
public class SimpleDateFormatDataTest {

    @Test
    public void testLongDateTimeFormat() {
        for (Locale locale : Locale.getAvailableLocales()) {
            SimpleDateFormatData d = SimpleDateFormatData.getInstance(locale);
            String message = "Failed for locale: " + locale;

            assertNotEquals(message, 0, d.getDateFormat(DateFormat.FULL).length());
            assertNotEquals(message, 0, d.getDateFormat(DateFormat.LONG).length());
            assertNotEquals(message, 0, d.getDateFormat(DateFormat.MEDIUM).length());
            assertNotEquals(message, 0, d.getDateFormat(DateFormat.SHORT).length());

            assertNotEquals(message, 0, d.getTimeFormat(DateFormat.FULL).length());
            assertNotEquals(message, 0, d.getTimeFormat(DateFormat.LONG).length());
            assertNotEquals(message, 0, d.getTimeFormat(DateFormat.MEDIUM).length());
            assertNotEquals(message, 0, d.getTimeFormat(DateFormat.SHORT).length());
        }
    }
}
