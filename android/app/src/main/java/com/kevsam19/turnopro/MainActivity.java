package com.kevsam19.turnopro;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(EnfermiaTTSPlugin.class);
        registerPlugin(EnfermiaSpeechPlugin.class);
        super.onCreate(savedInstanceState);
    }
}
