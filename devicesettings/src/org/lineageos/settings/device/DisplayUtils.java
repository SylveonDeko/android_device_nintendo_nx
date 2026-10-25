/*
 * Copyright (C) 2023 The LineageOS Project
 * Copyright (C) 2026 SylveonDeko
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

package org.lineageos.settings.device;

import android.content.ContentResolver;
import android.hardware.display.DisplayManager;
import android.provider.Settings;
import android.util.Log;
import android.view.Display;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;

public class DisplayUtils {
    private static final String TAG = DisplayUtils.class.getSimpleName();
    public static final String POWER_UPDATE_INTENT = "com.lineage.devicesettings.UPDATE_POWER";
    public static final String DISABLE_INTERNAL_PREF = "disable_internal_on_external_connected";
    public static final String PANEL_MODE_SYSFS =
            "/sys/bus/mipi-dsi/devices/54300000.dsi.0/color_mode";

    public static boolean isExternalDisplay(Display display) {
        return display.getDisplayId() != Display.DEFAULT_DISPLAY
                && display.getType() == Display.TYPE_EXTERNAL;
    }

    /** True while an external display is plugged in, whether or not Android has enabled it yet. */
    public static boolean isExternalDisplayConnected(DisplayManager displayManager) {
        return hasExternalDisplay(displayManager, true);
    }

    /** True while an external display is plugged in and enabled for use. */
    public static boolean isExternalDisplayEnabled(DisplayManager displayManager) {
        return hasExternalDisplay(displayManager, false);
    }

    /** Enables every plugged in external display that Android is still holding disabled. */
    public static void enableExternalDisplays(DisplayManager displayManager) {
        for (Display display : displayManager.getDisplays(
                DisplayManager.DISPLAY_CATEGORY_ALL_INCLUDING_DISABLED)) {
            if (display.getType() != Display.TYPE_EXTERNAL || isEnabled(displayManager, display))
                continue;

            Log.i(TAG, "Enabling external display " + display.getDisplayId());
            displayManager.enableConnectedDisplay(display.getDisplayId());
        }
    }

    private static boolean hasExternalDisplay(DisplayManager displayManager,
            boolean includeDisabled) {
        Display[] displays = includeDisabled
                ? displayManager.getDisplays(DisplayManager.DISPLAY_CATEGORY_ALL_INCLUDING_DISABLED)
                : displayManager.getDisplays();

        for (Display display : displays) {
            if (display.getType() == Display.TYPE_EXTERNAL)
                return true;
        }
        return false;
    }

    private static boolean isEnabled(DisplayManager displayManager, Display display) {
        for (Display enabled : displayManager.getDisplays()) {
            if (enabled.getDisplayId() == display.getDisplayId())
                return true;
        }
        return false;
    }

    public static String makeDisplayLabel(Display display) {
        if (display.getDisplayId() == Display.DEFAULT_DISPLAY
                && display.getType() != Display.TYPE_EXTERNAL)
            return "Internal Panel";

        String name = display.getName();
        return name == null || name.isEmpty() ? "External Display" : name;
    }

    public static String makeModeInfoString(Display.Mode mode) {
        return String.format("%dx%d %sHz", mode.getPhysicalWidth(), mode.getPhysicalHeight(),
                new DecimalFormat("###.##").format(mode.getRefreshRate()));
    }

    public static boolean isMirroringEnabled(ContentResolver resolver) {
        return Settings.Secure.getInt(resolver, Settings.Secure.MIRROR_BUILT_IN_DISPLAY, 0) != 0;
    }

    public static void setMirroringEnabled(ContentResolver resolver, boolean enabled) {
        Settings.Secure.putInt(resolver, Settings.Secure.MIRROR_BUILT_IN_DISPLAY,
                enabled ? 1 : 0);
    }

    public static void setPanelColorMode(String mode) {
        Log.d(TAG, "OLED panel mode set: " + mode);
        try (FileOutputStream colorModeFile = new FileOutputStream(PANEL_MODE_SYSFS)) {
            colorModeFile.write(mode.getBytes(StandardCharsets.US_ASCII));
        } catch (IOException e) {
            Log.w(TAG, "Failed to write color mode");
        }
    }

    public static String getPanelColorMode() {
        byte[] buf = new byte[4];

        try (FileInputStream colorModeFile = new FileInputStream(PANEL_MODE_SYSFS)) {
            int len = colorModeFile.read(buf);
            return len <= 0 ? "" : new String(buf, 0, len, StandardCharsets.US_ASCII);
        } catch (IOException e) {
            Log.w(TAG, "Failed to read color mode");
            return "";
        }
    }

    public static void setPanelBrightness(ContentResolver resolver, int brightness) {
        Settings.System.putInt(resolver, Settings.System.SCREEN_BRIGHTNESS, brightness);
    }

    public static Integer getPanelBrightness(ContentResolver resolver) {
        return Settings.System.getInt(resolver, Settings.System.SCREEN_BRIGHTNESS, 0);
    }
}
