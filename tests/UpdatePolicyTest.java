package pt.ruialexrib.maravilhabasket;

import java.io.*;
import java.net.URI;

public class UpdatePolicyTest {
 static final String HASH="sha256:ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";
 static UpdatePolicy build(String tag,String filename,long size)throws IOException{
  return new UpdatePolicy(tag,filename,1,size,HASH);
 }
 interface Attempt {void run()throws Exception;}
 static void reject(Attempt attempt)throws Exception{
  try{attempt.run();throw new AssertionError("Expected rejection");}catch(IOException expected){}
 }
 static void require(boolean ok){if(!ok)throw new AssertionError();}
 static void download(UpdatePolicy p,String data)throws Exception{
  p.download(new ByteArrayInputStream(data.getBytes("UTF-8")),new ByteArrayOutputStream());
 }
 public static void main(String[] args)throws Exception{
  URI repository=URI.create(UpdatePolicy.REPOSITORY), releases=URI.create(UpdatePolicy.RELEASES);
  require("https".equals(repository.getScheme())&&"github.com".equals(repository.getRawAuthority()));
  require("/ruialexrib/maravilha-basket".equals(repository.getRawPath()));
  require("https".equals(releases.getScheme())&&"api.github.com".equals(releases.getRawAuthority()));
  require("/repos/ruialexrib/maravilha-basket/releases/".equals(releases.getRawPath()));
  require(build("v2.22.1","MaravilhaBasket-2.22.1-release.apk",3).newerThan("2.22"));
  require(build("v2.22","MaravilhaBasket-2.22-release.apk",3).newerThan("2.21"));
  require(build("v2.21","MaravilhaBasket-2.21-release.apk",3).newerThan("2.20"));
  require(build("v2.20","MaravilhaBasket-2.20-release.apk",3).newerThan("2.19.1"));
  require(build("v2.19.1","MaravilhaBasket-2.19.1-release.apk",3).newerThan("2.19"));
  require(build("v2.18","MaravilhaBasket-2.18-release.apk",3).newerThan("2.17"));
  require(build("v2.17","MaravilhaBasket-2.17-release.apk",3).newerThan("2.16"));
  String name="MaravilhaBasket-2.10-release.apk";
  UpdatePolicy p=build("v2.10",name,3);
  require(p.newerThan("2.9"));
  UpdatePolicy next=build("v2.12","MaravilhaBasket-2.12-release.apk",3);
  require(next.newerThan("2.11")&&!next.newerThan("2.12"));
  require(!p.newerThan("2.10.0")&&!p.newerThan("2.11")&&!p.newerThan("3.0"));
  require(build("v2.10.1","MaravilhaBasket-2.10.1-release.apk",3).newerThan("2.10"));
  reject(()->build("v2.10-beta",name,3));
  reject(()->build("v2.10","app-debug.apk",3));
  reject(()->build("v2.11",name,3));
  reject(()->build("v2.10",name,UpdatePolicy.LIMIT+1));
  reject(()->new UpdatePolicy("v2.10",name,0,3,HASH));
  reject(()->new UpdatePolicy("v2.10",name,1,3,""));
  download(p,"abc");
  reject(()->download(p,"abd"));
  reject(()->download(p,"ab"));
  reject(()->download(p,"abcd"));
  String host="release-assets.githubusercontent.com";
  require(UpdatePolicy.allowedRedirect(URI.create("https"+"://"+host+"/file")));
  for(String url:new String[]{"http"+"://"+host,"https"+"://"+host+".example.org",
    "https"+"://user@"+host,"https"+"://"+host+":8443","/local"})
   require(!UpdatePolicy.allowedRedirect(URI.create(url)));
  System.out.println("Update policy checks passed");
 }
}
