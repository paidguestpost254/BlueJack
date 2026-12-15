package com.bluejack.app;

import android.content.Context;
import java.io.*;
import java.util.Random;

public class MacHacker {
    private Context ctx;
    public MacHacker(Context c){ ctx = c; }

    public String getMac(){
        try{
            Process p = Runtime.getRuntime().exec("su");
            OutputStream os = p.getOutputStream();
            os.write("cat /sys/class/net/wlan0/address\n".getBytes());
            os.flush();
            BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String mac = br.readLine();
            p.destroy();
            if(mac != null && mac.contains(":")) return mac.trim();
        }catch(Exception e){}
        return "00:00:00:00:00:00";
    }

    public String genSpoof(String orig){
        String[] p = orig.split(":");
        if(p.length < 6) return "AA:BB:CC:DD:EE:FF";
        Random r = new Random();
        StringBuilder sb = new StringBuilder();
        sb.append(p[0]).append(":").append(p[1]).append(":");
        for(int i = 0; i < 3; i++){
            if(i < 2) sb.append(":");
            int v = r.nextInt(256);
            String h = Integer.toHexString(v).toUpperCase();
            if(h.length() < 2) h = "0" + h;
            sb.append(h);
        }
        return sb.toString();
    }

    public boolean setMac(String mac){
        try{
            Process p = Runtime.getRuntime().exec("su");
            OutputStream os = p.getOutputStream();
            String cmd = "ip link set wlan0 down\n";
            cmd += "echo '" + mac + "' > /sys/class/net/wlan0/address\n";
            cmd += "ip link set wlan0 up\n";
            os.write(cmd.getBytes());
            os.flush();
            os.close();
            p.waitFor();
            p.destroy();
            return true;
        }catch(Exception e){ return false; }
    }
}
