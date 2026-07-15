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

package libcore.internal;

/**
 * Proof of concept / fake code whose only purpose is to demonstrate that Java 25
 * language features are supported in libcore.
 */
public class Java25LanguageFeatures {

    public record Point(int x, int y) {}
    public record Box(Object content) {}
    public record Pair(Object first, Object second) {}

    public static int getNumberAndUnnamedVariable(Object obj) {
        // Language feature (Java 25): JEP-456 - Unnamed Variables & Patterns
        try {
            int _ = Integer.parseInt("not a number");
        } catch (NumberFormatException _) {
            // Unnamed exception variable
        }

        return switch (obj) {
            case null -> -1;
            case Point(int x, _) -> x;
            case Box(Point(_, int y)) -> y;
            case Pair(Integer _, String _) -> 100;
            case Integer _ -> 42;
            case String _ -> 10;
            default -> 0;
        };
    }

    public static class SuperClass {
        public final int val;
        public SuperClass(int val) {
            this.val = val;
        }
    }

    public static class SubClass extends SuperClass {
        // Language feature (Java 25): JEP-513 - Flexible Constructor Bodies
        public SubClass(int x) {
            int y = x * 2;
            super(y);
        }
    }
}
