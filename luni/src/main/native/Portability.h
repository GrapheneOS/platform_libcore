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

#ifndef PORTABILITY_H_included
#define PORTABILITY_H_included

#include <byteswap.h>
#include <sys/sendfile.h>
#include <sys/statvfs.h>

#include <netdb.h>
#if defined(__BIONIC__)
extern "C" int android_getaddrinfofornet(const char*, const char*, const struct addrinfo*, unsigned, unsigned, struct addrinfo**);
#else

// The following workarounds are required to pass InetAddressUtilsTest on the host side.
// Verify with `atest CtsLibcoreTestCasesRavenwood:libcore.libcore.net.InetAddressUtilsTest`.

#include <arpa/inet.h>
#include <string>
// Helper to normalize IPv4-like strings by removing leading zeros from decimal octets.
// On Android, leading zeros are treated as decimal (e.g., "0177.0.0.1" -> "177.0.0.1"),
// whereas host C libraries (like glibc) treat them as octal (e.g., "0177.0.0.1" -> "127.0.0.1").
// We normalize the string to decimal format to:
// 1. Allow strict validation with `inet_pton` (which rejects leading zeros).
// 2. Prevent the host resolver from misinterpreting decimal leading zeros as octal.
static inline std::string normalize_ipv4(const std::string& ip) {
  // Skip empty strings, trailing dots, or IPv6 addresses.
  if (ip.empty() || ip.back() == '.' || ip.find(':') != std::string::npos) {
    return ip;
  }
  std::string result;
  size_t start = 0;
  for (int i = 0; i < 4; ++i) {
    size_t end = ip.find('.', start);
    // Enforce exactly 4 parts.
    if ((i < 3 && end == std::string::npos) || (i == 3 && end != std::string::npos)) {
      return ip;
    }
    std::string part = ip.substr(start, (i < 3) ? (end - start) : std::string::npos);
    if (part.empty()) {
      return ip; // Reject consecutive dots like "1..2.3"
    }
    // Strip leading zeros unless it's a hex prefix (0x or 0X).
    if (part.size() > 1 && part[0] == '0' && part[1] != 'x' && part[1] != 'X') {
      size_t first_non_zero = part.find_first_not_of('0');
      part = (first_non_zero == std::string::npos) ? "0" : part.substr(first_non_zero);
    }
    result += part;
    if (i < 3) {
      result += ".";
    }
    start = end + 1;
  }
  return result;
}

// Host implementation of android_getaddrinfofornet.
// We intercept calls with AI_NUMERICHOST to enforce Android's strict numeric IP parsing rules.
// Host C libraries (glibc) are historically too lenient (e.g., accepting hex formats like "0x7f.0.0.1"
// and octal formats like "0177.0.0.1" as loopback), which violates Android's API expectations.
// We use `inet_pton` for strict validation, and pass the normalized hostname to the host resolver.
static inline int android_getaddrinfofornet(const char* hostname, const char* servname,
    const struct addrinfo* hints, unsigned /*netid*/, unsigned /*mark*/, struct addrinfo** res) {
  if (hostname && hints && (hints->ai_flags & AI_NUMERICHOST)) {
    std::string normalized_hostname = normalize_ipv4(hostname);
    struct in_addr ipv4_addr;
    struct in6_addr ipv6_addr;
    // inet_pton strictly validates dotted-decimal IPv4 and standard IPv6, rejecting hex/octal.
    if (inet_pton(AF_INET, normalized_hostname.c_str(), &ipv4_addr) != 1 &&
        inet_pton(AF_INET6, hostname, &ipv6_addr) != 1) {
      return EAI_NONAME;
    }
    // Pass the normalized hostname (without leading zeros) to prevent host glibc from parsing it as octal.
    return getaddrinfo(normalized_hostname.c_str(), servname, hints, res);
  }
  return getaddrinfo(hostname, servname, hints, res);
}
#endif

#if __has_include(<linux/vm_sockets.h>)
#include <linux/vm_sockets.h>
#else  // __has_include(<linux/vm_sockets.h>)
// the platform does not support virtio-vsock
#define AF_VSOCK (-1)
#define VMADDR_PORT_ANY (-1)
#define VMADDR_CID_ANY (-1)
#define VMADDR_CID_LOCAL (-1)
#define VMADDR_CID_HOST (-1)
#endif  // __has_include(<linux/vm_sockets.h>)

#if defined(__GLIBC__) && !defined(__LP64__)

#include <unistd.h>

// 32 bit GLIBC hardcodes a "long int" as the return type for
// TEMP_FAILURE_RETRY so the return value here gets truncated for
// functions that return 64 bit types.
#undef TEMP_FAILURE_RETRY
#define TEMP_FAILURE_RETRY(exp) ({         \
    __typeof__(exp) _rc;                   \
    do {                                   \
        _rc = (exp);                       \
    } while (_rc == -1 && errno == EINTR); \
    _rc; })

#endif  // __GLIBC__ && !__LP64__

// Host JNI runtimes do not differentiate between regular and critical native methods,
// requiring all JNI methods to accept JNIEnv* and jclass/jobject as their first two arguments.
// The following macros declare those parameters when compiling for host targets while omitting
// them when compiling for Android. Furthermore, on host targets, JNI signature checkers must
// evaluate methods against standard JNI parameter rules rather than CriticalNative parameter rules.
// We use `#ifndef RAVENWOOD` rather than `#ifdef __ANDROID__` here, because libcore
// already has its own native host test suite, for which we must not prepend `JNIEnv*, jclass`.
// We must inject them only on Ravenwood.
#ifndef RAVENWOOD
#define CRITICAL_JNI_PARAMS
#define CRITICAL_JNI_PARAMS_COMMA
#else
#include <nativehelper/jni_macros.h>
#define CRITICAL_JNI_PARAMS JNIEnv*, jclass
#define CRITICAL_JNI_PARAMS_COMMA JNIEnv*, jclass,

// Clear the following macros to disable signature checks, because on host side,
// we don't have @CriticalNative, so these methods will still get the
// first two arguments, injected by CRITICAL_JNI_PARAMS(_COMMA)
#undef CRITICAL_NATIVE_METHOD
#define CRITICAL_NATIVE_METHOD NATIVE_METHOD
#undef OVERLOADED_CRITICAL_NATIVE_METHOD
#define OVERLOADED_CRITICAL_NATIVE_METHOD OVERLOADED_NATIVE_METHOD
#undef CRITICAL_NATIVE_METHOD_AUTOSIG
#define CRITICAL_NATIVE_METHOD_AUTOSIG NATIVE_METHOD_AUTOSIG
#endif

#endif  // PORTABILITY_H_included
