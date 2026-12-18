package ir.darolfonoon.assistant;
import android.app.*;
import android.content.*;
import android.os.*;
import android.speech.tts.*;
import java.util.Locale;
import org.json.*;
public class ReminderReceiver extends BroadcastReceiver {
 public void onReceive(Context c,Intent in){
  int id=in.getIntExtra("id",-1);JSONArray a=Store.read(c);JSONObject t=Store.find(a,id);
  if(t==null||t.optBoolean("done")||t.optBoolean("fired"))return;
  Store.channel(c);
  String msg=t.optString("title");
  PendingIntent p=PendingIntent.getActivity(c,id,new Intent(c,MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  Notification n=new Notification.Builder(c,"reminders").setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("یادآوری منشی دارالفنون").setContentText(msg).setStyle(new Notification.BigTextStyle().bigText(msg)).setContentIntent(p).setAutoCancel(true).build();
  try{c.getSystemService(NotificationManager.class).notify(id,n);}catch(SecurityException e){return;}
  try{t.put("fired",true);Store.write(c,a);}catch(Exception e){}
  if(!c.getSharedPreferences("local",0).getBoolean("speak",true))return;
  PendingResult result=goAsync(); final TextToSpeech[] engine=new TextToSpeech[1]; final boolean[] ended={false};
  Handler h=new Handler(Looper.getMainLooper());
  Runnable stop=()->{if(!ended[0]){ended[0]=true;if(engine[0]!=null)engine[0].shutdown();result.finish();}};
  h.postDelayed(stop,8000);
  engine[0]=new TextToSpeech(c.getApplicationContext(),status->{h.post(()->{if(ended[0])return;if(status==TextToSpeech.SUCCESS){int lang=engine[0].setLanguage(new Locale("fa","IR"));Voice v=engine[0].getVoice();if(lang>=0&&v!=null&&!v.isNetworkConnectionRequired()){engine[0].setOnUtteranceProgressListener(new UtteranceProgressListener(){public void onStart(String s){} public void onDone(String s){h.post(stop);} public void onError(String s){h.post(stop);}});engine[0].speak("یادآوری: "+msg,TextToSpeech.QUEUE_FLUSH,null,"reminder");return;}}stop.run();});});
 }
}