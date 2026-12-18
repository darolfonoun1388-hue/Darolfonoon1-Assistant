package ir.darolfonoon.assistant;
import android.app.*;
import android.content.*;
import android.os.Build;
import org.json.*;
class Store {
 static JSONArray read(Context c) {try{return new JSONArray(c.getSharedPreferences("local",0).getString("tasks","[]"));}catch(Exception e){return new JSONArray();}}
 static void write(Context c,JSONArray a){c.getSharedPreferences("local",0).edit().putString("tasks",a.toString()).commit();}
 static PendingIntent pi(Context c,int id){return PendingIntent.getBroadcast(c,id,new Intent(c,ReminderReceiver.class).putExtra("id",id),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 static void schedule(Context c,JSONObject t){long when=t.optLong("when"); if(when<=0||t.optBoolean("done")||t.optBoolean("fired"))return; AlarmManager a=c.getSystemService(AlarmManager.class); PendingIntent p=pi(c,t.optInt("id")); long at=Math.max(System.currentTimeMillis()+1000,when); try{if(Build.VERSION.SDK_INT<31||a.canScheduleExactAlarms())a.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,p);else a.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,p);}catch(SecurityException e){a.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,p);}}
 static void cancel(Context c,int id){c.getSystemService(AlarmManager.class).cancel(pi(c,id));c.getSystemService(NotificationManager.class).cancel(id);}
 static JSONObject find(JSONArray a,int id){for(int i=0;i<a.length();i++){JSONObject t=a.optJSONObject(i);if(t!=null&&t.optInt("id")==id)return t;}return null;}
 static int next(Context c){android.content.SharedPreferences p=c.getSharedPreferences("local",0);int id=p.getInt("next",1);p.edit().putInt("next",id+1).commit();return id;}
 static void channel(Context c){NotificationChannel n=new NotificationChannel("reminders","یادآوری‌ها",NotificationManager.IMPORTANCE_HIGH);n.enableVibration(true);c.getSystemService(NotificationManager.class).createNotificationChannel(n);}
}