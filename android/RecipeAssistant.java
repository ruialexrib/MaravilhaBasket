package pt.ruialexrib.maravilhabasket;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import java.util.*;
import org.json.*;

final class RecipeAssistant {
 private final Main host;
 private AlertDialog waiting;
 private EditText dishField;

 boolean acceptsVoice(){return dishField!=null&&dishField.isAttachedToWindow()&&host.canAdd();}
 void dictated(ArrayList<String> results){
  if(!acceptsVoice())return;
  String first=results==null||results.isEmpty()?null:results.get(0);
  String text=first==null?"":first.replaceAll("\\s+"," ").trim();
  if(text.isEmpty()){host.note("Não percebi o prato. Tenta novamente.");return;}
  if(text.length()>120){dishField.setError("Diz um prato com até 120 caracteres.");return;}
  dishField.setText(text);dishField.setSelection(text.length());dishField.setError(null);
  dishField.requestFocus();
 }

 RecipeAssistant(Main host){this.host=host;}

 void open(String previous,int count){
  LinearLayout form=host.box(true);host.pad(form,20,10);
  host.add(form,host.label("O que queres cozinhar?",16,host.ink,true),-1,-2,0);
  EditText dish=host.input("Ex.: bacalhau com natas");
  dish.setSingleLine();dish.setText(previous);dish.setSelection(previous.length());dish.setSaveEnabled(false);
  LinearLayout dishRow=host.box(false);host.add(form,dishRow,-1,52,6);
  host.add(dishRow,dish,0,-1,0);host.add(dishRow,new View(host),6,1,0);
  ImageButton mic=new ImageButton(host);host.bg(mic,host.white);
  mic.setImageResource(host.getResources().getIdentifier("microphone","drawable",host.getPackageName()));
  mic.setContentDescription("Ditar o prato");mic.setTooltipText("Ditar o prato");
  mic.setOnClickListener(v->host.speak(true));host.add(dishRow,mic,48,48,0);
  host.add(form,host.label("Número de pessoas",16,host.ink,true),-1,-2,12);
  LinearLayout line=host.box(false);host.add(form,line,-1,50,6);
  EditText people=host.input("1 a 20");people.setContentDescription("Número de pessoas");
  people.setInputType(InputType.TYPE_CLASS_NUMBER);people.setGravity(Gravity.CENTER);
  people.setText(String.valueOf(count));people.setSelectAllOnFocus(true);
  Button less=host.btn("−",host.white,v->step(people,-1)),more=host.btn("+",host.white,v->step(people,1));
  less.setContentDescription("Menos uma pessoa");more.setContentDescription("Mais uma pessoa");
  host.add(line,less,52,48,0);host.add(line,people,0,48,0);host.add(line,more,52,48,0);
  host.add(form,host.label("A GroqCloud recebe apenas o prato e o número de pessoas. Podes rever os ingredientes antes de os adicionar.",14,host.gray,false),-1,-2,12);
  ScrollView scroll=new ScrollView(host);scroll.addView(form);
  AlertDialog dialog=new AlertDialog.Builder(host).setTitle("Assistente de receitas").setView(scroll)
   .setNegativeButton("Cancelar",null).setPositiveButton("Gerar ingredientes",null).show();
  dishField=dish;
  dialog.setOnDismissListener(d->{if(dishField==dish)dishField=null;});
  dialog.getButton(-1).setOnClickListener(v->{
   String text=dish.getText().toString().trim();
   if(text.isEmpty()||text.length()>120||text.matches(".*\\p{C}.*")){dish.setError("Indica um prato com até 120 caracteres.");return;}
   int n=number(people);
   if(n<1||n>20){people.setError("Indica entre 1 e 20 pessoas.");return;}
   if(!host.canAdd()||!host.recipesEnabled)return;
   dialog.dismiss();generate(text,n);
  });
 }
 private int number(EditText field){
  try{return Integer.parseInt(field.getText().toString());}catch(NumberFormatException e){return 0;}
 }
 private void step(EditText field,int delta){
  int value=Math.min(20,Math.max(0,number(field)));
  field.setText(String.valueOf(Math.max(1,Math.min(20,value+delta))));
 }
 void cancel(){
  if(waiting!=null){waiting.dismiss();waiting=null;}
 }
 private void generate(String dish,int count){
  String session=host.session;
  AlertDialog progress=new AlertDialog.Builder(host).setTitle("A preparar os ingredientes…")
   .setView(new ProgressBar(host)).setNegativeButton("Cancelar",null).create();
  waiting=progress;
  progress.setOnDismissListener(d->{if(waiting==progress)waiting=null;});progress.show();
  // This read-only preview must never enter the basket cache or block its sync queue.
  new Thread(()->{
   try{
    JSONObject payload=new JSONObject().put("op","recipe").put("dish",dish).put("servings",count);
    JSONArray result=host.call(payload,"",session,"");
    host.runOnUiThread(()->{
     if(!active(progress,session))return;
     cancel();
     if(result.length()==0)error("Não encontrei ingredientes. Experimenta indicar um prato mais específico.",dish,count);
     else review(result,dish,count);
    });
   }catch(Exception e){
    String code=e.getMessage();
    String msg="HTTP429".equals(code)?"Aguarda 15 segundos antes de pedir outra receita.":
     "HTTP409".equals(code)?"A IA foi desativada. Confirma a configuração na administração.":
     "HTTP403".equals(code)?"A sessão expirou. Volta a entrar na lista.":
     "HTTP400".equals(code)?"Confirma o prato e a versão do servidor (2.13 ou superior).":
     "Não foi possível gerar os ingredientes. Verifica a ligação e tenta novamente.";
    host.runOnUiThread(()->{
     if(!active(progress,session))return;
     cancel();error(msg,dish,count);
    });
   }
  },"RecipePreview").start();
 }
 private boolean active(AlertDialog dialog,String session){
  return waiting==dialog&&dialog.isShowing()&&host.canAdd()&&session.equals(host.session);
 }
 private void error(String message,String dish,int count){
  new AlertDialog.Builder(host).setTitle("Assistente de receitas").setMessage(message)
   .setNegativeButton("Fechar",null).setPositiveButton("Rever pedido",(d,i)->open(dish,count)).show();
 }
 private void review(JSONArray result,String dish,int count){
  LinearLayout form=host.box(true);host.pad(form,16,6);
  host.add(form,host.label(dish+" · "+count+(count==1?" pessoa":" pessoas"),16,host.ink,true),-1,-2,6);
  host.add(form,host.label("Confirma as quantidades e seleciona o que falta comprar.",14,host.gray,false),-1,-2,6);
  ArrayList<CheckBox> boxes=new ArrayList<>();
  int available=0;
  for(int i=0;i<result.length();i++){
   JSONObject x=result.optJSONObject(i);
   boolean existing=x.optBoolean("existing");
   CheckBox box=new CheckBox(host);box.setMinHeight(host.dp(48));box.setTextSize(16);
   box.setText(x.optString("name")+" · "+ItemDetails.summary(x)+(existing?"\nJá está no cesto":""));
   box.setEnabled(!existing);box.setTextColor(existing?host.gray:host.ink);
   if(!existing)available++;
   boxes.add(box);host.add(form,box,-1,-2,2);
  }
  ScrollView scroll=new ScrollView(host);scroll.addView(form);
  AlertDialog dialog=new AlertDialog.Builder(host).setTitle("Ingredientes").setView(scroll)
   .setNeutralButton("Rever",(d,i)->open(dish,count)).setNegativeButton("Cancelar",null)
   .setPositiveButton(available==0?"Fechar":"Adicionar",null).show();
  if(available==0)return;
  Button add=dialog.getButton(DialogInterface.BUTTON_POSITIVE);add.setEnabled(false);
  for(CheckBox box:boxes)box.setOnCheckedChangeListener((b,on)->{
   int selected=0;for(CheckBox c:boxes)if(c.isChecked())selected++;
   add.setEnabled(selected>0);add.setText(selected>0?"Adicionar ("+selected+")":"Adicionar");
  });
  add.setOnClickListener(v->{
   if(!host.canAdd())return;
   JSONArray names=new JSONArray(),details=new JSONArray();
   for(int i=0;i<boxes.size();i++)if(boxes.get(i).isChecked()){
    JSONObject x=result.optJSONObject(i);
    names.put(x.optString("name"));details.put(x.optString("details"));
   }
   if(names.length()==0)return;
   Map<String,JSONArray> args=new HashMap<>();args.put("names",names);args.put("itemDetails",details);
   add.setEnabled(false);add.setText("A aguardar…");
   for(CheckBox box:boxes)box.setEnabled(false);
   dialog.getButton(DialogInterface.BUTTON_NEUTRAL).setEnabled(false);
   // A list poll may finish between selection and confirmation. Keep the dialog cancellable.
   host.handler.post(new Runnable(){
    public void run(){
     if(!dialog.isShowing()||!host.canAdd())return;
     if(host.busy){host.handler.postDelayed(this,150);return;}
     dialog.dismiss();host.request("recipeAdd",args);
    }
   });
  });
 }
}
