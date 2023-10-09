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

#define LOG_TAG "LibcoreStatsLog"

#include <cstdint>
#include <jni.h>

#include <nativehelper/JNIHelp.h>
#include <nativehelper/ScopedUtfChars.h>
#include <nativehelper/jni_macros.h>

#if defined(__ANDROID__)
#include <stats_event.h>

// The atom ID comes from frameworks/proto_logging/stats/atoms.proto
static constexpr uint32_t RUNTIME_UNSAFE_DCL_REPORTED = 1179;
#endif

static void LibcoreStatsLog_writeRuntimeUnsafeDclReported(
        JNIEnv* env, jclass, jint callingUid, jstring className, jstring fileName) {
#if defined(__ANDROID__)
    ScopedUtfChars classNameChars(env, className);
    if (classNameChars.c_str() == nullptr) {
        return;
    }
    ScopedUtfChars fileNameChars(env, fileName);
    if (fileNameChars.c_str() == nullptr) {
        return;
    }

    AStatsEvent* event = AStatsEvent_obtain();
    AStatsEvent_setAtomId(event, RUNTIME_UNSAFE_DCL_REPORTED);
    AStatsEvent_writeInt32(event, callingUid);
    AStatsEvent_writeString(event, classNameChars.c_str());
    AStatsEvent_writeString(event, fileNameChars.c_str());
    AStatsEvent_write(event);
    AStatsEvent_release(event);
#else
    (void)env;
    (void)callingUid;
    (void)className;
    (void)fileName;
#endif
}

static const JNINativeMethod gMethods[] = {
    NATIVE_METHOD(LibcoreStatsLog, writeRuntimeUnsafeDclReported,
                  "(ILjava/lang/String;Ljava/lang/String;)V"),
};

void register_libcore_util_LibcoreStatsLog(JNIEnv* env) {
    jniRegisterNativeMethods(env, "libcore/util/LibcoreStatsLog",
        gMethods, NELEM(gMethods));
}
