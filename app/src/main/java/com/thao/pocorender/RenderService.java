
package com.thao.pocorender;
import android.app.*; import android.content.Intent; import android.os.*;
public class RenderService extends Service {
  public IBinder onBind(Intent i){ return null; }
  public int onStartCommand(Intent i,int f,int id){
    String ch="render"; NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
    if(Build.VERSION.SDK_INT>=26) nm.createNotificationChannel(new NotificationChannel(ch,"Render",NotificationManager.IMPORTANCE_LOW));
    Notification n=new Notification.Builder(this,ch).setContentTitle("PocoRender rendering")
      .setContentText("GPU render running — cooler on, plugged in").setSmallIcon(android.R.drawable.stat_sys_download).build();
    if(Build.VERSION.SDK_INT>=29) startForeground(1,n,android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
    else startForeground(1,n);
    return START_STICKY;
  }
}
