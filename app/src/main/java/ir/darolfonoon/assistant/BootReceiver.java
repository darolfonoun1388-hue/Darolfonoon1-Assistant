package ir.darolfonoon.assistant;
import android.content.*;
import org.json.*;
public class BootReceiver extends BroadcastReceiver { public void onReceive(Context c,Intent i){JSONArray a=Store.read(c);for(int k=0;k<a.length();k++){JSONObject t=a.optJSONObject(k);if(t!=null)Store.schedule(c,t);}} }