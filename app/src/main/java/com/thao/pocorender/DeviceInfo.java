
package com.thao.pocorender;
import android.content.*; import android.os.*;
public class DeviceInfo {
  public static String json(Context c){
    Intent b=c.registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
    int level=b!=null?b.getIntExtra(BatteryManager.EXTRA_LEVEL,-1):-1;
    int scale=b!=null?b.getIntExtra(BatteryManager.EXTRA_SCALE,100):100;
    int temp=b!=null?b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,0):0;
    int status=b!=null?b.getIntExtra(BatteryManager.EXTRA_STATUS,-1):-1;
    PowerManager pm=(PowerManager)c.getSystemService(Context.POWER_SERVICE);
    int thermal=Build.VERSION.SDK_INT>=29?pm.getCurrentThermalStatus():-1;
    return "{\"batteryPct\":"+(level*100/Math.max(1,scale))+",\"batteryTempC\":"+(temp/10.0)+
      ",\"charging\":"+(status==BatteryManager.BATTERY_STATUS_CHARGING||status==BatteryManager.BATTERY_STATUS_FULL)+
      ",\"thermalStatus\":"+thermal+",\"model\":\""+Build.MODEL+"\"}";
  }
}
