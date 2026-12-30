
package com.thao.pocorender;
import android.app.Activity; import android.content.*; import android.os.*; import android.webkit.*; import android.widget.*; import android.view.*; import android.graphics.Color;
import java.io.*; import java.util.Base64;
public class MainActivity extends Activity {
  WebView web; TextView status; PowerManager.WakeLock wake;
  Handler ui=new Handler(Looper.getMainLooper());
  public class Bridge {
    @JavascriptInterface public void log(String m){ ui.post(()->status.setText(m)); }
    @JavascriptInterface public String deviceInfo(){ return DeviceInfo.json(MainActivity.this); }
    @JavascriptInterface public String saveFrame(String name,String dataUrl){
      try{ String b64=dataUrl.substring(dataUrl.indexOf(',')+1); byte[] png=Base64.getDecoder().decode(b64);
        File dir=new File(getExternalFilesDir(null),"frames"); dir.mkdirs();
        File f=new File(dir,name); try(FileOutputStream o=new FileOutputStream(f)){o.write(png);} return f.getAbsolutePath();
      }catch(Exception e){ return "ERR:"+e.getMessage(); } }
    @JavascriptInterface public String saveReport(String json){
      try{ File f=new File(getExternalFilesDir(null),"benchmark_report.json"); try(FileWriter o=new FileWriter(f)){o.write(json);} return f.getAbsolutePath(); }
      catch(Exception e){ return "ERR:"+e.getMessage(); } }
  }
  protected void onCreate(Bundle b){ super.onCreate(b);
    if(Build.VERSION.SDK_INT>=33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
    LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(Color.BLACK);
    status=new TextView(this); status.setTextColor(Color.WHITE); status.setTextSize(15); status.setPadding(24,24,24,12);
    status.setText("PocoRender v1 — loading scene…");
    LinearLayout row=new LinearLayout(this);
    Button bench=btn("▶ BENCHMARK 300f"), render=btn("🎬 RENDER+PNG 300f"), stop=btn("⏹ STOP");
    bench.setOnClickListener(v->start("benchmark")); render.setOnClickListener(v->start("render"));
    stop.setOnClickListener(v->{ web.evaluateJavascript("window.stopRender&&stopRender()",null); stopService(new Intent(this,RenderService.class)); releaseWake(); status.setText("Stopped."); });
    row.addView(bench); row.addView(render); row.addView(stop);
    web=new WebView(this); WebSettings s=web.getSettings();
    s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(true); s.setAllowContentAccess(true); s.setAllowFileAccessFromFileURLs(true); s.setAllowUniversalAccessFromFileURLs(true);
    web.setWebChromeClient(new WebChromeClient(){ public boolean onConsoleMessage(ConsoleMessage m){ ui.post(()->status.setText(m.message())); return true; }});
    web.addJavascriptInterface(new Bridge(),"AndroidBridge");
    root.addView(status); root.addView(row);
    root.addView(web,new LinearLayout.LayoutParams(-1,0,1));
    setContentView(root);
    web.loadUrl("file:///android_asset/render.html");
    ui.postDelayed(this::tick,1000);
  }
  Button btn(String t){ Button b=new Button(this); b.setText(t); b.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1)); return b; }
  void start(String mode){
    Intent i=new Intent(this,RenderService.class); if(Build.VERSION.SDK_INT>=26) startForegroundService(i); else startService(i);
    PowerManager pm=(PowerManager)getSystemService(POWER_SERVICE);
    wake=pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"PocoRender:render"); wake.acquire(30*60*1000L);
    status.setText("Running "+mode+"… keep app open, cooler on, plugged in.");
    web.evaluateJavascript("window.startRender&&startRender('"+mode+"')",null);
  }
  void releaseWake(){ if(wake!=null&&wake.isHeld()) wake.release(); }
  void tick(){ String info=DeviceInfo.json(this);
    web.evaluateJavascript("window.onDeviceInfo&&onDeviceInfo("+JSONObject.quote(info)+")",null);
    ui.postDelayed(this::tick,2000); }
  static class JSONObject{ static String quote(String s){ return "'"+s.replace("'","")+"'"; } }
  protected void onDestroy(){ releaseWake(); super.onDestroy(); }
}
