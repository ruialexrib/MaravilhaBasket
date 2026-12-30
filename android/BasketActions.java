package pt.ruialexrib.maravilhabasket;

import java.util.*;

final class BasketActions {
 static final class Edit {
  final String id,name,previous;
  final boolean done;
  Edit(String id,boolean done,String name,String previous){
   this.id=id;this.done=done;this.name=name;this.previous=previous;
  }
  String operation(){return previous!=null?"editItem":name==null?"check":"removeItem";}
  Map<String,Object> fields(){
   Map<String,Object> result=new HashMap<>();
   result.put("id",id);
   if(previous!=null){result.put("previous",previous);result.put("name",name);return result;}
   result.put("done",done);
   if(name!=null){result.put("name",name);result.put("confirm",true);}
   return result;
  }
 }
 // Preserve a check before a removal because the server verifies the checked state.
 private final LinkedHashMap<String,Edit> pending=new LinkedHashMap<>();
 void check(String id,boolean done){pending.put("check:"+id,new Edit(id,done,null,null));}
 void remove(String id,boolean done,String name){pending.put("remove:"+id,new Edit(id,done,name,null));}
 void rename(String id,String previous,String name){
  String key="edit:"+id;
  Edit queued=pending.get(key);
  pending.put(key,new Edit(id,false,name,queued==null?previous:queued.previous));
 }
 boolean hasNext(){return !pending.isEmpty();}
 Edit next(){return pending.remove(pending.keySet().iterator().next());}
 void clear(){pending.clear();}

 static int compare(long x,long y,boolean oldest){
  if(x<0||y<0)return Boolean.compare(x<0,y<0);
  return oldest?Long.compare(x,y):Long.compare(y,x);
 }
 static <T> void move(List<T> rows,int from,int to){
  if(from!=to)rows.add(to,rows.remove(from));
 }
}
