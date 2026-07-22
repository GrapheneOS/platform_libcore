/*
 * Copyright (C) 2026 The Android Open Source Project
 * Copyright (c) 2024, 2025, Oracle and/or its affiliates. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.  Oracle designates this
 * particular file as subject to the "Classpath" exception as provided
 * by Oracle in the LICENSE file that accompanied this code.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 */
package javax.crypto.spec;
@android.annotation.FlaggedApi(com.android.libcore.Flags.FLAG_OPENJDK_25_V3_APIS)
@SuppressWarnings({"unchecked", "deprecation", "all"})
public interface HKDFParameterSpec extends java.security.spec.AlgorithmParameterSpec {
public static javax.crypto.spec.HKDFParameterSpec.Expand expandOnly(javax.crypto.SecretKey prk, byte[] info, int length) { throw new RuntimeException("Stub!"); }
public static javax.crypto.spec.HKDFParameterSpec.Builder ofExtract() { throw new RuntimeException("Stub!"); }
@android.annotation.FlaggedApi(com.android.libcore.Flags.FLAG_OPENJDK_25_V3_APIS)
public static final class Builder {
Builder() { throw new RuntimeException("Stub!"); }
public javax.crypto.spec.HKDFParameterSpec.Builder addIKM(byte[] ikm) { throw new RuntimeException("Stub!"); }
public javax.crypto.spec.HKDFParameterSpec.Builder addIKM(javax.crypto.SecretKey ikm) { throw new RuntimeException("Stub!"); }
public javax.crypto.spec.HKDFParameterSpec.Builder addSalt(byte[] salt) { throw new RuntimeException("Stub!"); }
public javax.crypto.spec.HKDFParameterSpec.Builder addSalt(javax.crypto.SecretKey salt) { throw new RuntimeException("Stub!"); }
public javax.crypto.spec.HKDFParameterSpec.Extract extractOnly() { throw new RuntimeException("Stub!"); }
public javax.crypto.spec.HKDFParameterSpec.ExtractThenExpand thenExpand(byte[] info, int length) { throw new RuntimeException("Stub!"); }
}
@android.annotation.FlaggedApi(com.android.libcore.Flags.FLAG_OPENJDK_25_V3_APIS)
public static final class Expand implements javax.crypto.spec.HKDFParameterSpec {
Expand() { throw new RuntimeException("Stub!"); }
public byte[] info() { throw new RuntimeException("Stub!"); }
public int length() { throw new RuntimeException("Stub!"); }
public javax.crypto.SecretKey prk() { throw new RuntimeException("Stub!"); }
}
@android.annotation.FlaggedApi(com.android.libcore.Flags.FLAG_OPENJDK_25_V3_APIS)
public static final class Extract implements javax.crypto.spec.HKDFParameterSpec {
Extract() { throw new RuntimeException("Stub!"); }
public java.util.List<javax.crypto.SecretKey> ikms() { throw new RuntimeException("Stub!"); }
public java.util.List<javax.crypto.SecretKey> salts() { throw new RuntimeException("Stub!"); }
}
@android.annotation.FlaggedApi(com.android.libcore.Flags.FLAG_OPENJDK_25_V3_APIS)
public static final class ExtractThenExpand implements javax.crypto.spec.HKDFParameterSpec {
ExtractThenExpand() { throw new RuntimeException("Stub!"); }
public java.util.List<javax.crypto.SecretKey> ikms() { throw new RuntimeException("Stub!"); }
public byte[] info() { throw new RuntimeException("Stub!"); }
public int length() { throw new RuntimeException("Stub!"); }
public java.util.List<javax.crypto.SecretKey> salts() { throw new RuntimeException("Stub!"); }
}
}
