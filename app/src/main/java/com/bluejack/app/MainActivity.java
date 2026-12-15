package com.bluejack.app;

import android.app.Activity;
import android.Manifest;
import android.bluetooth.BluetoothDevice;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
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
        setContentView(R.layout.main);

        logText = (TextView) findViewById(R.id.logText);
        scanBtn = (Button) findViewById(R.id.scanBtn);
        connectBtn = (Button) findViewById(R.id.connectBtn);
        loader = (ProgressBar) findViewById(R.id.loader);
        logScroll = (ScrollView) findViewById(R.id.logScroll);

        engine = new BtEngine(this);

        if(Build.VERSION.SDK_INT >= 23){
            requestPermissions(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION
            }, 100);
        }

        scanBtn.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ doScan(); }
        });
        connectBtn.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ doConnect(); }
        });

        log("================================");
        log("  BLUEJACK v1.0 by Hussain");
        log("  Dangerous BT Hack Tool");
        log("================================");
        log("");
        log("Android: " + Build.VERSION.RELEASE);
        log("Root: " + (engine.isRoot() ? "YES" : "NO"));
        log("BT:   " + (engine.isBtOn() ? "ON" : "OFF"));
        log("");
        log("Ready. Press SCAN.");
    }

    void doScan(){
        log("> Scanning...");
        scanBtn.setEnabled(false);
        loader.setVisibility(View.VISIBLE);
        engine.scan(new BtEngine.ScanCB(){
            public void onFound(final BluetoothDevice d){
                runOnUiThread(new Runnable(){
                    public void run(){
                        String n = d.getName() != null ? d.getName() : "?";
                        log("[+] " + n + " " + d.getAddress());
                        selMac = d.getAddress();
                        connectBtn.setEnabled(true);
                    }
                });
            }
            public void done(){
                runOnUiThread(new Runnable(){
                    public void run(){
                        loader.setVisibility(View.GONE);
                        scanBtn.setEnabled(true);
                        log("> Done.");
                    }
                });
            }
        });
    }

    void doConnect(){
        if(selMac.isEmpty()){
            Toast.makeText(this,"Scan first!",Toast.LENGTH_SHORT).show();
            return;
        }
        log("");
        log("> Connecting: " + selMac);
        connectBtn.setEnabled(false);
        loader.setVisibility(View.VISIBLE);
        engine.connect(selMac, new BtEngine.ConnCB(){
            public void step(final String s){
                runOnUiThread(new Runnable(){public void run(){log(s);}});
            }
            public void success(){
                runOnUiThread(new Runnable(){public void run(){
                    log("");
                    log("*** CONNECTED! ***");
                    loader.setVisibility(View.GONE);
                    connectBtn.setEnabled(true);
                }});
            }
            public void fail(final String e){
                runOnUiThread(new Runnable(){public void run(){
                    log("ERR: " + e);
                    loader.setVisibility(View.GONE);
                    connectBtn.setEnabled(true);
                }});
            }
        });
    }

    void log(String m){
        logText.append(m + "\n");
        logScroll.post(new Runnable(){
            public void run(){logScroll.fullScroll(View.FOCUS_DOWN);}
        });
    }
}
