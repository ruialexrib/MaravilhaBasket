package pt.ruialexrib.maravilhabasket;

import java.io.*;
import java.net.*;
import org.json.*;

final class ProductLookup {
 private static String text(JSONObject obj,String key){
  Object value=obj.opt(key);
  return value instanceof String?(String)value:"";
 }
 static String parse(String json)throws JSONException{
  JSONObject response=new JSONObject(json);
  if(response.optInt("status",-1)==0)return "";
  JSONObject item=response.getJSONObject("product");
  return RetailCode.title(text(item,"product_name_pt"),text(item,"product_name"),text(item,"brands"),text(item,"quantity"));
 }
 static String find(String code)throws IOException,JSONException{
  if(!RetailCode.valid(code))throw new IOException();
  URL url=new URL("https://world.openfoodfacts.org/api/v2/product/"+code+".json?fields=product_name_pt,product_name,brands,quantity");
  HttpURLConnection c=(HttpURLConnection)url.openConnection();
  try{
   c.setConnectTimeout(6000);c.setReadTimeout(7000);
   c.setUseCaches(false);c.setInstanceFollowRedirects(false);
   c.setRequestProperty("User-Agent","MaravilhaBasket/2.22.1 (https://github.com/ruialexrib/maravilha-basket)");
   int status=c.getResponseCode();
   if(status==404)return "";
   if(status!=200)throw new IOException();
   try(Reader input=new InputStreamReader(c.getInputStream(),"UTF-8")){
    char[] buffer=new char[2048];StringBuilder body=new StringBuilder();int n;
    while((n=input.read(buffer))!=-1){
     if(body.length()+n>65536)throw new IOException();
     body.append(buffer,0,n);
    }
    return parse(body.toString());
   }
  }finally{c.disconnect();}
 }
}
