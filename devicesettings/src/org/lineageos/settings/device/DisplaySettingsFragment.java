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

import android.os.Bundle;
import android.os.SystemProperties;
import android.view.MenuItem;

import androidx.preference.PreferenceScreen;

import com.android.settingslib.widget.SettingsBasePreferenceFragment;

public class DisplaySettingsFragment extends SettingsBasePreferenceFragment {
    private final String sku = SystemProperties.get("ro.boot.hardware.sku", "");
    private DisplaySettingsPrefsCommon commonPrefs;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        addPreferencesFromResource(R.xml.display_panel);
        PreferenceScreen preferenceScreen = this.getPreferenceScreen();

        commonPrefs = new DisplaySettingsPrefsCommon(this, sku);

        commonPrefs.createPerfSettings();

        if (!sku.equals("vali")) {
            commonPrefs.createMirrorSettings();
            commonPrefs.createDisplaySettings(preferenceScreen);
        } else {
            preferenceScreen.removePreference(findPreference("external_display_category"));
        }

        commonPrefs.createJoyConSettings(preferenceScreen);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            getActivity().getOnBackPressedDispatcher().onBackPressed();
            return true;
        }
        return false;
    }
}
