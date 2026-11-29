package com.masjid.tv;
import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.webkit.WebView;

public class MainActivity extends Activity {
    WebView w;

    @Override
    public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        immersive();
        w = new WebView(this);
        w.getSettings().setJavaScriptEnabled(true);
        w.getSettings().setDomStorageEnabled(true);
        w.getSettings().setMediaPlaybackRequiresUserGesture(false);
        w.getSettings().setAllowFileAccessFromFileURLs(false);
        w.getSettings().setAllowUniversalAccessFromFileURLs(true);
        w.addJavascriptInterface(new LocationBridge(), "MosqueNative");
        w.setFocusable(true);
        w.setFocusableInTouchMode(true);
        setContentView(w);
        w.requestFocus();
        w.loadUrl("file:///android_asset/index.html");
    }

    public class LocationBridge {
        @android.webkit.JavascriptInterface public void locate(){runOnUiThread(new Runnable(){ @Override public void run(){ requestMosqueLocation(); } });}
    }
    void requestMosqueLocation(){
        if(checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)!=android.content.pm.PackageManager.PERMISSION_GRANTED && checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)!=android.content.pm.PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION,android.Manifest.permission.ACCESS_COARSE_LOCATION},42);return;}
        try{
            android.location.LocationManager lm=(android.location.LocationManager)getSystemService(LOCATION_SERVICE);
            String provider=lm.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER)&&checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)==android.content.pm.PackageManager.PERMISSION_GRANTED?android.location.LocationManager.GPS_PROVIDER:android.location.LocationManager.NETWORK_PROVIDER;
            if(!lm.isProviderEnabled(provider)){w.evaluateJavascript("locationError()",null);return;}
            lm.requestSingleUpdate(provider,new android.location.LocationListener(){public void onLocationChanged(android.location.Location l){w.evaluateJavascript("receiveLocation("+l.getLatitude()+","+l.getLongitude()+","+l.getAccuracy()+")",null);} public void onStatusChanged(String p,int s,Bundle b){} public void onProviderEnabled(String p){} public void onProviderDisabled(String p){w.evaluateJavascript("locationError()",null);}},getMainLooper());
        }catch(Exception e){w.evaluateJavascript("locationError()",null);}
    }
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==42){if(checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)==android.content.pm.PackageManager.PERMISSION_GRANTED||checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)==android.content.pm.PackageManager.PERMISSION_GRANTED)requestMosqueLocation();else w.evaluateJavascript("locationError()",null);}}
    void immersive(){
        getWindow().getDecorView().setSystemUiVisibility(5894);
    }

    @Override
    public void onWindowFocusChanged(boolean f){
        super.onWindowFocusChanged(f);
        if(f) immersive();
    }

    private boolean sendRemoteKey(String key){
        if(w!=null){
            w.evaluateJavascript("remoteKey('"+key+"')", null);
            return true;
        }
        return false;
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e){
        int k=e.getKeyCode();
        if(e.getAction()==KeyEvent.ACTION_DOWN){
            switch(k){
                case KeyEvent.KEYCODE_MENU:
                    return sendRemoteKey("Menu");
                case KeyEvent.KEYCODE_BACK:
                    return sendRemoteKey("Back");
                case KeyEvent.KEYCODE_DPAD_UP:
                    return sendRemoteKey("ArrowUp");
                case KeyEvent.KEYCODE_DPAD_DOWN:
                    return sendRemoteKey("ArrowDown");
                case KeyEvent.KEYCODE_DPAD_LEFT:
                    return sendRemoteKey("ArrowLeft");
                case KeyEvent.KEYCODE_DPAD_RIGHT:
                    return sendRemoteKey("ArrowRight");
                case KeyEvent.KEYCODE_DPAD_CENTER:
                case KeyEvent.KEYCODE_ENTER:
                case KeyEvent.KEYCODE_NUMPAD_ENTER:
                    return sendRemoteKey("Enter");
            }
        }
        return super.dispatchKeyEvent(e);
    }
}
