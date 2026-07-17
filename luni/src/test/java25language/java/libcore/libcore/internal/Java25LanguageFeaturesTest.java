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

package libcore.libcore.internal;

import static org.junit.Assert.assertEquals;

import libcore.internal.Java25LanguageFeatures;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class Java25LanguageFeaturesTest {

    @Test
    public void testUnnamedVariablesAndPatterns() {
        assertEquals(-1, Java25LanguageFeatures.getNumberAndUnnamedVariable(null));
        assertEquals(15, Java25LanguageFeatures.getNumberAndUnnamedVariable(
                new Java25LanguageFeatures.Point(15, 20)));
        assertEquals(99, Java25LanguageFeatures.getNumberAndUnnamedVariable(
                new Java25LanguageFeatures.Box(new Java25LanguageFeatures.Point(1, 99))));
        assertEquals(100, Java25LanguageFeatures.getNumberAndUnnamedVariable(
                new Java25LanguageFeatures.Pair(1, "hello")));
        assertEquals(42, Java25LanguageFeatures.getNumberAndUnnamedVariable(Integer.valueOf(7)));
        assertEquals(10, Java25LanguageFeatures.getNumberAndUnnamedVariable("test"));
        assertEquals(0, Java25LanguageFeatures.getNumberAndUnnamedVariable(Double.valueOf(3.14)));
    }

    @Test
    public void testFlexibleConstructorBodies() {
        Java25LanguageFeatures.SubClass sub = new Java25LanguageFeatures.SubClass(5);
        assertEquals(10, sub.val);
    }
}
