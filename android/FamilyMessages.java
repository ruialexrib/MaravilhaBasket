package pt.ruialexrib.maravilhabasket;

import android.content.SharedPreferences;
import com.google.firebase.messaging.*;
import java.util.Map;

public final class FamilyMessages extends FirebaseMessagingService {
 @Override public void onNewToken(String token){BasketApp.refresh(this,token);}
 @Override public void onMessageReceived(RemoteMessage message){
  SharedPreferences p=BasketApp.prefs(this);
  Map<String,String> data=message.getData();
  String id=message.getMessageId();
  if(!p.getBoolean("alerts",false)||id==null||id.equals(p.getString("lastPush",""))||
     !p.getString("recipient","").equals(data.get("recipient")))return;
  try{
   int added=Integer.parseInt(data.get("added")),finished=Integer.parseInt(data.get("finished"));
   if(added>0)FamilyAlerts.show(this,FamilyAlerts.SUMMARY,"Lista da família",
    added==1?"Foi adicionado um artigo ao cesto.":"Foram adicionados "+added+" artigos ao cesto.");
   if(finished>0)FamilyAlerts.show(this,FamilyAlerts.PURCHASE,finished==1?"Compra concluída":"Compras concluídas",
    finished==1?"Foi concluída uma compra da família.":"Foram concluídas "+finished+" compras da família.");
   p.edit().putString("lastPush",id).apply();
  }catch(NumberFormatException ignored){}
 }
}
