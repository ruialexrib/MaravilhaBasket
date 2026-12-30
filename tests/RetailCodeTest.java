package pt.ruialexrib.maravilhabasket;

import com.google.zxing.*;
import com.google.zxing.common.BitMatrix;

public class RetailCodeTest {
 public static void main(String[] args)throws Exception{
  RetailCode reader=new RetailCode();
  String[] codes={"3017620422003","96385074","036000291452","04252614"};
  BarcodeFormat[] formats={BarcodeFormat.EAN_13,BarcodeFormat.EAN_8,BarcodeFormat.UPC_A,BarcodeFormat.UPC_E};
  for(int i=0;i<codes.length;i++){
   int w=640,h=240;
   BitMatrix pixels=new MultiFormatWriter().encode(codes[i],formats[i],w,h);
   byte[] frame=new byte[w*h],rotated=new byte[w*h];
   for(int y=0;y<h;y++)for(int x=0;x<w;x++){
    frame[y*w+x]=rotated[x*h+h-y-1]=(byte)(pixels.get(x,y)?0:255);
   }
   String expected=i==3?"042100005264":codes[i];
   assert expected.equals(reader.decode(frame,w,h)):formats[i];
   assert expected.equals(reader.decode(rotated,h,w)):formats[i];
  }
  assert reader.decode(new byte[40000],200,200)==null;
  assert !RetailCode.valid("3017620422004")&&!RetailCode.valid("../lista");
  assert RetailCode.title("Leite","Milk","Marca,Outro","1 L").equals("Leite · Marca · 1 L");
  assert RetailCode.title("","Marca 400g","marca","400 g").equals("Marca 400g");
  assert RetailCode.title("","","Marca","20 g").isEmpty();
  System.out.println("Retail barcode tests passed");
 }
}
