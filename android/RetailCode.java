package pt.ruialexrib.maravilhabasket;

import com.google.zxing.*;
import com.google.zxing.common.HybridBinarizer;
import java.util.*;

final class RetailCode {
 private final MultiFormatReader reader=new MultiFormatReader();
 RetailCode(){
  Map<DecodeHintType,Object> hints=new EnumMap<>(DecodeHintType.class);
  hints.put(DecodeHintType.POSSIBLE_FORMATS,Arrays.asList(BarcodeFormat.EAN_13,BarcodeFormat.EAN_8,BarcodeFormat.UPC_A,BarcodeFormat.UPC_E));
  hints.put(DecodeHintType.TRY_HARDER,true);
  reader.setHints(hints);
 }
 String decode(byte[] yuv,int w,int h){
  if(w<=0||h<=0||yuv.length<w*h)return null;
  String normal=read(new PlanarYUVLuminanceSource(yuv,w,h,0,0,w,h,false));
  if(normal!=null)return normal;
  // Portrait sensors can deliver sideways frames. Rotate only the central strip.
  int rows=Math.min(160,w);
  byte[] strip=new byte[h*rows];
  for(int x=0;x<rows;x++)for(int y=0;y<h;y++)strip[x*h+y]=yuv[y*w+(w-rows)/2+x];
  return read(new PlanarYUVLuminanceSource(strip,h,rows,0,0,h,rows,false));
 }
 private String read(LuminanceSource source){
  try{
   Result result=reader.decodeWithState(new BinaryBitmap(new HybridBinarizer(source)));
   String code=result.getText();
   if(result.getBarcodeFormat()==BarcodeFormat.UPC_E)
    code=com.google.zxing.oned.UPCEReader.convertUPCEtoUPCA(code);
   return valid(code)?code:null;
  }catch(NotFoundException e){return null;}
  finally{reader.reset();}
 }
 static boolean valid(String code){
  if(code==null||!code.matches("[0-9]{8}|[0-9]{12,13}"))return false;
  int sum=0;
  for(int i=code.length()-1,j=0;i>=0;i--,j++)sum+=(code.charAt(i)-'0')*(j%2==0?1:3);
  return sum%10==0;
 }
 static String clean(String s){
  return s.replaceAll("[\\p{Cntrl}\\p{Cf}\\s]+"," ").trim();
 }
 static String title(String pt,String name,String brand,String size){
  String result=clean(pt);
  if(result.isEmpty())result=clean(name);
  if(result.isEmpty())return "";
  for(String part:new String[]{clean(brand.split(",",2)[0]),clean(size)}){
   if(!part.isEmpty()&&!result.toLowerCase(Locale.ROOT).replace(" ","").contains(part.toLowerCase(Locale.ROOT).replace(" ",""))&&result.length()+part.length()+3<=120)
    result+=" · "+part;
  }
  if(result.length()<=120)return result;
  return result.substring(0,Character.isHighSurrogate(result.charAt(119))?119:120).trim();
 }
}
