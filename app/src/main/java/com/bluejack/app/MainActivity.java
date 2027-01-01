package com.bluejack.app;

import android.app.Activity;
import android.Manifest;
import android.bluetooth.BluetoothDevice;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private TextView logText;
    private Button scanBtn, connectBtn;
    private ProgressBar loader;
    private ScrollView logScroll;
    private BtEngine engine;
    private String selMac = "";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 32, 24, 24);
        root.setBackgroundColor(Color.parseColor("#050510"));

        TextView title = new TextView(this);
        title.setText("BLUEJACK");
        title.setTextSize(28);
        title.setTextColor(Color.parseColor("#00BFFF"));
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 4);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("by Hussain | BT Dual Connect");
        sub.setTextSize(13);
        sub.setTextColor(Color.parseColor("#FF4444"));
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 0, 0, 24);
        root.addView(sub);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        scanBtn = new Button(this);
        scanBtn.setText("SCAN");
        scanBtn.setBackgroundColor(Color.parseColor("#0066CC"));
        scanBtn.setTextColor(Color.WHITE);
        scanBtn.setTypeface(Typeface.DEFAULT_BOLD);
        scanBtn.setPadding(16, 22, 16, 22);
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, -2, 1f);
        lp1.setMargins(0, 0, 8, 0);
        row.addView(scanBtn, lp1);

        connectBtn = new Button(this);
        connectBtn.setText("PAIR");
        connectBtn.setBackgroundColor(Color.parseColor("#CC2200"));
        connectBtn.setTextColor(Color.WHITE);
        connectBtn.setTypeface(Typeface.DEFAULT_BOLD);
        connectBtn.setEnabled(false);
        connectBtn.setPadding(16, 22, 16, 22);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, -2, 1f);
        lp2.setMargins(8, 0, 0, 0);
        row.addView(connectBtn, lp2);
        root.addView(row);

        loader = new ProgressBar(this);
        loader.setIndeterminate(true);
        loader.setVisibility(View.GONE);
        LinearLayout.LayoutParams lpP = new LinearLayout.LayoutParams(-1, -2);
        lpP.setMargins(0, 16, 0, 16);
        root.addView(loader, lpP);

        logScroll = new ScrollView(this);
        logScroll.setBackgroundColor(Color.BLACK);
        logScroll.setPadding(12, 12, 12, 12);
        LinearLayout.LayoutParams lpS = new LinearLayout.LayoutParams(-1, 0, 1f);
        lpS.setMargins(0, 12, 0, 0);
        logText = new TextView(this);
        logText.setTextColor(Color.parseColor("#00FF88"));
        logText.setTextSize(11);
        logText.setTypeface(Typeface.MONOSPACE);
        logScroll.addView(logText);
        root.addView(logScroll, lpS);

        setContentView(root);
        engine = new BtEngine(this);

        if (Build.VERSION.SDK_INT >= 23) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
        }
        scanBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { doScan(); }
        });
        connectBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { doConnect(); }
        });

        log("================================");
        log("  BLUEJACK v1.0 by Hussain");
        log("================================");
        log("");
        log("Android: " + Build.VERSION.RELEASE);
        log("Bluetooth: " + (engine.isBtOn() ? "ON" : "OFF"));
        log("Root: checking in background...");
        log("");
        log("Ready. Press SCAN.");

        // A root prompt can block while Magisk waits for a decision; keep it off the UI thread.
        new Thread(new Runnable() {
            @Override public void run() {
                final boolean rooted = engine.isRoot();
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (!isFinishing()) log("Root: " + (rooted ? "YES" : "NO"));
                    }
                });
            }
        }, "BlueJack-root-check").start();
    }

    void doScan() {
        log("> Loading paired Bluetooth devices...");
        scanBtn.setEnabled(false);
        loader.setVisibility(View.VISIBLE);
        engine.scan(new BtEngine.ScanCB() {
            public void onFound(final BluetoothDevice d) {
                runOnUiThread(new Runnable() {
                    public void run() {
                        String n = "Bluetooth device";
                        try { if (d.getName() != null) n = d.getName(); }
                        catch (SecurityException ignored) { }
                        log("[+] " + n + " " + d.getAddress());
                        selMac = d.getAddress();
                        connectBtn.setEnabled(true);
                    }
                });
            }
            public void done() {
                runOnUiThread(new Runnable() {
                    public void run() {
                        loader.setVisibility(View.GONE);
                        scanBtn.setEnabled(true);
                        log("> Scan complete.");
                    }
                });
            }
        });
    }

    void doConnect() {
        if (selMac.isEmpty()) {
            Toast.makeText(this, "Scan first!", Toast.LENGTH_SHORT).show();
            return;
        }
        log("");
        log("> Requesting Android pairing for: " + selMac);
        connectBtn.setEnabled(false);
        loader.setVisibility(View.VISIBLE);
        engine.connect(selMac, new BtEngine.ConnCB() {
            public void step(final String s) {
                runOnUiThread(new Runnable() { public void run() { log(s); } });
            }
            public void success() {
                runOnUiThread(new Runnable() {
                    public void run() {
                        log("> Pairing request sent. Confirm on the device if prompted.");
                        loader.setVisibility(View.GONE);
                        connectBtn.setEnabled(true);
                    }
                });
            }
            public void fail(final String e) {
                runOnUiThread(new Runnable() {
                    public void run() {
                        log("ERR: " + e);
                        loader.setVisibility(View.GONE);
                        connectBtn.setEnabled(true);
                    }
                });
            }
        });
    }

    void log(String m) {
        logText.append(m + "\n");
        logScroll.post(new Runnable() {
            public void run() { logScroll.fullScroll(View.FOCUS_DOWN); }
        });
    }
}
