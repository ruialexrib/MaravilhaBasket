package pt.ruialexrib.maravilhabasket;

import android.app.Application;
import android.content.*;
import com.google.firebase.*;
import com.google.firebase.messaging.FirebaseMessaging;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.util.concurrent.TimeUnit;
import com.google.android.gms.tasks.Tasks;

public final class BasketApp extends Application {
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("basket_cloudflare24",0);}
 static synchronized FirebaseApp init(Context c,JSONObject cfg)throws Exception{
  FirebaseOptions options=new FirebaseOptions.Builder().setApplicationId(cfg.getString("appId"))
   .setApiKey(cfg.getString("apiKey")).setProjectId(cfg.getString("project"))
   .setGcmSenderId(cfg.getString("sender")).build();
  if(!FirebaseApp.getApps(c).isEmpty()){
   FirebaseApp existing=FirebaseApp.getInstance();
   if(existing.getOptions().equals(options))return existing;
   throw new IOException("project");
  }
  return FirebaseApp.initializeApp(c.getApplicationContext(),options);
 }
 @Override public void onCreate(){
  super.onCreate();
  SharedPreferences p=prefs(this);
  if(p.getBoolean("alerts",false)){
   try{init(this,new JSONObject(p.getString("pushConfig","")));}catch(Exception ignored){}
  }
 }
 static String token(Context c,JSONObject cfg)throws Exception{
  init(c,cfg);
  return Tasks.await(FirebaseMessaging.getInstance().getToken(),20,TimeUnit.SECONDS);
 }
 static void clear(Context c){
  prefs(c).edit().remove("alerts").remove("pushConfig").remove("recipient").remove("lastPush").commit();
  FamilyAlerts.clear(c);
  if(!FirebaseApp.getApps(c).isEmpty())FirebaseMessaging.getInstance().setAutoInitEnabled(false);
 }
 static String recipient(String id)throws Exception{
  byte[] digest=java.security.MessageDigest.getInstance("SHA-256").digest(id.getBytes("UTF-8"));
  StringBuilder out=new StringBuilder();
  for(byte b:digest)out.append(String.format(java.util.Locale.ROOT,"%02x",b&255));
  return out.toString();
 }
 static void refresh(Context c,String token){
  SharedPreferences p=prefs(c);
  if(!p.getBoolean("alerts",false))return;
  try{
   java.security.KeyStore ks=java.security.KeyStore.getInstance("AndroidKeyStore");ks.load(null);
   javax.crypto.SecretKey key=(javax.crypto.SecretKey)ks.getKey("mb21",null);
   String endpoint=ServerAddress.normalize(Main.readProtected(p,key,"endpoint",""));
   String session=Main.readProtected(p,key,"session","");
   String id=Main.readProtected(p,key,"id","");
   if(session.isEmpty()||!recipient(id).equals(p.getString("recipient","")))return;
   HttpURLConnection conn=(HttpURLConnection)new URL(endpoint).openConnection();
   try{
    conn.setConnectTimeout(5000);conn.setReadTimeout(7000);conn.setInstanceFollowRedirects(false);
    conn.setRequestMethod("POST");conn.setDoOutput(true);conn.setRequestProperty("X-Device",session);
    conn.setRequestProperty("Content-Type","application/json");
    try(OutputStream output=conn.getOutputStream()){
     output.write(new JSONObject().put("op","push").put("destination",token).toString().getBytes("UTF-8"));
    }
    conn.getResponseCode();
   }finally{conn.disconnect();}
  }catch(Exception ignored){}
 }
}
