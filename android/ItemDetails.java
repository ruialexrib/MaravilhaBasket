package pt.ruialexrib.maravilhabasket;

import org.json.*;

final class ItemDetails {
 static final String[] UNITS={"un","kg","g","L","mL","emb","cx","dúzia"};
 static String raw(JSONObject item){return item.isNull("details")?"":item.optString("details");}
 static JSONArray details(JSONObject item){
  try{return new JSONArray(item.getString("details"));}catch(Exception ignored){return new JSONArray();}
 }
 static String summary(JSONObject item){
  JSONArray d=details(item);
  if(d.length()!=3)return "";
  return d.optString(0).replace('.',',')+" "+d.optString(1)+(d.optString(2).isEmpty()?"":" · "+d.optString(2));
 }
}
