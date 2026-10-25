/*
 * Copyright (C) 2023-2025 The LineageOS Project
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

import androidx.leanback.preference.LeanbackPreferenceFragmentCompat;
import androidx.leanback.preference.LeanbackSettingsFragmentCompat;
import androidx.preference.DialogPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceScreen;
import androidx.preference.SeekBarPreference;

public class DisplaySettingsFragmentLeanback extends LeanbackSettingsFragmentCompat
        implements DialogPreference.TargetFragment {

    private final static String PREFERENCE_RESOURCE_ID = "preferenceResource";
    private final static String PREFERENCE_ROOT = "root";
    private PreferenceFragmentCompat mPreferenceFragment;

    @Override
    public void onPreferenceStartInitialScreen() {
        mPreferenceFragment = buildPreferenceFragment(R.xml.display_panel_leanback, null);
        startPreferenceFragment(mPreferenceFragment);
    }

    @Override
    public boolean onPreferenceStartFragment(PreferenceFragmentCompat preferenceFragment,
            Preference preference) {
        return false;
    }

    @Override
    public boolean onPreferenceStartScreen(PreferenceFragmentCompat preferenceFragment,
            PreferenceScreen preferenceScreen) {
        PreferenceFragmentCompat frag = buildPreferenceFragment(R.xml.display_panel_leanback,
                preferenceScreen.getKey());
        startPreferenceFragment(frag);
        return true;
    }

    @Override
    public Preference findPreference(CharSequence charSequence) {
        return mPreferenceFragment.findPreference(charSequence);
    }

    private PreferenceFragmentCompat buildPreferenceFragment(int preferenceResId, String root) {
        PreferenceFragmentCompat fragment = new PrefFragment();
        Bundle args = new Bundle();
        args.putInt(PREFERENCE_RESOURCE_ID, preferenceResId);
        args.putString(PREFERENCE_ROOT, root);
        fragment.setArguments(args);
        return fragment;
    }

    public static class PrefFragment extends LeanbackPreferenceFragmentCompat {
        private final String sku = SystemProperties.get("ro.boot.hardware.sku", "");
        private DisplaySettingsPrefsCommon commonPrefs;

        @Override
        public void onCreatePreferences(Bundle bundle, String s) {
            String root = getArguments().getString(PREFERENCE_ROOT, null);
            int prefResId = getArguments().getInt(PREFERENCE_RESOURCE_ID);
            if (root == null) {
                addPreferencesFromResource(prefResId);
            } else {
                setPreferencesFromResource(prefResId, root);
            }

            PreferenceScreen preferenceScreen = this.getPreferenceScreen();

            commonPrefs = new DisplaySettingsPrefsCommon(this, sku);

            commonPrefs.createPerfSettings();
            createBrightSettings();

            if (!sku.equals("vali")) {
                commonPrefs.createMirrorSettings();
                commonPrefs.createDisplaySettings(preferenceScreen);
            } else {
                preferenceScreen.removePreference(
                        findPreference("external_display_category"));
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

        private void createBrightSettings() {
            SeekBarPreference brightPref = findPreference("bright_pref");
            int current = DisplayUtils.getPanelBrightness(getActivity().getContentResolver());

            brightPref.setUpdatesContinuously(true);
            brightPref.setShowSeekBarValue(false);
            brightPref.setDefaultValue(current);
            brightPref.setOnPreferenceChangeListener(
                    new Preference.OnPreferenceChangeListener() {
                        @Override
                        public boolean onPreferenceChange(Preference preference,
                                Object newValue) {
                            DisplayUtils.setPanelBrightness(
                                    getActivity().getContentResolver(), (Integer) newValue);
                            return true;
                        }
                    });
        }
    }
}
