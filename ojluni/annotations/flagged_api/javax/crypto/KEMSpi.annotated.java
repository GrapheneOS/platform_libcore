/*
 * Copyright (c) 2023, Oracle and/or its affiliates. All rights reserved.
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
public interface KEMSpi {
public javax.crypto.KEMSpi.DecapsulatorSpi engineNewDecapsulator(java.security.PrivateKey privateKey, java.security.spec.AlgorithmParameterSpec spec) throws java.security.InvalidAlgorithmParameterException, java.security.InvalidKeyException;
public javax.crypto.KEMSpi.EncapsulatorSpi engineNewEncapsulator(java.security.PublicKey publicKey, java.security.spec.AlgorithmParameterSpec spec, java.security.SecureRandom secureRandom) throws java.security.InvalidAlgorithmParameterException, java.security.InvalidKeyException;
@android.annotation.FlaggedApi(com.android.libcore.Flags.FLAG_OPENJDK_25_V3_APIS)
public static interface DecapsulatorSpi {
public javax.crypto.SecretKey engineDecapsulate(byte[] encapsulation, int from, int to, java.lang.String algorithm) throws javax.crypto.DecapsulateException;
public int engineEncapsulationSize();
public int engineSecretSize();
}
@android.annotation.FlaggedApi(com.android.libcore.Flags.FLAG_OPENJDK_25_V3_APIS)
public static interface EncapsulatorSpi {
public javax.crypto.KEM.Encapsulated engineEncapsulate(int from, int to, java.lang.String algorithm);
public int engineEncapsulationSize();
public int engineSecretSize();
}
}
