/*
 * Copyright (C) 2009 The Android Open Source Project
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

package libcore.libcore.icu;

import android.platform.test.annotations.DisabledOnRavenwood;

import java.text.BreakIterator;
import java.text.Collator;
import java.util.Arrays;
import java.util.Locale;
import libcore.icu.ICU;
import libcore.test.annotation.NonCts;
import libcore.test.reasons.NonCtsReasons;

@NonCts(bug = 287231726, reason = NonCtsReasons.INTERNAL_APIS)
public class ICUTest extends junit.framework.TestCase {
  public void test_getISOLanguages() throws Exception {
    // Check that corrupting our array doesn't affect other callers.
    assertNotNull(ICU.getISOLanguages()[0]);
    ICU.getISOLanguages()[0] = null;
    assertNotNull(ICU.getISOLanguages()[0]);
  }

  public void test_getISOCountries() throws Exception {
    // Check that corrupting our array doesn't affect other callers.
    assertNotNull(ICU.getISOCountries()[0]);
    ICU.getISOCountries()[0] = null;
    assertNotNull(ICU.getISOCountries()[0]);
  }

  public void test_getAvailableLocales() throws Exception {
    // Check that corrupting our array doesn't affect other callers.
    assertNotNull(ICU.getAvailableLocales()[0]);
    ICU.getAvailableLocales()[0] = null;
    assertNotNull(ICU.getAvailableLocales()[0]);
  }

  public void test_getCurrencyCode() {
    assertEquals("USD", ICU.getCurrencyCode("US"));
    assertEquals("CAD", ICU.getCurrencyCode("CA"));
    assertEquals("HKD", ICU.getCurrencyCode("HK")); // a region

    // Test invalid country codes
    assertNull(ICU.getCurrencyCode("A"));
    assertNull(ICU.getCurrencyCode(null));
    assertNull(ICU.getCurrencyCode(""));
    assertNull(ICU.getCurrencyCode("AA"));  // 2-charcter invalid country code
    assertNull(ICU.getCurrencyCode("USA")); // 3-character country code
    assertNull(ICU.getCurrencyCode("ZZZ"));
    assertNull(ICU.getCurrencyCode("EURO"));
    assertNull(ICU.getCurrencyCode("PREEURO"));
    assertNull(ICU.getCurrencyCode("en_EURO"));
  }

  public void test_getBestDateTimePattern() throws Exception {
    assertEquals("d MMMM", ICU.getBestDateTimePattern("MMMMd", new Locale("ca", "ES")));
    assertEquals("d 'de' MMMM", ICU.getBestDateTimePattern("MMMMd", new Locale("es", "ES")));
    assertEquals("d. MMMM", ICU.getBestDateTimePattern("MMMMd", new Locale("de", "CH")));
    assertEquals("MMMM d", ICU.getBestDateTimePattern("MMMMd", new Locale("en", "US")));
    assertEquals("d LLLL", ICU.getBestDateTimePattern("MMMMd", new Locale("fa", "IR")));
    assertEquals("M月d日", ICU.getBestDateTimePattern("MMMMd", new Locale("ja", "JP")));
  }

  public void test_localeFromString() throws Exception {
    // localeFromString is pretty lenient. Some of these can't be round-tripped
    // through Locale.toString.
    assertEquals(Locale.ENGLISH, ICU.localeFromIcuLocaleId("en"));
    assertEquals(Locale.ENGLISH, ICU.localeFromIcuLocaleId("en_"));
    assertEquals(Locale.ENGLISH, ICU.localeFromIcuLocaleId("en__"));
    assertEquals(Locale.US, ICU.localeFromIcuLocaleId("en_US"));
    assertEquals(Locale.US, ICU.localeFromIcuLocaleId("en_US_"));
    assertEquals(new Locale("", "US", ""), ICU.localeFromIcuLocaleId("_US"));
    assertEquals(new Locale("", "US", ""), ICU.localeFromIcuLocaleId("_US_"));
    assertEquals(new Locale("", "", "POSIX"), ICU.localeFromIcuLocaleId("__POSIX"));
    assertEquals(new Locale("aa", "BB", "CCCCC"), ICU.localeFromIcuLocaleId("aa_BB_CCCCC"));
  }

  public void test_getScript_addLikelySubtags() throws Exception {
    assertEquals("Latn", ICU.getScript(ICU.addLikelySubtags("en_US")));
    assertEquals("Hebr", ICU.getScript(ICU.addLikelySubtags("he")));
    assertEquals("Hebr", ICU.getScript(ICU.addLikelySubtags("he_IL")));
    assertEquals("Hebr", ICU.getScript(ICU.addLikelySubtags("iw")));
    assertEquals("Hebr", ICU.getScript(ICU.addLikelySubtags("iw_IL")));
  }

  public void test_addLikelySubtags() throws Exception {
    assertEquals("Latn", ICU.addLikelySubtags(new Locale("en", "US")).getScript());
    assertEquals("Hebr", ICU.addLikelySubtags(new Locale("he")).getScript());
    assertEquals("Hebr", ICU.addLikelySubtags(new Locale("he", "IL")).getScript());
    assertEquals("Hebr", ICU.addLikelySubtags(new Locale("iw")).getScript());
    assertEquals("Hebr", ICU.addLikelySubtags(new Locale("iw", "IL")).getScript());
  }

  private String best(Locale l, String skeleton) {
    return ICU.getBestDateTimePattern(skeleton, l);
  }

  public void test_getDateFormatOrder() throws Exception {
    // lv and fa use differing orders depending on whether you're using numeric or textual months.
    Locale lv = new Locale("lv");
    assertEquals("[d, M, y]", Arrays.toString(ICU.getDateFormatOrder(best(lv, "yyyy-M-dd"))));
    assertEquals("[y, d, M]", Arrays.toString(ICU.getDateFormatOrder(best(lv, "yyyy-MMM-dd"))));
    assertEquals("[d, M, \u0000]", Arrays.toString(ICU.getDateFormatOrder(best(lv, "MMM-dd"))));
    Locale fa = new Locale("fa");
    assertEquals("[y, M, d]", Arrays.toString(ICU.getDateFormatOrder(best(fa, "yyyy-M-dd"))));
    assertEquals("[d, M, y]", Arrays.toString(ICU.getDateFormatOrder(best(fa, "yyyy-MMM-dd"))));
    assertEquals("[d, M, \u0000]", Arrays.toString(ICU.getDateFormatOrder(best(fa, "MMM-dd"))));

    // English differs on each side of the Atlantic.
    Locale en_US = Locale.US;
    assertEquals("[M, d, y]", Arrays.toString(ICU.getDateFormatOrder(best(en_US, "yyyy-M-dd"))));
    assertEquals("[M, d, y]", Arrays.toString(ICU.getDateFormatOrder(best(en_US, "yyyy-MMM-dd"))));
    assertEquals("[M, d, \u0000]", Arrays.toString(ICU.getDateFormatOrder(best(en_US, "MMM-dd"))));
    Locale en_GB = Locale.UK;
    assertEquals("[d, M, y]", Arrays.toString(ICU.getDateFormatOrder(best(en_GB, "yyyy-M-dd"))));
    assertEquals("[d, M, y]", Arrays.toString(ICU.getDateFormatOrder(best(en_GB, "yyyy-MMM-dd"))));
    assertEquals("[d, M, \u0000]", Arrays.toString(ICU.getDateFormatOrder(best(en_GB, "MMM-dd"))));

    assertEquals("[y, M, d]", Arrays.toString(ICU.getDateFormatOrder("yyyy - 'why' '' 'ddd' MMM-dd")));

    try {
      ICU.getDateFormatOrder("the quick brown fox jumped over the lazy dog");
      fail();
    } catch (IllegalArgumentException expected) {
    }

    try {
      ICU.getDateFormatOrder("'");
      fail();
    } catch (IllegalArgumentException expected) {
    }

    try {
      ICU.getDateFormatOrder("yyyy'");
      fail();
    } catch (IllegalArgumentException expected) {
    }

    try {
      ICU.getDateFormatOrder("yyyy'MMM");
      fail();
    } catch (IllegalArgumentException expected) {
    }
  }

  @DisabledOnRavenwood(reason = "Locale data mismatch: Collator doesn't support kn on host JDK")
  public void testScriptsPassedToIcu() throws Exception {
    Locale sr_Cyrl_BA = Locale.forLanguageTag("sr-Cyrl-BA");
    Locale sr_Cyrl_ME = Locale.forLanguageTag("sr-Cyrl-ME");
    Locale sr_Latn_BA = Locale.forLanguageTag("sr-Latn-BA");
    Locale sr_Latn_ME = Locale.forLanguageTag("sr-Latn-ME");

    assertEquals("sr_BA_#Cyrl", sr_Cyrl_BA.toString());
    assertEquals("Cyrl",        sr_Cyrl_BA.getScript());

    assertEquals("sr_ME_#Cyrl", sr_Cyrl_ME.toString());
    assertEquals("Cyrl",        sr_Cyrl_ME.getScript());

    assertEquals("sr_BA_#Latn", sr_Latn_BA.toString());
    assertEquals("Latn",        sr_Latn_BA.getScript());

    assertEquals("sr_ME_#Latn", sr_Latn_ME.toString());
    assertEquals("Latn",        sr_Latn_ME.getScript());

    assertEquals("српски",              sr_Cyrl_BA.getDisplayLanguage(sr_Cyrl_BA));
    assertEquals("Босна и Херцеговина", sr_Cyrl_BA.getDisplayCountry(sr_Cyrl_BA));
    assertEquals("ћирилица",            sr_Cyrl_BA.getDisplayScript(sr_Cyrl_BA));
    assertEquals("",                    sr_Cyrl_BA.getDisplayVariant(sr_Cyrl_BA));

    assertEquals("српски",    sr_Cyrl_ME.getDisplayLanguage(sr_Cyrl_ME));
    assertEquals("Црна Гора", sr_Cyrl_ME.getDisplayCountry(sr_Cyrl_ME));
    assertEquals("ћирилица",  sr_Cyrl_ME.getDisplayScript(sr_Cyrl_ME));
    assertEquals("",          sr_Cyrl_ME.getDisplayVariant(sr_Cyrl_ME));

    assertEquals("srpski",              sr_Latn_BA.getDisplayLanguage(sr_Latn_BA));
    assertEquals("Bosna i Hercegovina", sr_Latn_BA.getDisplayCountry(sr_Latn_BA));
    assertEquals("latinica",            sr_Latn_BA.getDisplayScript(sr_Latn_BA));
    assertEquals("",                    sr_Latn_BA.getDisplayVariant(sr_Latn_BA));

    assertEquals("srpski",    sr_Latn_ME.getDisplayLanguage(sr_Latn_ME));
    assertEquals("Crna Gora", sr_Latn_ME.getDisplayCountry(sr_Latn_ME));
    assertEquals("latinica",  sr_Latn_ME.getDisplayScript(sr_Latn_ME));
    assertEquals("",          sr_Latn_ME.getDisplayVariant(sr_Latn_ME));

    assertEquals("BIH", sr_Cyrl_BA.getISO3Country());
    assertEquals("srp", sr_Cyrl_BA.getISO3Language());
    assertEquals("MNE", sr_Cyrl_ME.getISO3Country());
    assertEquals("srp", sr_Cyrl_ME.getISO3Language());
    assertEquals("BIH", sr_Latn_BA.getISO3Country());
    assertEquals("srp", sr_Latn_BA.getISO3Language());
    assertEquals("MNE", sr_Latn_ME.getISO3Country());
    assertEquals("srp", sr_Latn_ME.getISO3Language());

    BreakIterator.getCharacterInstance(sr_Cyrl_BA);
    BreakIterator.getCharacterInstance(sr_Cyrl_ME);
    BreakIterator.getCharacterInstance(sr_Latn_BA);
    BreakIterator.getCharacterInstance(sr_Latn_ME);

    BreakIterator.getLineInstance(sr_Cyrl_BA);
    BreakIterator.getLineInstance(sr_Cyrl_ME);
    BreakIterator.getLineInstance(sr_Latn_BA);
    BreakIterator.getLineInstance(sr_Latn_ME);

    BreakIterator.getSentenceInstance(sr_Cyrl_BA);
    BreakIterator.getSentenceInstance(sr_Cyrl_ME);
    BreakIterator.getSentenceInstance(sr_Latn_BA);
    BreakIterator.getSentenceInstance(sr_Latn_ME);

    BreakIterator.getWordInstance(sr_Cyrl_BA);
    BreakIterator.getWordInstance(sr_Cyrl_ME);
    BreakIterator.getWordInstance(sr_Latn_BA);
    BreakIterator.getWordInstance(sr_Latn_ME);

    Collator.getInstance(sr_Cyrl_BA);
    Collator.getInstance(sr_Cyrl_ME);
    Collator.getInstance(sr_Latn_BA);
    Collator.getInstance(sr_Latn_ME);

    Locale l = Locale.forLanguageTag("de-u-co-phonebk-kf-upper-kn");
    assertEquals("de__#u-co-phonebk-kf-upper-kn", l.toString());
    assertEquals("de-u-co-phonebk-kf-upper-kn", l.toLanguageTag());

    Collator c = Collator.getInstance(l);
    assertTrue(c.compare("2", "11") < 0);
    assertTrue(c.compare("11", "ae") < 0);
    assertTrue(c.compare("ae", "Ä") < 0);
    assertTrue(c.compare("Ä", "ä") < 0);
    assertTrue(c.compare("ä", "AF") < 0);
    assertTrue(c.compare("AF", "af") < 0);
  }

  public void testTransformIcuDateTimePattern_forJavaTime() {
    // Example patterns coming from locale my-MM
    assertTransformIcuDateTimePatternForJavaTime("B H:mm", "H:mm");
    assertTransformIcuDateTimePatternForJavaTime("B HH:mm:ss", "HH:mm:ss");
    assertTransformIcuDateTimePatternForJavaTime("dd-MM-yy B HH:mm:ss", "dd-MM-yy HH:mm:ss");
    assertTransformIcuDateTimePatternForJavaTime("y၊ MMM d B HH:mm:ss", "y၊ MMM d HH:mm:ss");

    // Other examples
    assertTransformIcuDateTimePatternForJavaTime("H:mm B", "H:mm");
    assertTransformIcuDateTimePatternForJavaTime("H:mm b", "H:mm");
    assertTransformIcuDateTimePatternForJavaTime("b H:mm", "H:mm");
    assertTransformIcuDateTimePatternForJavaTime("B H:mm:ss, E", "H:mm:ss, E");

    // Examples with 'h' 12-hour format
    assertTransformIcuDateTimePatternForJavaTime("hh:mm a", "hh:mm a");
    assertTransformIcuDateTimePatternForJavaTime("hh:mm a", "hh:mm a");
    assertTransformIcuDateTimePatternForJavaTime("a h:mm:ss, E", "a h:mm:ss, E");
    assertTransformIcuDateTimePatternForJavaTime("dd-MM-yy a", "dd-MM-yy a");

    assertTransformIcuDateTimePatternForJavaTime("#HH:mm", "'#'HH:mm"); // # sign is reserved for future use
    assertTransformIcuDateTimePatternForJavaTime("'#'HH:mm", "'#'HH:mm");
    assertTransformIcuDateTimePatternForJavaTime("#HH:mm:ss 'lon' v", "'#'HH:mm:ss 'lon' v");
    assertTransformIcuDateTimePatternForJavaTime("HH:mm ''", "HH:mm ''");
    assertTransformIcuDateTimePatternForJavaTime("H:mm 'B'", "H:mm 'B'");
    assertTransformIcuDateTimePatternForJavaTime("H:mm 'b'", "H:mm 'b'");
  }

  private static void assertTransformIcuDateTimePatternForJavaTime(String input, String expectedOutput) {
    String pattern = ICU.transformIcuDateTimePattern_forJavaTime(input);
    assertEquals("input:" + input, expectedOutput, pattern);
  }

  public void testTransformIcuDateTimePattern_forJavaText() {
    // Example patterns coming from locale my-MM
    assertTransformIcuDateTimePatternForJavaText("B H:mm", "H:mm");
    assertTransformIcuDateTimePatternForJavaText("B HH:mm:ss", "HH:mm:ss");
    assertTransformIcuDateTimePatternForJavaText("dd-MM-yy B HH:mm:ss", "dd-MM-yy HH:mm:ss");
    assertTransformIcuDateTimePatternForJavaText("y၊ MMM d B HH:mm:ss", "y၊ MMM d HH:mm:ss");

    // Other examples
    assertTransformIcuDateTimePatternForJavaText("H:mm B", "H:mm");
    assertTransformIcuDateTimePatternForJavaText("H:mm b", "H:mm");
    assertTransformIcuDateTimePatternForJavaText("b H:mm", "H:mm");
    assertTransformIcuDateTimePatternForJavaText("B H:mm:ss, E", "H:mm:ss, E");

    // Examples with 'h' 12-hour format
    assertTransformIcuDateTimePatternForJavaText("hh:mm a", "hh:mm a");
    assertTransformIcuDateTimePatternForJavaText("hh:mm a", "hh:mm a");
    assertTransformIcuDateTimePatternForJavaText("a h:mm:ss, E", "a h:mm:ss, E");
    assertTransformIcuDateTimePatternForJavaText("dd-MM-yy a", "dd-MM-yy a");

    assertTransformIcuDateTimePatternForJavaText("#HH:mm", "#HH:mm");
    assertTransformIcuDateTimePatternForJavaText("'#'HH:mm", "'#'HH:mm");
    assertTransformIcuDateTimePatternForJavaText("#HH:mm:ss 'lon' v", "#HH:mm:ss 'lon' v");
    assertTransformIcuDateTimePatternForJavaText("HH:mm ''", "HH:mm ''");
    assertTransformIcuDateTimePatternForJavaText("H:mm 'B'", "H:mm 'B'");
    assertTransformIcuDateTimePatternForJavaText("H:mm 'b'", "H:mm 'b'");
  }

  private static void assertTransformIcuDateTimePatternForJavaText(String input, String expectedOutput) {
    String pattern = ICU.transformIcuDateTimePattern_forJavaText(input);
    assertEquals("input:" + input, expectedOutput, pattern);
  }

  public void testSetDefault() {
      String current = ICU.getDefaultLocale();

      try {
        assertGetDefault("", "");
        assertGetDefault("und", "");
        assertGetDefault("en-US", "en_US");
        assertGetDefault("uz-CYRL-UZ", "uz_Cyrl_UZ");
        assertGetDefault("ca-ES-PREEURO", "ca_ES_PREEURO");
        assertGetDefault("es-ES-PREEURO-u-ca-japanese", "es_ES_PREEURO@calendar=japanese");
        assertGetDefault("es-ES-PREEURO-u-ca-Japanese", "es_ES_PREEURO@calendar=japanese");
      } finally {
          ICU.setDefaultLocale(current);
      }
  }

  private static void assertGetDefault(String inputLangaugeTag, String expectedLanguageTag) {
    ICU.setDefaultLocale(inputLangaugeTag);
    assertEquals(expectedLanguageTag, ICU.getDefaultLocale());
  }

}
