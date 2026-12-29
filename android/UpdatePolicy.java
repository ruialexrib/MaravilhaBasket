package pt.ruialexrib.maravilhabasket;

import java.io.*;
import java.net.URI;
import java.security.MessageDigest;
import java.util.Locale;

final class UpdatePolicy {
 static final String APP="pt.ruialexrib.maravilhabasket";
 static final String REPOSITORY="https://github.com/ruialexrib/maravilha-basket";
 static final String RELEASES="https://api.github.com/repos/ruialexrib/maravilha-basket/releases/";
 static final int LIMIT=64*1024*1024;
 final String version,digest;
 final long id,size;

 UpdatePolicy(String tag,String name,long id,long size,String digest) throws IOException {
  if(!tag.startsWith("v")||!valid(tag.substring(1)))throw new IOException();
  version=tag.substring(1);
  if(!name.equals("MaravilhaBasket-"+version+"-release.apk")||id<=0||size<=0||size>LIMIT||
     !digest.matches("sha256:[a-f0-9]{64}"))throw new IOException();
  this.id=id;this.size=size;this.digest=digest;
 }

 private static boolean valid(String version){
  return version.matches("[0-9]{1,9}([.][0-9]{1,9}){1,3}");
 }

 boolean newerThan(String current){
  if(current==null||!valid(current))return false;
  String[] a=version.split("[.]"),b=current.split("[.]");
  for(int i=0;i<Math.max(a.length,b.length);i++){
   int x=i<a.length?Integer.parseInt(a[i]):0,y=i<b.length?Integer.parseInt(b[i]):0;
   if(x!=y)return x>y;
  }
  return false;
 }

 static boolean allowedRedirect(URI uri){
  return "https".equals(uri.getScheme())&&uri.getRawUserInfo()==null&&uri.getPort()==-1&&
   ("release-assets.githubusercontent.com".equals(uri.getRawAuthority())||
    "objects.githubusercontent.com".equals(uri.getRawAuthority()));
 }

 void download(InputStream in,OutputStream out)throws Exception{
  MessageDigest hash=MessageDigest.getInstance("SHA-256");
  byte[] buf=new byte[32768];long count=0;
  for(int n;(n=in.read(buf))!=-1;){
   count+=n;
   if(count>size||Thread.currentThread().isInterrupted())throw new IOException();
   hash.update(buf,0,n);out.write(buf,0,n);
  }
  StringBuilder actual=new StringBuilder("sha256:");
  for(byte b:hash.digest())actual.append(String.format(Locale.ROOT,"%02x",b&255));
  if(count!=size||!digest.equals(actual.toString()))throw new IOException();
 }
}
