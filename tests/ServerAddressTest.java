package pt.ruialexrib.maravilhabasket;
public class ServerAddressTest {
 public static void main(String[] args) {
  String expected="https://basket.example.org/lista";
  for(String value:new String[]{"basket.example.org","HTTPS://Basket.example.org/","https://basket.example.org/lista/","https://basket.example.org/lista"," basket.example.org/lista "})
   if(!ServerAddress.normalize(value).equals(expected))throw new AssertionError(value);
  for(String value:new String[]{"","http://basket.example.org","file:///tmp/private","https://a@basket.example.org","https://basket.example.org?token=hidden","basket.example.org:80","localhost","127.0.0.1","https://basket.example.org/a","https://basket.example.org/#test","https://bad.example.org%2f@basket.example.org","https://basket.example.org:443/lista"}){
   try{ServerAddress.normalize(value);throw new AssertionError(value);}catch(IllegalArgumentException expectedError){}
  }
  System.out.println("17 address checks passed");
 }
}
