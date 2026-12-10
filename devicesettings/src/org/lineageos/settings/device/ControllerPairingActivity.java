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

import android.hardware.nintendo.joycond.ControllerInfo;
import android.hardware.nintendo.joycond.IJoycond;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.util.Log;
import android.util.TypedValue;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.android.settingslib.collapsingtoolbar.CollapsingToolbarBaseActivity;

import java.util.ArrayList;
import java.util.List;

/** Lets the user join two Joy-Cons into one controller or use each on its own. */
public class ControllerPairingActivity extends CollapsingToolbarBaseActivity {
    private static final String TAG = ControllerPairingActivity.class.getSimpleName();
    private static final long REFRESH_MS = 500;

    private IJoycond mJoycond;
    private LinearLayout mList;
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private final Runnable mRefresh = new Runnable() {
        @Override
        public void run() {
            refresh();
            mHandler.postDelayed(this, REFRESH_MS);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.controller_pairing);
        mList = findViewById(R.id.controller_list);

        IBinder binder = ServiceManager.getService(IJoycond.DESCRIPTOR + "/default");
        if (binder != null) {
            mJoycond = IJoycond.Stub.asInterface(binder);
        } else {
            Log.e(TAG, "Failed to get Joycond service");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        setPairingMode(true);
        mHandler.post(mRefresh);
    }

    @Override
    protected void onPause() {
        super.onPause();
        mHandler.removeCallbacks(mRefresh);
        setPairingMode(false);
    }

    private void setPairingMode(boolean enabled) {
        if (mJoycond == null) {
            return;
        }
        try {
            mJoycond.setPairingMode(enabled);
        } catch (RemoteException e) {
            Log.e(TAG, "Could not set pairing mode", e);
        }
    }

    private void refresh() {
        List<ControllerInfo> controllers = new ArrayList<>();
        if (mJoycond != null) {
            try {
                controllers = mJoycond.getControllers();
            } catch (RemoteException e) {
                Log.e(TAG, "Could not list controllers", e);
            }
        }

        mList.removeAllViews();
        if (controllers.isEmpty()) {
            mList.addView(makeLine(getString(R.string.joycon_pairing_empty)));
            return;
        }
        for (ControllerInfo info : controllers) {
            mList.addView(makeLine(describe(info)));
        }
    }

    private TextView makeLine(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextAppearance(android.R.style.TextAppearance_Material_Body1);
        int pad = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8,
                getResources().getDisplayMetrics());
        view.setPadding(0, pad, 0, pad);
        return view;
    }

    private String describe(ControllerInfo info) {
        StringBuilder text = new StringBuilder(modelName(info.model));
        if (info.serial) {
            text.append(" (").append(getString(R.string.joycon_rail)).append(")");
        }
        text.append(" · ");
        if (info.player > 0) {
            text.append(getString(R.string.joycon_player, info.player));
            text.append(" · ");
            text.append(getString(info.partnerMac.isEmpty()
                    ? R.string.joycon_single : R.string.joycon_paired_half));
        } else {
            text.append(getString(R.string.joycon_waiting));
        }
        if (!info.connected) {
            text.append(" · ").append(getString(R.string.joycon_disconnected));
        }
        return text.toString();
    }

    private String modelName(int model) {
        switch (model) {
            case 0:
                return getString(R.string.joycon_model_pro);
            case 1:
                return getString(R.string.joycon_model_snes);
            case 2:
                return getString(R.string.joycon_model_left);
            case 3:
                return getString(R.string.joycon_model_right);
            case 4:
                return getString(R.string.joycon_model_lite);
            default:
                return getString(R.string.joycon_model_unknown);
        }
    }
}
