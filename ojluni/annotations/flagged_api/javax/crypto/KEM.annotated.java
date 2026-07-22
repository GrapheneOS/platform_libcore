/*
 * Copyright (c) 2023, 2024, Oracle and/or its affiliates. All rights reserved.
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
package javax.crypto;
@android.annotation.FlaggedApi(com.android.libcore.Flags.FLAG_OPENJDK_25_V3_APIS)
@SuppressWarnings({"unchecked", "deprecation", "all"})
public final class KEM {
KEM() { throw new RuntimeException("Stub!"); }
public java.lang.String getAlgorithm() { throw new RuntimeException("Stub!"); }
public static javax.crypto.KEM getInstance(java.lang.String algorithm) throws java.security.NoSuchAlgorithmException { throw new RuntimeException("Stub!"); }
public static javax.crypto.KEM getInstance(java.lang.String algorithm, java.lang.String provider) throws java.security.NoSuchAlgorithmException, java.security.NoSuchProviderException { throw new RuntimeException("Stub!"); }
public static javax.crypto.KEM getInstance(java.lang.String algorithm, java.security.Provider provider) throws java.security.NoSuchAlgorithmException { throw new RuntimeException("Stub!"); }
public javax.crypto.KEM.Decapsulator newDecapsulator(java.security.PrivateKey privateKey) throws java.security.InvalidKeyException { throw new RuntimeException("Stub!"); }
public javax.crypto.KEM.Decapsulator newDecapsulator(java.security.PrivateKey privateKey, java.security.spec.AlgorithmParameterSpec spec) throws java.security.InvalidAlgorithmParameterException, java.security.InvalidKeyException { throw new RuntimeException("Stub!"); }
public javax.crypto.KEM.Encapsulator newEncapsulator(java.security.PublicKey publicKey) throws java.security.InvalidKeyException { throw new RuntimeException("Stub!"); }
public javax.crypto.KEM.Encapsulator newEncapsulator(java.security.PublicKey publicKey, java.security.SecureRandom secureRandom) throws java.security.InvalidKeyException { throw new RuntimeException("Stub!"); }
public javax.crypto.KEM.Encapsulator newEncapsulator(java.security.PublicKey publicKey, java.security.spec.AlgorithmParameterSpec spec, java.security.SecureRandom secureRandom) throws java.security.InvalidAlgorithmParameterException, java.security.InvalidKeyException { throw new RuntimeException("Stub!"); }
@android.annotation.FlaggedApi(com.android.libcore.Flags.FLAG_OPENJDK_25_V3_APIS)
public static final class Decapsulator {
Decapsulator() { throw new RuntimeException("Stub!"); }
public javax.crypto.SecretKey decapsulate(byte[] encapsulation) throws javax.crypto.DecapsulateException { throw new RuntimeException("Stub!"); }
public javax.crypto.SecretKey decapsulate(byte[] encapsulation, int from, int to, java.lang.String algorithm) throws javax.crypto.DecapsulateException { throw new RuntimeException("Stub!"); }
public int encapsulationSize() { throw new RuntimeException("Stub!"); }
public java.lang.String providerName() { throw new RuntimeException("Stub!"); }
public int secretSize() { throw new RuntimeException("Stub!"); }
}
@android.annotation.FlaggedApi(com.android.libcore.Flags.FLAG_OPENJDK_25_V3_APIS)
public static final class Encapsulated {
public Encapsulated(javax.crypto.SecretKey key, byte[] encapsulation, byte[] params) { throw new RuntimeException("Stub!"); }
public byte[] encapsulation() { throw new RuntimeException("Stub!"); }
public javax.crypto.SecretKey key() { throw new RuntimeException("Stub!"); }
public byte[] params() { throw new RuntimeException("Stub!"); }
}
@android.annotation.FlaggedApi(com.android.libcore.Flags.FLAG_OPENJDK_25_V3_APIS)
public static final class Encapsulator {
Encapsulator() { throw new RuntimeException("Stub!"); }
public javax.crypto.KEM.Encapsulated encapsulate() { throw new RuntimeException("Stub!"); }
public javax.crypto.KEM.Encapsulated encapsulate(int from, int to, java.lang.String algorithm) { throw new RuntimeException("Stub!"); }
public int encapsulationSize() { throw new RuntimeException("Stub!"); }
public java.lang.String providerName() { throw new RuntimeException("Stub!"); }
public int secretSize() { throw new RuntimeException("Stub!"); }
}
}
