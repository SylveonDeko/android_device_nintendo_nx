/*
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

import android.app.Activity;
import android.hardware.display.DisplayManager;
import android.os.Handler;
import android.os.Looper;

/** Recreates the settings page when an external display is connected or removed. */
public class ExternalDisplayWatcher implements DisplayManager.DisplayListener {
    private final Activity mActivity;
    private DisplayManager mDisplayManager;
    private boolean mExternalDisplayConnected;

    public ExternalDisplayWatcher(Activity activity) {
        mActivity = activity;
    }

    public void start() {
        if (mDisplayManager == null)
            mDisplayManager = mActivity.getSystemService(DisplayManager.class);

        mExternalDisplayConnected = DisplayUtils.isExternalDisplayConnected(mDisplayManager);
        mDisplayManager.registerDisplayListener(this, new Handler(Looper.getMainLooper()));
    }

    public void stop() {
        mDisplayManager.unregisterDisplayListener(this);
    }

    private void update() {
        boolean connected = DisplayUtils.isExternalDisplayConnected(mDisplayManager);

        if (connected != mExternalDisplayConnected) {
            mExternalDisplayConnected = connected;
            mActivity.recreate();
        }
    }

    @Override
    public void onDisplayAdded(int displayId) {
        update();
    }

    @Override
    public void onDisplayRemoved(int displayId) {
        update();
    }

    @Override
    public void onDisplayChanged(int displayId) {
    }
}
