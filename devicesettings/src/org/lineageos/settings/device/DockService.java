/*
 * Copyright (C) 2024 The LineageOS Project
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

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.hardware.devicestate.DeviceState;
import android.hardware.devicestate.DeviceStateManager;
import android.hardware.devicestate.DeviceStateRequest;
import android.hardware.display.DisplayManager;
import android.hardware.power.IPower;
import android.hardware.power.Mode;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemProperties;
import android.util.Log;
import android.view.Display;
import android.view.IWindowManager;

public class DockService extends Service {
    private static final String TAG = DockService.class.getSimpleName();
    private static final String SUSTAINED_PERF_PROP = "ro.boot.oc";

    private final Receiver mReceiver = new Receiver();
    private final DisplayListener mDisplayListener = new DisplayListener();
    private DisplayManager mDisplayManager;
    private DeviceStateManager mDeviceStateManager;
    private IWindowManager mWindowManager;
    private IPower mPerfMgr;
    private boolean mExternalDisplayConnected;
    private int mDockedStateId = -1;
    private boolean mDockedStateRequested;
    private SharedPreferences mPrefs;
    private final SharedPreferences.OnSharedPreferenceChangeListener mPrefListener =
            (prefs, key) -> {
                if (DisplayUtils.DISABLE_INTERNAL_PREF.equals(key))
                    updateDockedState();
            };

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        mWindowManager = IWindowManager.Stub.asInterface(
                ServiceManager.getService(Context.WINDOW_SERVICE));
        mPerfMgr = IPower.Stub.asInterface(
                ServiceManager.waitForDeclaredService(IPower.DESCRIPTOR + "/default"));
        mDisplayManager = getSystemService(DisplayManager.class);
        mDeviceStateManager = getSystemService(DeviceStateManager.class);
        mDeviceStateManager.registerCallback(getMainExecutor(), state -> {});
        mDockedStateId = findDockedStateId();

        mPrefs = getSharedPreferences(
                "org.lineageos.settings.device_preferences", Context.MODE_PRIVATE);
        mPrefs.registerOnSharedPreferenceChangeListener(mPrefListener);

        mExternalDisplayConnected = DisplayUtils.isExternalDisplayConnected(mDisplayManager);
        updateDockedState();
        mDisplayManager.registerDisplayListener(mDisplayListener,
                new Handler(Looper.getMainLooper()),
                DisplayManager.EVENT_TYPE_DISPLAY_ADDED
                        | DisplayManager.EVENT_TYPE_DISPLAY_REMOVED
                        | DisplayManager.EVENT_TYPE_DISPLAY_CHANGED,
                DisplayManager.PRIVATE_EVENT_TYPE_DISPLAY_CONNECTION_CHANGED);
        mReceiver.init();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        updatePowerState();

        return super.onStartCommand(intent, flags, startId);
    }

    @Override
    public void onDestroy() {
        mPrefs.unregisterOnSharedPreferenceChangeListener(mPrefListener);
        mDisplayManager.unregisterDisplayListener(mDisplayListener);
        unregisterReceiver(mReceiver);
        setDockedStateRequested(false);
        super.onDestroy();
    }

    private int findDockedStateId() {
        for (DeviceState state : mDeviceStateManager.getSupportedDeviceStates()) {
            if (state.hasProperty(DeviceState.PROPERTY_LAPTOP_HARDWARE_CONFIGURATION_DOCKED))
                return state.getIdentifier();
        }
        Log.w(TAG, "No docked device state declared");
        return -1;
    }

    private void updatePowerState() {
        final SharedPreferences sharedPrefs = getSharedPreferences(
                "org.lineageos.settings.device_preferences", Context.MODE_PRIVATE);
        final boolean perfMode = sharedPrefs.getBoolean("perf_mode", false);
        final boolean sustainedPerf = SystemProperties.getBoolean(SUSTAINED_PERF_PROP, false);

        try {
            final IPower power = getPowerHal();
            if (perfMode) {
                power.setMode(Mode.LOW_POWER, false);
                power.setMode(Mode.SUSTAINED_PERFORMANCE, true);
            } else {
                power.setMode(Mode.SUSTAINED_PERFORMANCE, false);
                power.setMode(Mode.LOW_POWER, !mExternalDisplayConnected && !sustainedPerf);
            }
        } catch (RemoteException e) {
            Log.e(TAG, "Failed to set power profiles");
        }
    }

    private IPower getPowerHal() {
        if (mPerfMgr == null || !mPerfMgr.asBinder().isBinderAlive()) {
            mPerfMgr = IPower.Stub.asInterface(
                    ServiceManager.waitForDeclaredService(IPower.DESCRIPTOR + "/default"));
        }
        return mPerfMgr;
    }

    private void onExternalDisplayChanged() {
        final boolean connected = DisplayUtils.isExternalDisplayConnected(mDisplayManager);

        if (connected != mExternalDisplayConnected) {
            Log.i(TAG, "External display " + (connected ? "connected" : "disconnected"));
            mExternalDisplayConnected = connected;
            updatePowerState();

            if (connected)
                dismissKeyguard();
        }

        updateDockedState();
    }

    private void updateDockedState() {
        final boolean wanted = mExternalDisplayConnected
                && mPrefs.getBoolean(DisplayUtils.DISABLE_INTERNAL_PREF, false);

        if (mExternalDisplayConnected)
            DisplayUtils.enableExternalDisplays(mDisplayManager);

        setDockedStateRequested(wanted && DisplayUtils.isExternalDisplayEnabled(mDisplayManager));
    }

    private void setDockedStateRequested(boolean requested) {
        if (requested == mDockedStateRequested || mDockedStateId < 0)
            return;

        Log.i(TAG, (requested ? "Requesting" : "Cancelling") + " the docked device state");
        if (requested) {
            mDeviceStateManager.requestBaseStateOverride(
                    DeviceStateRequest.newBuilder(mDockedStateId).build(), null, null);
        } else {
            mDeviceStateManager.cancelBaseStateOverride();
        }
        mDockedStateRequested = requested;
    }

    private void dismissKeyguard() {
        try {
            mWindowManager.dismissKeyguard(null, null);
        } catch (Exception e) {
            Log.w(TAG, "Failed to dismiss keyguard");
        }
    }

    final class DisplayListener implements DisplayManager.DisplayListener {
        @Override
        public void onDisplayAdded(int displayId) {
            onExternalDisplayChanged();
        }

        @Override
        public void onDisplayRemoved(int displayId) {
            onExternalDisplayChanged();
        }

        @Override
        public void onDisplayChanged(int displayId) {
            onExternalDisplayChanged();
        }

        @Override
        public void onDisplayConnected(int displayId) {
            onExternalDisplayChanged();
        }

        @Override
        public void onDisplayDisconnected(int displayId) {
            onExternalDisplayChanged();
        }
    }

    final class Receiver extends BroadcastReceiver {
        public void init() {
            final IntentFilter filter = new IntentFilter();

            filter.addAction(Intent.ACTION_SCREEN_ON);
            filter.addAction(Intent.ACTION_USER_PRESENT);
            filter.addAction(DisplayUtils.POWER_UPDATE_INTENT);

            registerReceiver(mReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        }

        @Override
        public void onReceive(Context context, Intent intent) {
            switch (intent.getAction()) {
                case Intent.ACTION_SCREEN_ON:
                    if (mExternalDisplayConnected)
                        dismissKeyguard();
                    break;
                case DisplayUtils.POWER_UPDATE_INTENT:
                case Intent.ACTION_USER_PRESENT:
                    updatePowerState();
                    break;
                default:
                    break;
            }
        }
    }
}
