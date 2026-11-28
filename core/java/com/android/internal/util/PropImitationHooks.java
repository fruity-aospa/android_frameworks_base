/*
 * Copyright (C) 2022-2024 Paranoid Android
 *           (C) 2023 ArrowOS
 *           (C) 2023 The LibreMobileOS Foundation
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.internal.util;

import android.app.Application;
import android.content.Context;
import android.os.Build;
import android.os.Process;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;

import java.util.Map;
import java.util.Set;

/**
 * Minimal property and feature spoofing hooks for unlimited Google Photos backup.
 *
 * @hide
 */
public final class PropImitationHooks {

    private static final String TAG = "PropImitationHooks";
    private static final boolean DEBUG = Log.isLoggable(TAG, Log.DEBUG);

    private static final String PACKAGE_PHOTOS = "com.google.android.apps.photos";

    private static final Map<String, String> PIXEL_XL_PROPS = Map.of(
            "BRAND", "google",
            "MANUFACTURER", "Google",
            "DEVICE", "marlin",
            "PRODUCT", "marlin",
            "HARDWARE", "marlin",
            "MODEL", "Pixel XL",
            "ID", "QP1A.191005.007.A3",
            "FINGERPRINT", "google/marlin/marlin:10/QP1A.191005.007.A3/5972272:user/release-keys"
    );

    private static final Set<String> HIDDEN_PHOTOS_FEATURES = Set.of(
            "com.google.android.apps.photos.PIXEL_2017_PRELOAD",
            "com.google.android.apps.photos.PIXEL_2018_PRELOAD",
            "com.google.android.apps.photos.PIXEL_2019_PRELOAD",
            "com.google.android.apps.photos.PIXEL_2019_MIDYEAR_PRELOAD",
            "com.google.android.feature.PIXEL_2017_EXPERIENCE",
            "com.google.android.feature.PIXEL_2018_EXPERIENCE",
            "com.google.android.feature.PIXEL_2019_EXPERIENCE",
            "com.google.android.feature.PIXEL_2019_MIDYEAR_EXPERIENCE",
            "com.google.android.feature.PIXEL_2020_EXPERIENCE",
            "com.google.android.feature.PIXEL_2020_MIDYEAR_EXPERIENCE",
            "com.google.android.feature.PIXEL_2021_EXPERIENCE",
            "com.google.android.feature.PIXEL_2021_MIDYEAR_EXPERIENCE",
            "com.google.android.feature.PIXEL_2022_EXPERIENCE",
            "com.google.android.feature.PIXEL_2022_MIDYEAR_EXPERIENCE",
            "com.google.android.feature.PIXEL_2023_EXPERIENCE",
            "com.google.android.feature.PIXEL_2023_MIDYEAR_EXPERIENCE",
            "com.google.android.feature.PIXEL_2024_EXPERIENCE",
            "com.google.android.feature.PIXEL_2024_MIDYEAR_EXPERIENCE",
            "com.google.android.feature.PIXEL_2025_EXPERIENCE",
            "com.google.android.feature.PIXEL_2025_MIDYEAR_EXPERIENCE",
            "com.google.android.feature.PIXEL_2026_EXPERIENCE",
            "com.google.android.feature.PIXEL_2026_MIDYEAR_EXPERIENCE"
    );

    private static final Set<String> ENABLED_PHOTOS_FEATURES = Set.of(
            "com.google.android.apps.photos.NEXUS_PRELOAD",
            "com.google.android.apps.photos.nexus_preload",
            "com.google.android.feature.PIXEL_EXPERIENCE",
            "com.google.android.feature.GOOGLE_BUILD",
            "com.google.android.feature.GOOGLE_EXPERIENCE"
    );

    private static volatile boolean sSpoofPhotos = false;

    private PropImitationHooks() {}

    /** Applies Pixel XL build fields when initializing Google Photos and enabled in Settings. */
    public static void setProps(Context context) {
        if (context == null || Process.isIsolated()) {
            return;
        }
        final String packageName = context.getPackageName();
        final String processName = Application.getProcessName();
        if (!PACKAGE_PHOTOS.equals(packageName) || TextUtils.isEmpty(processName)) {
            sSpoofPhotos = false;
            return;
        }

        final boolean enabled = Settings.Secure.getInt(
                context.getContentResolver(), Settings.Secure.SPOOF_PHOTOS, 1) == 1;
        sSpoofPhotos = enabled;
        if (!enabled) {
            dlog(processName, "Photos spoof disabled in Settings");
            return;
        }

        dlog(processName, "Spoofing Pixel XL props for Google Photos");
        for (Map.Entry<String, String> entry : PIXEL_XL_PROPS.entrySet()) {
            setBuildField(entry.getKey(), entry.getValue());
        }
    }

    /** Overrides Pixel/Nexus sysconfig feature queries inside the spoofed Photos process. */
    public static Boolean overrideSystemFeature(String name) {
        if (!sSpoofPhotos || name == null) {
            return null;
        }
        if (HIDDEN_PHOTOS_FEATURES.contains(name)) {
            return Boolean.FALSE;
        }
        if (ENABLED_PHOTOS_FEATURES.contains(name)) {
            return Boolean.TRUE;
        }
        return null;
    }

    private static void setBuildField(String name, String value) {
        try {
            StaticFieldWriter.set(Build.class, name, value);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to spoof Build." + name, t);
        }
    }

    private static void dlog(String processName, String msg) {
        if (DEBUG) {
            Log.d(TAG, "[" + processName + "] " + msg);
        }
    }
}
