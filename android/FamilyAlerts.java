package pt.ruialexrib.maravilhabasket;

import android.app.*;
import android.content.*;
import android.os.Build;

final class FamilyAlerts {
 static final int PERMISSION=37;
 static final String CHANNEL="family_updates";
 static final int SUMMARY=2301,PURCHASE=2302,TEST=2303;
 static boolean allowed(Context c){
  if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=0)return false;
  NotificationManager manager=c.getSystemService(NotificationManager.class);
  NotificationChannel channel=manager.getNotificationChannel(CHANNEL);
  return manager.areNotificationsEnabled()&&(channel==null||channel.getImportance()!=NotificationManager.IMPORTANCE_NONE);
 }
 static void channels(Context c){
  NotificationChannel channel=new NotificationChannel(CHANNEL,"Atividade da família",NotificationManager.IMPORTANCE_DEFAULT);
  channel.setDescription("Resumo dos artigos adicionados e compras concluídas noutros dispositivos.");
  channel.enableVibration(true);
  c.getSystemService(NotificationManager.class).createNotificationChannel(channel);
 }
 static Notification.Builder base(Context c,String channel){
  Intent open=new Intent(c,Main.class).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);
  return new Notification.Builder(c,channel)
   .setSmallIcon(c.getResources().getIdentifier("notify_basket","drawable",c.getPackageName()))
   .setColor(0xff095842).setVisibility(Notification.VISIBILITY_PRIVATE)
   .setContentIntent(PendingIntent.getActivity(c,0,open,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
 }
 static boolean show(Context c,int id,String title,String text){
  channels(c);
  if(!allowed(c))return false;
  Notification notification=base(c,CHANNEL).setContentTitle(title).setContentText(text)
   .setStyle(new Notification.BigTextStyle().bigText(text)).setAutoCancel(true)
   .setLocalOnly(false).setCategory(Notification.CATEGORY_EVENT).build();
  c.getSystemService(NotificationManager.class).notify(id,notification);
  return true;
 }
 static void test(Main host){
  if(!show(host,TEST,"MaravilhaBasket","Notificação de teste. Os avisos da família estão disponíveis neste telemóvel."))
   host.note("Permite as notificações nas definições do Android.");
 }
 static void clear(Context c){
  NotificationManager manager=c.getSystemService(NotificationManager.class);
  for(int id:new int[]{SUMMARY,PURCHASE,TEST})manager.cancel(id);
 }
}
