package com.bluejack.app;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import java.util.Set;

public class BtEngine {
    private Context ctx;
    private BluetoothAdapter btAdapter;

    public interface ScanCB {
        void onFound(BluetoothDevice d);
        void done();
    }
    public interface ConnCB {
        void step(String s);
        void success();
        void fail(String e);
    }

    public BtEngine(Context c) {
        ctx = c;
        btAdapter = BluetoothAdapter.getDefaultAdapter();
    }

    public boolean isRoot() {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"su", "-c", "id"});
            java.io.BufferedReader reader = new java.io.BufferedReader(
                new java.io.InputStreamReader(p.getInputStream()));
            String line = reader.readLine();
            reader.close();
            p.destroy();
            return line != null && line.contains("uid=0");
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isBtOn() {
        try { return btAdapter != null && btAdapter.isEnabled(); }
        catch (SecurityException e) { return false; }
    }

    public void scan(final ScanCB cb) {
        new Thread(new Runnable() {
            public void run() {
                try {
                    if (btAdapter == null) {
                        cb.done();
                        return;
                    }
                    Set<BluetoothDevice> devices = btAdapter.getBondedDevices();
                    for (BluetoothDevice device : devices) cb.onFound(device);
                } catch (SecurityException e) {
                    // The activity will still remain usable if Android denies Bluetooth access.
                } finally {
                    cb.done();
                }
            }
        }, "BlueJack-bt-scan").start();
    }

    public void connect(final String mac, final ConnCB cb) {
        new Thread(new Runnable() {
            public void run() {
                try {
                    if (btAdapter == null) {
                        cb.fail("This phone does not support Bluetooth.");
                        return;
                    }
                    BluetoothDevice device = btAdapter.getRemoteDevice(mac);
                    cb.step("Opening Android's standard pairing request...");
                    boolean started = device.createBond();
                    if (started) cb.success();
                    else cb.fail("Android could not start pairing. Check Bluetooth and try again.");
                } catch (SecurityException e) {
                    cb.fail("Bluetooth permission is missing. Allow Nearby devices permission and retry.");
                } catch (Exception e) {
                    cb.fail(e.getMessage() != null ? e.getMessage() : "Pairing request failed.");
                }
            }
        }, "BlueJack-authorized-pair").start();
    }
}
