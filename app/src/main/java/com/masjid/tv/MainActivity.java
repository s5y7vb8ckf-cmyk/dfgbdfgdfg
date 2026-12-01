package com.masjid.tv;
import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.webkit.WebView;

public class MainActivity extends Activity {
    WebView w;
    LocalRemote remote; android.media.MediaPlayer adhanPlayer;

    @Override
    public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        immersive();
        w = new WebView(this);
        w.getSettings().setJavaScriptEnabled(true);
        w.getSettings().setDomStorageEnabled(true);
        w.getSettings().setCacheMode(android.webkit.WebSettings.LOAD_DEFAULT);
        w.getSettings().setSupportZoom(false);
        w.getSettings().setBuiltInZoomControls(false);
        w.getSettings().setDisplayZoomControls(false);
        w.getSettings().setMediaPlaybackRequiresUserGesture(false);
        w.getSettings().setAllowFileAccessFromFileURLs(false);
        w.getSettings().setAllowUniversalAccessFromFileURLs(true);
        w.setWebChromeClient(new android.webkit.WebChromeClient());
        w.addJavascriptInterface(new LocationBridge(), "MosqueNative");
        w.setFocusable(true);
        w.setFocusableInTouchMode(true);
        setContentView(w);
        w.requestFocus();
        w.loadUrl("file:///android_asset/index.html");
    }

    public class LocationBridge {
        @android.webkit.JavascriptInterface public void startRemote(String config){runOnUiThread(()->{try{if(remote!=null)remote.close();remote=new LocalRemote(MainActivity.this,config);remote.start();w.evaluateJavascript("remoteAddress("+org.json.JSONObject.quote(remote.address())+","+org.json.JSONObject.quote(remote.qr())+")",null);}catch(Exception e){w.evaluateJavascript("remoteAddress('تعذر بدء الاتصال المحلي')",null);}});}
        @android.webkit.JavascriptInterface public void stopRemote(){if(remote!=null)remote.close();}
        @android.webkit.JavascriptInterface public void pickAdhan(boolean fajr){runOnUiThread(()->{try{android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT);i.setType("audio/*");i.addCategory(android.content.Intent.CATEGORY_OPENABLE);startActivityForResult(i,fajr?79:78);}catch(Exception ignored){}});}
        @android.webkit.JavascriptInterface public void playAdhan(boolean fajr,int volume){runOnUiThread(()->{try{java.io.File f=new java.io.File(getFilesDir(),fajr?"fajr-adhan":"adhan");if(!f.exists())return;if(adhanPlayer!=null)adhanPlayer.release();adhanPlayer=new android.media.MediaPlayer();adhanPlayer.setDataSource(f.getAbsolutePath());adhanPlayer.setVolume(volume/100f,volume/100f);adhanPlayer.setOnPreparedListener(android.media.MediaPlayer::start);adhanPlayer.prepareAsync();}catch(Exception ignored){}});}

        @android.webkit.JavascriptInterface public void keyboard(){runOnUiThread(()->{w.requestFocus();((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(w,android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);});}
        @android.webkit.JavascriptInterface public void hideKeyboard(){runOnUiThread(()->((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(w.getWindowToken(),0));}
        @android.webkit.JavascriptInterface public void bootEnabled(boolean enabled){getSharedPreferences("masjid",0).edit().putBoolean("boot",enabled).apply();}
        @android.webkit.JavascriptInterface public void copyBackup(String json){runOnUiThread(()->((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(android.content.ClipData.newPlainText("Masjid backup",json)));}
        @android.webkit.JavascriptInterface public void openUpdate(String url){if(url.startsWith("https://"))runOnUiThread(()->{try{startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse(url)));}catch(Exception ignored){}});}
        @android.webkit.JavascriptInterface public void pickBackground(){runOnUiThread(()->{try{android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(android.content.Intent.CATEGORY_OPENABLE);startActivityForResult(i,77);}catch(Exception ignored){}});}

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
    @Override protected void onActivityResult(int request,int result,android.content.Intent data){super.onActivityResult(request,result,data);if((request==78||request==79)&&result==RESULT_OK&&data!=null){try(java.io.InputStream in=getContentResolver().openInputStream(data.getData());java.io.FileOutputStream out=openFileOutput(request==79?"fajr-adhan":"adhan",MODE_PRIVATE)){byte[] b=new byte[8192];int n;long total=0;while((n=in.read(b))!=-1){total+=n;if(total>30000000)throw new java.io.IOException();out.write(b,0,n);}w.evaluateJavascript("remoteAddress('تم حفظ تسجيل الأذان')",null);}catch(Exception ignored){}return;}if(request==77&&result==RESULT_OK&&data!=null){try(java.io.InputStream in=getContentResolver().openInputStream(data.getData())){android.graphics.Bitmap b=android.graphics.BitmapFactory.decodeStream(in);if(b==null)return;int width=Math.min(1280,b.getWidth());android.graphics.Bitmap scaled=android.graphics.Bitmap.createScaledBitmap(b,width,Math.max(1,b.getHeight()*width/b.getWidth()),true);java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG,75,out);String value="data:image/jpeg;base64,"+android.util.Base64.encodeToString(out.toByteArray(),android.util.Base64.NO_WRAP);w.evaluateJavascript("receiveBackground("+org.json.JSONObject.quote(value)+")",null);}catch(Exception ignored){}}}
    @Override protected void onDestroy(){if(remote!=null)remote.close();if(adhanPlayer!=null)adhanPlayer.release();super.onDestroy();}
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
            w.requestFocus();
            // Keep focus on WebView and route Android remote keys directly to
            // the app navigation function. X96 boxes may expose alternate keycodes.
            String js = "if(typeof remoteKey==='function'){remoteKey("+org.json.JSONObject.quote(key)+");}";
            w.evaluateJavascript(js, null);
            return true;
        }
        return false;
    }

    private String normalizeRemoteKey(int k){
        switch(k){
            case KeyEvent.KEYCODE_MENU:
            case KeyEvent.KEYCODE_SETTINGS:
                return "Menu";
            case KeyEvent.KEYCODE_BACK:
                return "Back";
            case KeyEvent.KEYCODE_DPAD_UP:
            case 103: case 268:
                return "ArrowUp";
            case KeyEvent.KEYCODE_DPAD_DOWN:
            case 108: case 269:
                return "ArrowDown";
            case KeyEvent.KEYCODE_DPAD_LEFT:
            case 105: case 270:
                return "ArrowLeft";
            case KeyEvent.KEYCODE_DPAD_RIGHT:
            case 106: case 271:
                return "ArrowRight";
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
            case KeyEvent.KEYCODE_BUTTON_A:
            case KeyEvent.KEYCODE_SPACE:
            case 28: case 272:
                return "Enter";
            default:
                return null;
        }
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e){
        String key=normalizeRemoteKey(e.getKeyCode());
        if(key!=null){
            if(e.getAction()==KeyEvent.ACTION_DOWN){
                sendRemoteKey(key);
                return true;
            }
            if(e.getAction()==KeyEvent.ACTION_UP) return true;
        }
        return super.dispatchKeyEvent(e);
    }
}
