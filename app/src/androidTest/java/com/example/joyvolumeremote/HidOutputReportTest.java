package com.example.joyvolumeremote;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHidDevice;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.pm.PackageManager;
import android.test.InstrumentationTestCase;
import java.lang.reflect.Field;

/** Replay host traffic with and without an activity listening to the service. */
public class HidOutputReportTest extends InstrumentationTestCase {
    private static final class TestService extends HidRemoteService {
        TestService(Context context) { attachBaseContext(context); }

        @Override public Object getSystemService(String name) {
            if (Context.NOTIFICATION_SERVICE.equals(name)) return null;
            return super.getSystemService(name);
        }
    }

    public void testHostReportsDoNotChangeConnectionStateOrNotifyListeners() throws Exception {
        TestService service = new TestService(getInstrumentation().getTargetContext());
        Field field = HidRemoteService.class.getDeclaredField("hidCallback");
        field.setAccessible(true);
        BluetoothHidDevice.Callback callback = (BluetoothHidDevice.Callback) field.get(service);
        BluetoothDevice host = BluetoothAdapter.getDefaultAdapter().getRemoteDevice("02:00:00:00:00:42");
        try {
            callback.onConnectionStateChanged(host, BluetoothProfile.STATE_CONNECTED);
            getInstrumentation().waitForIdleSync();
            assertEquals(host, service.getConnectedHost());
            String connected = service.getStatus();
            int[] updates = {0};
            HidRemoteService.StateListener listener = () -> updates[0]++;
            service.addStateListener(listener);
            int initial = updates[0];
            replayHostReports(callback, host);
            assertEquals(initial, updates[0]);
            assertEquals(connected, service.getStatus());
            service.removeStateListener(listener);
            replayHostReports(callback, host);
            assertEquals(connected, service.getStatus());
            assertEquals(host, service.getConnectedHost());
        } finally {
            getInstrumentation().runOnMainSync(service::onDestroy);
        }
    }

    private void replayHostReports(BluetoothHidDevice.Callback callback, BluetoothDevice host) {
        callback.onInterruptData(host, (byte) 1, new byte[]{2});
        callback.onSetReport(host, BluetoothHidDevice.REPORT_TYPE_OUTPUT, (byte) 1, new byte[]{1, 2});
        callback.onSetReport(host, BluetoothHidDevice.REPORT_TYPE_FEATURE, (byte) SignalReports.TOUCH, new byte[]{2});
        getInstrumentation().waitForIdleSync();
    }

    public void testAppDoesNotRequestDirectVibratorAccess() {
        Context app = getInstrumentation().getTargetContext();
        assertEquals(PackageManager.PERMISSION_DENIED,
                app.getPackageManager().checkPermission(Manifest.permission.VIBRATE, app.getPackageName()));
    }
}
