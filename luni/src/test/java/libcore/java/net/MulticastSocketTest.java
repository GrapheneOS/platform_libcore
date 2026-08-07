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

package libcore.java.net;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.net.SocketTimeoutException;
import libcore.junit.util.ResourceLeakageDetector;
import libcore.test.util.MulticastUtil;

import org.junit.Assume;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestRule;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public final class MulticastSocketTest {
    @Rule
    public TestRule guardRule = ResourceLeakageDetector.getRule();

    private static final int SO_TIMEOUT = 1000;

    @Test
    public void testGroupReceiveIPv4() throws Exception {
        testGroupReceive(InetAddress.getByName("239.1.1.1"));
    }

    @Test
    public void testGroupReceiveIPv6() throws Exception {
        testGroupReceive(InetAddress.getByName("ff05::1:1"));
    }

    private void testGroupReceive(InetAddress mcGroup) throws IOException {
        MulticastUtil.Capabilities multicastInfo = MulticastUtil.getMulticastCapabilities();
        assumeMulticastCapabilities(multicastInfo);

        final String message = "hello";

        try (MulticastSocket mcSock = new MulticastSocket();
             DatagramSocket ds = new DatagramSocket()) {
            mcSock.setSoTimeout(SO_TIMEOUT);
            final int mcPort = mcSock.getLocalPort();

            NetworkInterface netIf = (mcGroup instanceof Inet4Address)
                    ? multicastInfo.ipv4NetworkInterface()
                    : multicastInfo.ipv6NetworkInterface();
            mcSock.setNetworkInterface(netIf);

            DatagramPacket p = new DatagramPacket(message.getBytes(), message.length());
            p.setAddress(mcGroup);
            p.setPort(mcPort);

            mcSock.joinGroup(mcGroup);
            ds.send(p);
            assertRecv(mcSock, true, message);

            mcSock.leaveGroup(mcGroup);
            ds.send(p);
            assertRecv(mcSock, false, message);
        }
    }

    private void assertRecv(MulticastSocket mcSock, boolean expectedSucceed, String expectedMsg)
            throws IOException {
        try {
            byte[] buf = new byte[expectedMsg.length()];
            DatagramPacket recvPacket = new DatagramPacket(buf, buf.length);
            mcSock.receive(recvPacket);
            if (expectedSucceed) {
                assertTrue(new String(buf).equals(expectedMsg));
            } else {
                fail();
            }
        } catch (SocketTimeoutException e) {
            if (expectedSucceed) {
                fail();
            }
        }
    }

    private void assumeMulticastCapabilities(MulticastUtil.Capabilities multicastInfo) {
        Assume.assumeTrue("Device does not support multicast. Skipping test.",
                multicastInfo.supportsMulticast());
        Assume.assumeTrue("No IPv4 multicast interface found. Skipping test.",
                multicastInfo.ipv4NetworkInterface() != null);
        Assume.assumeTrue("No IPv6 multicast interface found. Skipping test.",
                multicastInfo.ipv6NetworkInterface() != null);
    }
}
