package pt.ruialexrib.maravilhabasket;

import java.net.URI;
import java.util.Locale;

final class ServerAddress {
 static String normalize(String s) {
  String raw=s.trim();
  URI uri=URI.create(raw.contains("://")?raw:"https://"+raw);
  String host=uri.getHost(), path=uri.getRawPath();
  if(!"https".equalsIgnoreCase(uri.getScheme())||host==null||host.length()>253||
     !host.matches("[A-Za-z0-9.-]+[.][A-Za-z]{2,63}")||uri.getRawUserInfo()!=null||
     uri.getPort()!=-1||!host.equalsIgnoreCase(uri.getRawAuthority())||
     uri.getRawQuery()!=null||uri.getRawFragment()!=null||
     !("".equals(path)||"/".equals(path)||"/lista".equals(path)||"/lista/".equals(path)))
    throw new IllegalArgumentException();
  return "https://"+host.toLowerCase(Locale.ROOT)+"/lista";
 }
}
