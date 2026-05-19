/*
 * Copyright (C) 2025 The Android Open Source Project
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

package libcore.test.util;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;

public final class MulticastUtil {

  private MulticastUtil() {}

  public static Capabilities getMulticastCapabilities() throws IOException {

        // Determine if the device is marked to support multicast or not. If this property is not
        // set we assume the device has an interface capable of supporting multicast.
        boolean supportsMulticast = Boolean.parseBoolean(
                System.getProperty("android.cts.device.multicast", "true"));
        if (!supportsMulticast) {
            return new Capabilities(false, null, null);
        }

        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();

        // Try to find the "best" interface for multicast. For both IPv4 and IPv6,
        // a non-link-local interface is preferred over a link-local only interface.
        NetworkInterface bestIPv6Interface = null;
        boolean bestIPv6HasGlobal = false;
        NetworkInterface bestIPv4Interface = null;
        boolean bestIPv4HasGlobal = false;

        while (interfaces.hasMoreElements()) {
            NetworkInterface nextInterface = interfaces.nextElement();
            if (willWorkForMulticast(nextInterface)) {
                boolean hasIPv4 = false;
                boolean hasGlobalIPv4 = false;
                boolean hasIPv6 = false;
                boolean hasGlobalIPv6 = false;

                Enumeration<InetAddress> addresses = nextInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr instanceof Inet4Address) {
                        hasIPv4 = true;
                        if (!addr.isLinkLocalAddress() && !addr.isLoopbackAddress()) {
                            hasGlobalIPv4 = true;
                        }
                    } else if (addr instanceof Inet6Address) {
                        hasIPv6 = true;
                        if (!addr.isLinkLocalAddress() && !addr.isLoopbackAddress()) {
                            hasGlobalIPv6 = true;
                        }
                    }
                }

                if (hasIPv6) {
                    // If it hasn't found an IPv6 interface yet, or if the current best
                    // interface is link-local only and the new interface is not, update
                    // bestIPv6Interface. This prioritizes non-link-local interfaces.
                    if (bestIPv6Interface == null) {
                        bestIPv6Interface = nextInterface;
                        bestIPv6HasGlobal = hasGlobalIPv6;
                    } else if (!bestIPv6HasGlobal && hasGlobalIPv6) {
                        bestIPv6Interface = nextInterface;
                        bestIPv6HasGlobal = true;
                    }
                }

                if (hasIPv4) {
                    // If it hasn't found an IPv4 interface yet, or if the current best
                    // interface is link-local only and the new interface is not, update
                    // bestIPv4Interface. This prioritizes non-link-local interfaces.
                    if (bestIPv4Interface == null) {
                        bestIPv4Interface = nextInterface;
                        bestIPv4HasGlobal = hasGlobalIPv4;
                    } else if (!bestIPv4HasGlobal && hasGlobalIPv4) {
                        bestIPv4Interface = nextInterface;
                        bestIPv4HasGlobal = true;
                    }
                }
            }
        }

        return new Capabilities(true, bestIPv4Interface, bestIPv6Interface);
  }

  private static boolean willWorkForMulticast(NetworkInterface iface) throws IOException {
      return iface.isUp()
          // Typically loopback interfaces do not support multicast, but they are ruled out
          // explicitly here anyway.
          && !iface.isLoopback() && iface.supportsMulticast()
          && iface.getInetAddresses().hasMoreElements();
  }

  public record Capabilities(boolean supportsMulticast,
          NetworkInterface ipv4NetworkInterface,
          NetworkInterface ipv6NetworkInterface) { }
}
