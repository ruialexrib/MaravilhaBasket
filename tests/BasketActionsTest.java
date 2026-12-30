package pt.ruialexrib.maravilhabasket;

import java.util.*;

public class BasketActionsTest {
 public static void main(String[] args){
  List<String> rows=new ArrayList<>(Arrays.asList("a","b","c","d"));
  BasketActions.move(rows,0,3);
  assert rows.equals(Arrays.asList("b","c","d","a"));
  BasketActions.move(rows,3,1);
  assert rows.equals(Arrays.asList("b","a","c","d"));
  for(boolean oldest:new boolean[]{true,false}){
   List<Long> times=new ArrayList<>(Arrays.asList(-1L,5L,2L,5L,-1L));
   times.sort((a,b)->BasketActions.compare(a,b,oldest));
   assert times.equals(oldest?Arrays.asList(2L,5L,5L,-1L,-1L):Arrays.asList(5L,5L,2L,-1L,-1L));
  }
  BasketActions queue=new BasketActions();
  assert BasketActions.validAmount("0.001")&&BasketActions.validAmount("99999.999");
  for(String bad:new String[]{"","0","0.0","0.0001","-1","1.2.3","100000","NaN"})assert !BasketActions.validAmount(bad);
  assert BasketActions.step("1.25",1).equals("2.25")&&BasketActions.step("1",-1)==null;
  queue.defer("a",true,"Milk","old");
  queue.defer("b",false,"Tea","");
  assert !queue.hasNext()&&queue.hidden("a")&&queue.deferredCount()==2;
  queue.undo();queue.commitRemovals();
  assert !queue.hasNext()&&!queue.hidden("a");
  queue.save("a","Milk","Milk 1","old","new");
  queue.save("a","Milk 1","Milk 2","new","last");
  queue.defer("a",true,"Milk 2","last");queue.commitRemovals();
  BasketActions.Edit saved=queue.next();
  assert saved.operation().equals("saveItem")&&saved.before.equals("old")&&saved.details.equals("last");
  assert queue.next().fields().get("before").equals("last");
  queue.rename("a","Milk","Milk 1");
  queue.rename("a","Milk 1","Milk 2");
  queue.check("a",true);
  queue.remove("a",true,"Milk 2");
  BasketActions.Edit rename=queue.next();
  assert rename.operation().equals("editItem")&&rename.fields().get("previous").equals("Milk");
  assert rename.fields().get("name").equals("Milk 2");
  assert queue.next().operation().equals("check");
  assert queue.next().operation().equals("removeItem");
  queue.check("a",true);
  queue.check("b",true);
  queue.check("a",false);
  queue.remove("a",false,"Tea");
  queue.remove("c",true,"Coffee");
  assert !queue.next().done;
  assert queue.next().id.equals("b");
  BasketActions.Edit deletion=queue.next();
  assert deletion.name.equals("Tea")&&!deletion.done&&deletion.id.equals("a");
  assert deletion.fields().get("confirm").equals(true);
  assert queue.next().id.equals("c")&&!queue.hasNext();
  for(int i=0;i<1000;i++)queue.check("same",i%2==0);
  assert !queue.next().done&&!queue.hasNext();
  System.out.println("Basket sorting and queued edits passed");
 }
}
