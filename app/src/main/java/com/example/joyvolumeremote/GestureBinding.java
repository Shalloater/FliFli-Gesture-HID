package com.example.joyvolumeremote;

import static com.example.joyvolumeremote.KeyboardDefinitions.*;

final class GestureBinding {
    String kind;
    int fingers;
    int tapCount;
    String area;
    String motion;
    String keyId;
    String actionId;

    static GestureBinding forPhoneKey(String keyId) {
        GestureBinding binding = new GestureBinding();
        binding.kind = GESTURE_KIND_KEY;
        binding.keyId = keyId;
        binding.area = TAP_AREA_FULL;
        binding.motion = "";
        binding.actionId = "none";
        return binding;
    }

    GestureBinding copy() {
        GestureBinding copy = new GestureBinding();
        copy.kind = kind;
        copy.fingers = fingers;
        copy.tapCount = tapCount;
        copy.area = area;
        copy.motion = motion;
        copy.keyId = keyId;
        copy.actionId = actionId;
        return copy;
    }

    String key() {
        if (GESTURE_KIND_KEY.equals(kind)) return GESTURE_KIND_KEY + ":" + keyId;
        if (GESTURE_KIND_TAP.equals(kind)) {
            return tapKey(fingers, tapCount, area);
        }
        return motionKey(fingers, motion);
    }

    static String tapKey(int fingers, int tapCount, String area) {
        return GESTURE_KIND_TAP + ":" + fingers + ":" + tapCount + ":" + area;
    }

    static String motionKey(int fingers, String motion) {
        return GESTURE_KIND_MOTION + ":" + fingers + ":" + motion;
    }
}
