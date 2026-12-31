package pt.ruialexrib.maravilhabasket;
import android.app.*;
import android.content.*;
import android.os.*;
import android.speech.RecognizerIntent;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.io.*;
import java.net.*;
import org.json.*;

public class Main extends Activity {
 final int navy=0xff111b2e, jade=0xff34d399, ink=0xff172033, gray=0xff58667b, line=0xffe5e9f0, white=0xffffffff, paper=0xfff5f7fb;
 LinearLayout content,list;
 TextView status,title;
 EditText field;
 Button aiButton,finishBtn,tab,history;
 SharedPreferences prefs;
 String key="",last="";
 boolean past,busy,login;
 JSONArray current=new JSONArray();
 Handler handler=new Handler(Looper.getMainLooper());
 Runnable timer=new Runnable(){public void run(){if(page==0&&!login&&!busy&&!past&&!dragging&&(pullRefresh==null||!pullRefresh.pulling()))request("list",null);handler.postDelayed(this,5000);}};
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 void bg(View v,int c){GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadius(dp(11));if(c==white)g.setStroke(dp(1),line);v.setBackground(g);}
 void pad(View v,int x,int y){v.setPadding(dp(x),dp(y),dp(x),dp(y));}
 LinearLayout box(boolean vertical){LinearLayout b=new LinearLayout(this);b.setOrientation(vertical?1:0);b.setGravity(vertical?Gravity.TOP:Gravity.CENTER_VERTICAL);return b;}
 void add(LinearLayout p,View v,int w,int h,int m){LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h),w==0||h==0?1:0);l.setMargins(0,dp(m),0,0);p.addView(v,l);}
 TextView label(String s,int size,int c,boolean bold){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(c);if(bold)v.setTypeface(null,1);v.setGravity(Gravity.CENTER_VERTICAL);return v;}
 Button btn(String s,int color,View.OnClickListener action){Button b=new Button(this);b.setAllCaps(false);b.setText(s);b.setTextSize(15);b.setMinWidth(0);b.setMinimumWidth(0);b.setTextColor(color==navy?white:navy);bg(b,color);pad(b,6,0);b.setOnClickListener(action);return b;}
 EditText input(String hint){EditText e=new EditText(this);e.setHint(hint);e.setTextColor(ink);e.setHintTextColor(gray);e.setTextSize(16);bg(e,white);pad(e,12,10);return e;}
 void note(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 javax.crypto.SecretKey local;
 String session="",deviceId="";
 String random(int n){
  byte[] bytes=new byte[n];new java.security.SecureRandom().nextBytes(bytes);
  StringBuilder out=new StringBuilder();for(byte b:bytes)out.append(String.format(Locale.ROOT,"%02x",b&255));return out.toString();
 }
 String seal(String name,String value)throws Exception{
  javax.crypto.Cipher c=javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
  c.init(javax.crypto.Cipher.ENCRYPT_MODE,local);c.updateAAD(name.getBytes("UTF-8"));
  return android.util.Base64.encodeToString(c.getIV(),2)+"."+android.util.Base64.encodeToString(c.doFinal(value.getBytes("UTF-8")),2);
 }
 String read(String name,String fallback)throws Exception{
  return readProtected(prefs,local,name,fallback);
 }
 static String readProtected(SharedPreferences prefs,javax.crypto.SecretKey local,String name,String fallback)throws Exception{
  String raw=prefs.getString(name,null);if(raw==null)return fallback;
  int p=raw.indexOf('.');
  javax.crypto.Cipher c=javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
  c.init(javax.crypto.Cipher.DECRYPT_MODE,local,new javax.crypto.spec.GCMParameterSpec(128,android.util.Base64.decode(raw.substring(0,p),2)));
  c.updateAAD(name.getBytes("UTF-8"));
  return new String(c.doFinal(android.util.Base64.decode(raw.substring(p+1),2)),"UTF-8");
 }
 long splashEnd;
 TextView launchStatus;
 String installedVersion(){
  try{return getPackageManager().getPackageInfo(getPackageName(),0).versionName;}
  catch(android.content.pm.PackageManager.NameNotFoundException e){return "";}
 }
 final Updates updates=new Updates(this);
 final Runnable enterApp=()->{
  if(isFinishing()||isDestroyed())return;
  splashEnd=0;launchStatus=null;
  screen();
  updates.ready();
 };
 void launchChecked(){
  if(launchStatus==null)return;
  launchStatus.setText("A abrir a aplicação…");
  handler.removeCallbacks(enterApp);
  handler.postDelayed(enterApp,Math.max(0,splashEnd-SystemClock.elapsedRealtime()));
 }
 protected void onSaveInstanceState(Bundle out){
  out.putLong("introUntil",splashEnd);
  out.putBoolean("shopping",shopping&&page==0&&!past&&!login);
  updates.save(out);
  super.onSaveInstanceState(out);
 }
 void launch(Bundle saved){
  long now=SystemClock.elapsedRealtime();
  splashEnd=saved==null?now+2000:Math.min(now+2000,saved.getLong("introUntil",0));

  login=true;
  LinearLayout intro=box(true);
  intro.setGravity(Gravity.CENTER);
  intro.setFitsSystemWindows(true);
  intro.setBackgroundColor(navy);
  pad(intro,16,6);
  boolean small=getResources().getConfiguration().screenHeightDp<480;
  ImageView logo=new ImageView(this);
  logo.setImageResource(getResources().getIdentifier("icon","drawable",getPackageName()));
  int size=small?62:136;
  add(intro,logo,size,size,0);
  TextView brand=label("MaravilhaBasket",32,white,true);
  brand.setGravity(Gravity.CENTER);brand.setMaxLines(1);
  brand.setAutoSizeTextTypeUniformWithConfiguration(16,32,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  android.text.SpannableString word=new android.text.SpannableString("MaravilhaBasket");
  word.setSpan(new android.text.style.ForegroundColorSpan(jade),9,word.length(),0);
  brand.setText(word);
  add(intro,brand,-1,48,0);
  TextView version=label("Versão "+installedVersion(),15,jade,true);
  version.setGravity(Gravity.CENTER);add(intro,version,-1,-2,2);
  ProgressBar progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
  progress.setIndeterminate(true);
  progress.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(jade));
  add(intro,progress,210,12,small?6:22);
  launchStatus=label("A verificar configurações…",14,white,false);
  launchStatus.setGravity(Gravity.CENTER);launchStatus.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
  add(intro,launchStatus,-1,-2,4);
  TextView author=label("Desenvolvido por Rui Ribeiro",16,white,true);
  author.setGravity(Gravity.CENTER);
  add(intro,author,-1,-2,small?10:24);
  TextView github=label("GitHub  ·  @ruialexrib",15,0xffb8c5db,false);
  github.setGravity(Gravity.CENTER);
  add(intro,github,-1,-2,5);
  setContentView(intro);
  new Thread(()->{
   try{
    synchronized(Main.class){loadSettings();}
    runOnUiThread(()->{
     if(isDestroyed()||isFinishing())return;
     launchStatus.setText("A verificar atualizações…");
     updates.start();
     if(!updates.checking())launchChecked();
     else handler.postDelayed(enterApp,splashEnd==0?0:Math.max(0,splashEnd+2000-SystemClock.elapsedRealtime()));
    });
   }catch(Exception e){runOnUiThread(()->{if(!isDestroyed()&&!isFinishing())storageError();});}
  }).start();
 }
 public void onCreate(Bundle b){
  super.onCreate(b);getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  prefs=getSharedPreferences("basket_cloudflare24",0);
  shopping=b!=null&&b.getBoolean("shopping");
  updates.restore(b);launch(b);
 }
 void loadSettings()throws Exception{
   java.security.KeyStore ks=java.security.KeyStore.getInstance("AndroidKeyStore");ks.load(null);
   if(!ks.containsAlias("mb21")){
    javax.crypto.KeyGenerator gen=javax.crypto.KeyGenerator.getInstance("AES","AndroidKeyStore");
    gen.init(new android.security.keystore.KeyGenParameterSpec.Builder("mb21",3).setBlockModes("GCM").setEncryptionPaddings("NoPadding").setKeySize(256).build());local=gen.generateKey();
   }else local=(javax.crypto.SecretKey)ks.getKey("mb21",null);
   if(!prefs.contains("v21")){
    SharedPreferences.Editor ed=prefs.edit().clear().putBoolean("v21",true);
    for(String k:new String[]{"key","list","history"})if(prefs.contains(k))ed.putString(k,seal(k,prefs.getString(k,"")));
    if(!ed.commit())throw new IOException();
   }
   String saved=read("endpoint","");
   if(!saved.isEmpty()){
    endpoint=ServerAddress.normalize(saved);
    key=read("key","");session=read("session","");deviceId=read("id","");
   }
 }
 void storageError(){
   login=true;new AlertDialog.Builder(this).setCancelable(false).setMessage("Não foi possível abrir o armazenamento seguro. Podes limpar os dados locais e voltar a entrar. A lista partilhada fica no servidor.").setPositiveButton("Limpar dados locais",(d,i)->{prefs.edit().clear().commit();try{java.security.KeyStore ks=java.security.KeyStore.getInstance("AndroidKeyStore");ks.load(null);ks.deleteEntry("mb21");}catch(Exception ignored){}finish();}).setNegativeButton("Fechar",(d,i)->finish()).show();
 }
 String endpoint="";
 int page=0;
 LinearLayout column;
 boolean returnAdmin;
 String host(){return endpoint.isEmpty()?"Sem ligação configurada":URI.create(endpoint).getHost();}
 void clearBasketPreferences(){
  SharedPreferences.Editor editor=prefs.edit();
  for(String k:prefs.getAll().keySet()){
   if(k.startsWith("dates.")||k.startsWith("order.")||k.startsWith("custom.")||k.startsWith("oldest.")||k.startsWith("group."))editor.remove(k);
  }
  editor.apply();
 }
 void reset(){
  BasketApp.clear(this);
  stopBarcode();recipes.cancel();recipesEnabled=false;
  handler.removeCallbacks(commitRemoval);edits.undo();edits.clear();shopping=false;
  clearBasketPreferences();
  aiEnabled=false;
  prefs.edit().remove("session").remove("id").remove("key").remove("list").remove("history").remove("admin").commit();
  key=session=deviceId="";past=false;current=new JSONArray();screen();
 }
 void menu(){
  if(pendingRemoval())return;
  if(busy){note("Aguarda a sincronização.");return;}
  String[] entries=login?new String[]{"Administração","Sobre","Voz"}:new String[]{"Administração","Sobre","Voz","Notificações","Terminar sessão"};
  new AlertDialog.Builder(this).setTitle("MaravilhaBasket").setItems(entries,(d,i)->{
   if(i==3){alertOptions();return;}
   if(i==2){voiceOptions();return;}
   if(i==1){about();return;}
   if(i==0){if(endpoint.isEmpty())settings(false);else adminLogin();return;}
   new AlertDialog.Builder(this).setMessage("Terminar a sessão e apagar os dados e o código de administração guardados neste telemóvel?").setPositiveButton("Sair",(x,y)->request("logout",null)).setNegativeButton("Cancelar",null).show();
  }).show();
 }
 boolean changingAlerts;
 void enableAlerts(){changeAlerts(true);}
 void disableAlerts(){changeAlerts(false);}
 void changeAlerts(boolean enable){
  if(changingAlerts||!canAddNotifications())return;
  changingAlerts=true;
  final String currentSession=session,currentDevice=deviceId,currentEndpoint=endpoint;
  if(!enable)BasketApp.clear(this);
  note(enable?"A ativar notificações…":"Notificações desativadas neste telemóvel.");
  new Thread(()->{
   try{
    JSONObject config=null;
    JSONObject update=new JSONObject().put("op","push");
    if(enable){
     config=call(new JSONObject().put("op","pushConfig").put("app",getPackageName()),"",currentSession,"",currentEndpoint).getJSONObject(0);
     update.put("destination",BasketApp.token(this,config));
    }else update.put("disable",true);
    if(!currentSession.equals(session))return;
    call(update,"",currentSession,"",currentEndpoint);
    if(enable){
     String recipient=BasketApp.recipient(currentDevice),settings=config.toString();
     runOnUiThread(()->{
      if(!currentSession.equals(session)||!currentDevice.equals(deviceId))return;
      prefs.edit().putString("recipient",recipient).putString("pushConfig",settings).putBoolean("alerts",true).commit();
      com.google.firebase.messaging.FirebaseMessaging.getInstance().setAutoInitEnabled(true);
      note("Notificações da família ativadas.");
     });
    }
   }catch(Exception e){
    String error=e.getMessage();
    String info="HTTP400".equals(error)||"HTTP503".equals(error)?"Verifica a configuração do Firebase no Worker 2.14.":
     "project".equals(error)?"Reinicia a aplicação para mudar de projeto Firebase.":"Não foi possível ativar os avisos. Verifica a ligação e os serviços Google.";
    runOnUiThread(()->{if(!isDestroyed())note(enable?info:"Não foi possível cancelar o registo no servidor. Os avisos locais estão desativados.");});
   }finally{runOnUiThread(()->changingAlerts=false);}
  },"FamilyNotifications").start();
 }
 boolean testAlert;
 boolean canAddNotifications(){return !isDestroyed()&&!isFinishing()&&!login&&!session.isEmpty();}
 void requestAlerts(boolean test){
  testAlert=test;
  if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=0){
   requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},FamilyAlerts.PERMISSION);return;
  }
  notificationAction();
 }
 void notificationAction(){
  if(!canAddNotifications())return;
  if(!FamilyAlerts.allowed(this)){note("Permite os avisos nas definições de notificações do Android.");return;}
  if(testAlert)FamilyAlerts.test(this);else enableAlerts();
 }
 void alertOptions(){
  FamilyAlerts.channels(this);
  LinearLayout form=box(true);pad(form,18,8);
  add(form,label("Só recebes avisos de outros dispositivos da família.",16,ink,true),-1,-2,4);
  add(form,label("Os artigos são agrupados durante 5 minutos. Uma compra concluída gera um aviso separado.",15,gray,false),-1,-2,8);
  add(form,label("Para receber os avisos no relógio, permite as notificações do MaravilhaBasket na aplicação do relógio.",14,gray,false),-1,-2,10);
  add(form,label("Ao ativar, o Firebase recebe um identificador deste telemóvel e as contagens, sem nomes de artigos.",14,gray,false),-1,-2,10);
  add(form,btn("Enviar aviso de teste",white,v->requestAlerts(true)),-1,50,12);
  add(form,btn("Definições do Android",white,v->startActivity(new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,getPackageName()))),-1,50,8);
  ScrollView scroll=new ScrollView(this);scroll.addView(form);
  boolean enabled=prefs.getBoolean("alerts",false);
  new AlertDialog.Builder(this).setTitle("Notificações").setView(scroll).setNegativeButton("Fechar",null)
   .setPositiveButton(enabled?"Desativar":"Ativar",(d,i)->{if(enabled)disableAlerts();else requestAlerts(false);}).show();
 }
 void goBack(){
  if(busy){note("Aguarda a conclusão da operação.");return;}
  if(page==2&&returnAdmin)adminLogin();else screen();
 }
 @Override public void onBackPressed(){if(page!=0)goBack();else if(shopping)shoppingMode(false);else super.onBackPressed();}
 void panel(int which,String heading){
  page=which;
  FrameLayout frame=new FrameLayout(this);frame.setFitsSystemWindows(true);frame.setBackgroundColor(navy);
  LinearLayout root=box(true);root.setBackgroundColor(paper);frame.addView(root);
  LinearLayout top=box(false);top.setBackgroundColor(navy);pad(top,10,0);add(root,top,-1,60,0);
  Button back=btn("‹",navy,v->goBack());back.setContentDescription("Voltar");back.setTextSize(32);back.setTextColor(jade);add(top,back,48,50,0);
  add(top,label("MaravilhaBasket",20,white,true),0,-2,0);
  ScrollView scroll=new ScrollView(this);add(root,scroll,-1,0,0);
  column=box(true);pad(column,16,16);scroll.addView(column);
  add(column,label(heading,26,ink,true),-1,-2,0);
  add(column,label(host(),14,gray,false),-1,-2,3);
  setContentView(frame);
 }
 LinearLayout card(String heading,String body){
  LinearLayout c=box(true);bg(c,white);pad(c,14,14);add(column,c,-1,-2,14);
  add(c,label(heading,18,ink,true),-1,-2,0);
  if(!body.isEmpty())add(c,label(body,14,gray,false),-1,-2,6);
  return c;
 }
 void action(LinearLayout c,String text,boolean danger,View.OnClickListener click){
  Button b=btn(text,danger?0xffffeeee:0xffe6f8f2,v->{if(!busy)click.onClick(v);else note("Aguarda um momento.");});
  b.setTextColor(danger?0xff9f2434:0xff095842);b.setMinimumHeight(dp(48));pad(b,8,10);add(c,b,-1,-2,9);
 }
 private static final int CONFIRM_ADMIN=54;
 private boolean confirmingAdmin;
 boolean secureLock(){return getSystemService(KeyguardManager.class).isDeviceSecure();}
 void adminLogin(){
  if(busy){note("A sincronizar. Tenta novamente.");return;}
  if(prefs.contains("admin")&&secureLock()){
   try{
    Intent prompt=getSystemService(KeyguardManager.class).createConfirmDeviceCredentialIntent("Administração","Confirma a tua identidade para usar o código guardado.");
    if(prompt!=null){confirmingAdmin=true;startActivityForResult(prompt,CONFIRM_ADMIN);return;}
   }catch(ActivityNotFoundException e){confirmingAdmin=false;}
   adminForm("Confirmação indisponível. Introduz o código.");return;
  }
  if(!secureLock())prefs.edit().remove("admin").apply();
  adminForm("");
 }
 void adminForm(String message){
  panel(1,"Administração");
  LinearLayout c=card("Acesso privado",secureLock()?"O código fica encriptado. Para voltar a usá-lo, confirma a tua identidade no telemóvel.":"Sem bloqueio de ecrã seguro, o código não fica guardado.");
  if(!message.isEmpty())add(c,label(message,14,0xffa42c37,true),-1,-2,8);
  EditText e=input("Código de administração");e.setSingleLine();e.setInputType(129);e.setImportantForAutofill(2);e.setSaveEnabled(false);add(c,e,-1,54,12);
  add(c,btn(secureLock()?"Entrar e guardar":"Entrar",jade,v->{
   if(busy)return;
   String a=e.getText().toString().trim().toLowerCase(Locale.ROOT);
   if(!a.matches("[0-9a-f]{48}")){e.setError("Confirma os 48 caracteres do código.");return;}
   e.setText("");manage(a,"devices",null,null);
  }),-1,52,10);
  if(prefs.contains("admin"))action(c,"Esquecer código de administração",true,v->forget());
  action(c,"Ligação à base de dados",false,v->settings(true));
 }
 void rotate(String admin,String target,String heading){
  new AlertDialog.Builder(this).setTitle(heading).setMessage("Será criado um novo código da família. O anterior deixa de funcionar. As restantes sessões autorizadas continuam ativas.").setNegativeButton("Cancelar",null).setPositiveButton("Confirmar",(x,y)->manage(admin,"rotate",target,null)).show();
 }
 void forget(){
  prefs.edit().remove("admin").commit();transferAdmin=null;
  adminForm("Código removido deste dispositivo.");
 }
 void dashboard(String admin,JSONArray result){
  panel(1,"Administração");
  LinearLayout account=card("Acesso neste dispositivo",prefs.contains("admin")?"Código guardado · Confirmação obrigatória":"Código não guardado.");
  if(prefs.contains("admin"))action(account,"Esquecer código de administração",true,v->forget());
  LinearLayout connection=card("Base de dados","A lista e o histórico são sincronizados pelo servidor indicado acima.");
  action(connection,"Ligação à base de dados",false,v->settings(true));
  LinearLayout files=card("Dados e cópias de segurança","Guarda uma cópia privada ou recupera artigos em falta.");
  action(files,"Exportar ou importar dados",false,v->filesMenu(admin));
  action(files,"Recuperar uma cópia",false,v->manage(admin,"backups",null,null));
  LinearLayout categories=card("Categorias","Organiza os artigos da família por categoria.");
  action(categories,"Gerir categorias",false,v->manage(admin,"categories",null,null));
  LinearLayout ai=card("Sugestões por IA","GroqCloud · Configuração da família");
  action(ai,"Configurar sugestões",false,v->manage(admin,"aiConfig",null,null));
  LinearLayout family=card("Segurança da família","Renovar o código não altera o código de administração.");
  action(family,"Renovar código da família",false,v->rotate(admin,"","Renovar código?"));
  action(family,"Revogar todas as sessões",true,v->rotate(admin,"all","Revogar todas as sessões?"));
  LinearLayout devices=card("Dispositivos · "+result.length(),result.length()==0?"Sem sessões ativas.":"Data de registo de cada sessão");
  for(int j=0;j<result.length();j++){
   JSONObject x=result.optJSONObject(j);if(x==null)continue;String id=x.optString("id");if(id.length()<6)continue;
   String name=x.optString("label")+" · "+id.substring(0,6)+(deviceId.equals(id)?" (este)":"");
   add(devices,label(name,16,ink,true),-1,-2,16);
   add(devices,label(android.text.format.DateFormat.format("dd/MM/yyyy HH:mm",x.optLong("stamp")).toString(),13,gray,false),-1,-2,2);
   action(devices,"Revogar acesso",true,v->rotate(admin,id,"Revogar "+name+"?"));
  }
 }
 void settings(boolean fromAdmin){
  if(busy){note("A sincronizar. Tenta novamente.");return;}
  returnAdmin=fromAdmin;panel(2,"Ligação à base de dados");
  LinearLayout c=card("Servidor da família","Indica o endereço HTTPS do Worker da MaravilhaBasket ligado à tua D1. Usa apenas servidores de confiança.");
  EditText url=input("https://exemplo.org");url.setInputType(17);url.setText(endpoint);url.setSingleLine();url.setImportantForAutofill(2);add(c,url,-1,58,12);
  TextView info=label("O teste não envia códigos nem dados da família.",14,gray,false);add(c,info,-1,-2,12);
  Button apply=btn("Guardar ligação",navy,v->{});
  apply.setEnabled(false);apply.setAlpha(.45f);
  url.addTextChangedListener(new android.text.TextWatcher(){
   public void onTextChanged(CharSequence t,int a,int b,int n){apply.setEnabled(false);apply.setAlpha(.45f);info.setText("Testa o endereço antes de guardar.");}
   public void beforeTextChanged(CharSequence t,int a,int b,int n){}
   public void afterTextChanged(android.text.Editable t){}
  });
  add(c,btn("Testar ligação",jade,v->{
   if(busy)return;
   String candidate;
   try{candidate=ServerAddress.normalize(url.getText().toString());}catch(Exception e){url.setError("Usa o domínio HTTPS do Worker, sem parâmetros nem palavra-passe.");return;}
   url.setText(candidate);url.setEnabled(false);busy=true;info.setText("A testar…");
   new Thread(()->{
    String message=null;
    try{
     HttpURLConnection h=(HttpURLConnection)new URL(new URL(candidate),"/").openConnection();
     h.setInstanceFollowRedirects(false);h.setConnectTimeout(7000);h.setReadTimeout(7000);h.setUseCaches(false);
     try{
      if(h.getResponseCode()!=200)throw new IOException();
      try(InputStream in=h.getInputStream()){
       byte[] buf=new byte[160];int n=0,k;
       while(n<buf.length&&(k=in.read(buf,n,buf.length-n))>0)n+=k;
       String s=new String(buf,0,n,"UTF-8").trim();
       if(s.matches("MaravilhaBasket [0-9]+[.][0-9]+[ ]*[|][ ]*D1 OK"))message=s;
      }
     }finally{h.disconnect();}
    }catch(Exception ignored){}
    String response=message;
    runOnUiThread(()->{
     if(isDestroyed())return;busy=false;url.setEnabled(true);
     if(response==null){info.setText("Não foi possível confirmar a ligação à D1. Verifica o endereço e o Worker.");return;}
     info.setText(response+(candidate.equals(endpoint)?" · Ligação atual":" · Ligação disponível"));
     if(candidate.equals(endpoint))return;
     apply.setEnabled(true);apply.setAlpha(1);
     apply.setOnClickListener(x->{
      if(busy)return;
      if(endpoint.isEmpty()&&!prefs.contains("session")&&!prefs.contains("admin")){switchServer(candidate);return;}
      new AlertDialog.Builder(this).setTitle("Mudar de servidor?").setMessage(candidate+"\n\nEsta ação limpa a sessão, o código de administração e a cópia local deste telemóvel. Os dados no servidor anterior ficam intactos. Terás de entrar com os códigos da nova família.").setNegativeButton("Cancelar",null).setPositiveButton("Mudar",(d,i)->switchServer(candidate)).show();
     });
    });
   }).start();
  }),-1,50,12);
  add(c,apply,-1,50,9);
  card("Como funciona","Cada Worker escolhe a base D1 através da ligação DB. Alterar o servidor neste telemóvel não transfere compras nem modifica os outros dispositivos.");
 }
 void switchServer(String candidate){
  if(busy||candidate.equals(endpoint))return;
  try{
   String encrypted=seal("endpoint",candidate);
   BasketApp.clear(this);
   if(!prefs.edit().clear().putBoolean("v21",true).putString("endpoint",encrypted).commit())throw new IOException();
   endpoint=candidate;aiEnabled=false;transferAdmin=null;session=deviceId=key="";past=false;current=new JSONArray();screen();
  }catch(Exception e){note("Não foi possível guardar a ligação. Fecha e volta a abrir a aplicação.");finish();}
 }
 void categoryAdmin(String admin,JSONObject settings){
  JSONArray labels=settings.optJSONArray("labels");
  boolean automatic=settings.optBoolean("automatic");
  LinearLayout c=box(true);pad(c,20,10);
  EditText name=input("Nova categoria");name.setSingleLine();add(c,name,-1,52,0);
  ScrollView scroll=new ScrollView(this);scroll.addView(c);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Categorias").setView(scroll).setNegativeButton("Fechar",null).show();
  action(c,"Criar categoria",false,v->{
   String value=name.getText().toString().trim();
   if(value.isEmpty()||value.length()>40){name.setError("Indica um nome com até 40 caracteres.");return;}
   dialog.dismiss();manage(admin,"categoryAdd",value,null);
  });
  add(c,label("Classificação automática",17,ink,true),-1,-2,18);
  if(settings.optBoolean("configured")){
   add(c,label("Quando ativa, envia à GroqCloud os nomes das categorias e dos artigos sem classificação da lista e do histórico. Pode ter custos.",14,gray,false),-1,-2,6);
   action(c,automatic?"Desativar classificação por IA":"Ativar classificação por IA",false,v->{
    dialog.dismiss();manage(admin,"categoryAuto",String.valueOf(!automatic),null);
   });
  }else add(c,label("Para usar a IA, configura primeiro a GroqCloud em Sugestões por IA.",14,gray,false),-1,-2,6);
  add(c,label("Categorias disponíveis",17,ink,true),-1,-2,18);
  for(int i=0;i<labels.length();i++)add(c,label(labels.optString(i),16,gray,false),-1,-2,8);
 }
 void configureAI(String admin,String saved){
  LinearLayout c=box(true);pad(c,22,10);
  add(c,label("Ao pedir sugestões, a família envia à GroqCloud os nomes e a frequência dos artigos habituais em falta. Nas receitas, envia apenas o prato e o número de pessoas. Para alterar a configuração, introduz novamente a chave.",15,ink,false),-1,-2,0);
  EditText model=input("Identificador do modelo");model.setSingleLine();model.setText(saved);add(c,model,-1,54,10);
  EditText secret=input("Chave da API GroqCloud");secret.setSingleLine();secret.setInputType(129);secret.setSaveEnabled(false);secret.setImportantForAutofill(2);add(c,secret,-1,54,8);
  ScrollView scroll=new ScrollView(this);scroll.addView(c);
  AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle("Sugestões por IA").setView(scroll).setNegativeButton("Cancelar",null).setPositiveButton("Guardar",null);
  if(!saved.isEmpty())b.setNeutralButton("Desativar",(d,i)->new AlertDialog.Builder(this).setMessage("Apagar a configuração e desativar as sugestões para toda a família?").setNegativeButton("Cancelar",null).setPositiveButton("Desativar",(a,j)->manage(admin,"aiSave",null,null)).show());
  AlertDialog dlg=b.show();
  dlg.getButton(-1).setOnClickListener(v->{
   String m=model.getText().toString().trim(),k=secret.getText().toString().trim();
   if(m.isEmpty()||k.isEmpty()){note("Indica o modelo e a chave.");return;}
   secret.setText("");dlg.dismiss();manage(admin,"aiSave",m,k);
  });
 }
 void manage(String admin,String op,String remove,String file){
  if(busy){note("A sincronizar. Tenta novamente.");return;}
  busy=true;String next=random(12);
  new Thread(()->{
   try{
    JSONObject data=new JSONObject().put("op",op).put("remove",remove).put("file",file).put("next",next);
    if(op.equals("categoryAdd"))data=new JSONObject().put("op",op).put("name",remove);
    if(op.equals("categoryAuto"))data=new JSONObject().put("op",op).put("enabled",Boolean.parseBoolean(remove));
    if(op.equals("aiSave"))data=new JSONObject().put("op",op).put("disable",remove==null).put("model",remove).put("apiKey",file);
    JSONArray result=call(data,"","",admin);
    runOnUiThread(()->{
     if(isDestroyed())return;busy=false;
     if(op.startsWith("categor")){categoryAdmin(admin,result.optJSONObject(0));return;}
     if(op.equals("aiConfig")){configureAI(admin,result.optJSONObject(0).optString("model"));return;}
     if(op.equals("aiSave")){aiEnabled=false;note(remove==null?"Sugestões desativadas.":"Configuração guardada.");return;}
     if(op.equals("devices")){
      try{if(secureLock()&&!admin.equals(read("admin","")))prefs.edit().putString("admin",seal("admin",admin)).commit();}
      catch(Exception error){note("Não foi possível guardar o código.");}
      dashboard(admin,result);
     }else if(op.equals("rotate")){
      if(remove.equals("all")||(!remove.isEmpty()&&remove.equals(deviceId))){BasketApp.clear(this);clearBasketPreferences();prefs.edit().remove("session").remove("id").remove("list").remove("history").remove("key").apply();session=deviceId=key="";past=false;current=new JSONArray();login=true;}
      TextView v=label(next,17,ink,true);v.setTextIsSelectable(true);pad(v,18,16);
      new AlertDialog.Builder(this).setCancelable(false).setTitle("Novo código da família").setMessage("Guarda o código antes de fechar. Mantém o dedo sobre o texto para o copiar.").setView(v).setPositiveButton("Já guardei",(d,i)->adminLogin()).show();
     }else if(op.equals("backups")){
      if(result.length()==0){note("Ainda não há cópias disponíveis.");return;}
      String[] dates=new String[result.length()];
      for(int j=0;j<dates.length;j++){JSONObject x=result.optJSONObject(j);dates[j]=android.text.format.DateFormat.format("dd/MM/yyyy HH:mm",x.optLong("stamp"))+(x.optString("key").contains("trip")?" · Antes da compra":" · Diária");}
      new AlertDialog.Builder(this).setTitle("Recuperar uma cópia").setItems(dates,(d,i)->new AlertDialog.Builder(this).setTitle(dates[i]).setMessage("Repor artigos e compras em falta sem substituir os atuais? Podem reaparecer artigos já comprados.").setPositiveButton("Repor",(x,y)->manage(admin,"recover",null,result.optJSONObject(i).optString("key"))).setNegativeButton("Cancelar",null).show()).show();
     }else {note("Cópia recuperada.");if(!login)screen();}
    });
   }catch(Exception e){runOnUiThread(()->{
    if(isDestroyed())return;busy=false;
    if("HTTP403".equals(e.getMessage())){prefs.edit().remove("admin").apply();adminForm("Código inválido. Confirma o código deste servidor.");return;}
    if(op.startsWith("categor")&&"HTTP400".equals(e.getMessage())){note("Verifica os dados e se o servidor tem a versão 2.8.");return;}
    if(op.equals("categoryAdd")&&"HTTP409".equals(e.getMessage())){note("A categoria já existe ou atingiste o limite.");manage(admin,"categories",null,null);return;}
    if(op.startsWith("ai")&&"HTTP400".equals(e.getMessage())){note(op.equals("aiSave")?"Verifica o modelo e a chave.":"Atualiza o servidor para a versão 2.7.");return;}
    String error="HTTP429".equals(e.getMessage())?"Demasiadas tentativas. Aguarda 10 minutos.":"Não foi possível confirmar a operação. Verifica a ligação.";
    if(op.equals("devices")){
     panel(1,"Administração");LinearLayout c=card("Acesso indisponível",error);
     action(c,"Tentar novamente",false,v->adminLogin());
     action(c,"Ligação à base de dados",false,v->settings(true));
     if(prefs.contains("admin"))action(c,"Esquecer código de administração",true,v->forget());
    }else note(error);
   });}
  }).start();
 }
 public void onResume(){super.onResume();handler.postDelayed(timer,5000);updates.resume();}
 public void onPause(){stopBarcode();if(edits.deferredCount()>0){handler.removeCallbacks(commitRemoval);commitRemoval.run();}stopRefresh();dragging=false;updates.pause();stopVoice();handler.removeCallbacks(timer);super.onPause();}
 int historyOffset;
 void screen(){
 screen(true);
 }
 boolean shopping;
 View tabsRow,entryRow;
 Button undoButton,optionsButton;
 void shoppingMode(boolean enabled){
  shopping=enabled;
  if(enabled){
   field.clearFocus();
   ((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(field.getWindowToken(),0);
  }
  tabsRow.setVisibility(enabled?View.GONE:View.VISIBLE);
  entryRow.setVisibility(enabled?View.GONE:View.VISIBLE);
  optionsButton.setText(enabled?"Sair do modo":"Preferências");
  content.setKeepScreenOn(enabled);
  last="";try{display(current);}catch(Exception e){note("Não foi possível mostrar a lista.");}
 }
 boolean pendingRemoval(){
  if(edits.deferredCount()==0)return false;
  note("Aguarda a remoção ou toca em Desfazer.");return true;
 }
 final Runnable commitRemoval=new Runnable(){public void run(){
  if(edits.deferredCount()==0)return;
  if(busy&&!acceptsEdits){handler.postDelayed(this,250);return;}
  edits.commitRemovals();undoButton.setVisibility(View.GONE);
  last="";if(!busy)sendEdit();
 }};
 void undoRemoval(){
  handler.removeCallbacks(commitRemoval);edits.undo();undoButton.setVisibility(View.GONE);
  status.setText("Remoção anulada.");
  last="";try{display(current);}catch(Exception e){request("list",null);}
 }
 void screen(boolean refresh){
 pullRefresh=null;
 int offset=page==3&&past?historyOffset:0;
 page=0;returnAdmin=false;
 login=key.isEmpty()&&session.isEmpty();last="";if(login||past)shopping=false;
 FrameLayout frame=new FrameLayout(this);frame.setBackgroundColor(navy);frame.setFitsSystemWindows(true);
 LinearLayout root=box(true);root.setBackgroundColor(paper);frame.addView(root);setContentView(frame);
 LinearLayout bar=box(false);bar.setBackgroundColor(navy);pad(bar,16,0);add(root,bar,-1,62,0);
 ImageView icon=new ImageView(this);icon.setImageResource(getResources().getIdentifier("icon","drawable",getPackageName()));add(bar,icon,38,38,0);
 add(bar,label(" MaravilhaBasket",20,white,true),0,-2,0);
 Button info=btn("☰",navy,v->menu());info.setTextColor(jade);info.setTextSize(22);info.setContentDescription("Menu, administração e ligação");add(bar,info,48,48,0);
 content=box(true);pad(content,16,10);add(root,content,-1,0,0);
 status=label("A sincronizar…",13,gray,false);
 if(endpoint.isEmpty()){
  add(content,label("Liga-te à tua família",26,ink,true),-1,-2,12);
  add(content,label("Pede o endereço do servidor ao responsável pela lista. Depois de guardares a ligação, introduz o código da família.",16,gray,false),-1,-2,12);
  add(content,btn("Configurar ligação",jade,v->settings(false)),-1,52,18);
  return;
 }
 if(login){
 add(content,label("Lista da família",26,ink,true),-1,-2,12);
 add(content,label(host(),13,gray,false),-1,-2,4);
 status.setText("Introduz o código uma vez. A sessão fica protegida neste telemóvel.");add(content,status,-1,-2,12);
 field=input("Código da família");field.setSingleLine();field.setInputType(129);field.setImportantForAutofill(2);add(content,field,-1,56,18);
 add(content,btn("Entrar",jade,v->{if(busy)return;String inputCode=field.getText().toString().trim().toLowerCase(Locale.ROOT);if(!inputCode.matches("[a-f0-9]{24}")){field.setError("Confirma os 24 caracteres do código.");return;}key=inputCode;request("list",null);}),-1,52,10);
 return;}
 LinearLayout tabs=box(false);tabsRow=tabs;add(content,tabs,-1,46,0);
 tab=btn("Lista atual",past?white:navy,v->switchTab(false));history=btn("Histórico",past?navy:white,v->switchTab(true));
 add(tabs,tab,0,-1,0);add(tabs,new View(this),7,1,0);add(tabs,history,0,-1,0);
 title=label(past?"Últimas compras":"Próxima compra",23,ink,true);if(past)add(content,title,-1,-2,12);
 else{
  LinearLayout heading=box(false);heading.setGravity(Gravity.CENTER_VERTICAL);add(content,heading,-1,-2,5);
  add(heading,title,0,-2,0);
  optionsButton=btn("Preferências",white,v->{
   if(shopping){shoppingMode(false);return;}
   viewOptions("current",()->shoppingMode(shopping));
  });
  add(heading,optionsButton,-2,48,0);
 }
 add(content,status,-1,-2,3);
 if(!past){
 LinearLayout row=box(false);entryRow=row;add(content,row,-1,52,12);
 field=input(getResources().getConfiguration().screenWidthDp<400?"Artigo":"Artigo e quantidade");field.setContentDescription("Artigo e quantidade");field.setSingleLine();field.setImeOptions(6);field.setOnEditorActionListener((v,a,e)->{if(a!=6)return false;submit();return true;});
 add(row,field,0,-1,0);add(row,new View(this),6,1,0);Button voice=btn("Voz",white,v->speak());
 voice.setCompoundDrawablesWithIntrinsicBounds(0,getResources().getIdentifier("microphone","drawable",getPackageName()),0,0);
 pad(voice,2,4);voice.setContentDescription("Voz, ditar artigos");add(row,voice,54,-1,0);
  aiButton=btn("IA",0xffe6f8f2,v->aiOptions());
  aiButton.setCompoundDrawablesWithIntrinsicBounds(0,getResources().getIdentifier("sparkles","drawable",getPackageName()),0,0);
  pad(aiButton,2,4);aiButton.setContentDescription("Sugestões por IA");aiButton.setTooltipText("Sugestões por IA");
  LinearLayout.LayoutParams aiLayout=new LinearLayout.LayoutParams(dp(48),-1);
  aiLayout.setMarginStart(dp(6));row.addView(aiButton,aiLayout);
  aiButton.setVisibility(aiEnabled?View.VISIBLE:View.GONE);
 add(row,new View(this),5,1,0);
 ImageButton scan=new ImageButton(this);bg(scan,white);
 scan.setImageResource(getResources().getIdentifier("barcode","drawable",getPackageName()));
 scan.setContentDescription("Ler código de barras");scan.setTooltipText("Ler código de barras");
 scan.setOnClickListener(v->startBarcode());add(row,scan,48,-1,0);
 add(row,new View(this),5,1,0);Button plus=btn("+",jade,v->editItem(null,null));plus.setTextSize(24);plus.setContentDescription("Adicionar");add(row,plus,48,-1,0);
 }
 ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);
 list=box(true);scroll.addView(list);
 pullRefresh=new PullRefreshLayout(this,scroll,()->{
  if(page!=0||login||dragging)return false;
  if(busy)return refreshing;
  request(past?"history":"list",null);
  return true;
 });
 add(content,pullRefresh,-1,0,6);
 if(!past){
  undoButton=btn("Desfazer",jade,v->undoRemoval());add(content,undoButton,-1,48,5);
  undoButton.setVisibility(View.GONE);
  finishBtn=btn("Concluir compra",navy,v->choose(current,true));add(content,finishBtn,-1,50,8);}
 try{display(new JSONArray(read(past?"history":"list","[]")));}catch(Exception ignored){}
 if(shopping)shoppingMode(true);
 if(offset>0)scroll.post(()->scroll.scrollTo(0,offset));
 if(refresh)request(past?"history":"list",null);
 }
 PullRefreshLayout pullRefresh;
 void stopRefresh(){
  if(pullRefresh!=null)pullRefresh.setBusy(false);
 }
 void switchTab(boolean next){if(pendingRemoval())return;if(busy){note("Aguarda a sincronização.");return;}if(past!=next){past=next;screen();}else request(past?"history":"list",null);}
 void about(){
 AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle("MaravilhaBasket "+installedVersion()).setMessage("Desenvolvido por Rui Ribeiro\nGitHub · @ruialexrib").setPositiveButton("Fechar",null).setNeutralButton("GitHub",(d,i)->{try{startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(UpdatePolicy.REPOSITORY)));}catch(Exception e){note(UpdatePolicy.REPOSITORY);}});
 if(UpdatePolicy.APP.equals(getPackageName()))b.setNegativeButton("Verificar atualizações",(d,i)->updates.check(true));
 b.show();}
 void viewOptions(String basket,Runnable refresh){
  if(busy&&!refreshing){note("Aguarda a sincronização.");return;}
  LinearLayout options=box(true);pad(options,18,6);
  CheckBox mode=new CheckBox(this);
  if(basket.equals("current")){
   mode.setText("Modo supermercado");add(options,mode,-1,-2,0);
   add(options,label("Texto maior, menos botões e ecrã sempre ligado enquanto compras.",14,gray,false),-1,-2,4);
  }
  CheckBox group=new CheckBox(this);group.setText("Agrupar por categoria");
  group.setChecked(prefs.getBoolean("group."+basket,true));add(options,group,-1,-2,0);
  CheckBox showDates=new CheckBox(this);showDates.setText("Mostrar data de adição");
  showDates.setChecked(prefs.getBoolean("dates."+basket,true));add(options,showDates,-1,-2,0);
  add(options,label("Ordenação",16,ink,true),-1,-2,12);
  RadioGroup dates=new RadioGroup(this);
  RadioButton newest=new RadioButton(this),oldest=new RadioButton(this);
  newest.setText("Adicionados mais recentemente");oldest.setText("Adicionados há mais tempo");
  dates.addView(newest);dates.addView(oldest);
  RadioButton custom=new RadioButton(this);custom.setText("Ordem personalizada");dates.addView(custom);
  dates.check((prefs.getBoolean("custom."+basket,false)?custom:prefs.getBoolean("oldest."+basket,false)?oldest:newest).getId());
  add(options,dates,-1,-2,4);
  add(options,label("Mantém o dedo no nome e arrasta para mudar a ordem dentro de cada grupo.",14,gray,false),-1,-2,8);
  ScrollView scroll=new ScrollView(this);scroll.addView(options);
  new AlertDialog.Builder(this).setTitle("Preferências").setView(scroll)
   .setNegativeButton("Cancelar",null).setPositiveButton("Aplicar",(d,i)->{
    prefs.edit().putBoolean("dates."+basket,showDates.isChecked()).putBoolean("custom."+basket,custom.isChecked()).putBoolean("group."+basket,group.isChecked()).putBoolean("oldest."+basket,oldest.isChecked()).apply();
    if(basket.equals("current"))shopping=mode.isChecked();
    refresh.run();
   }).show();
 }
 final java.text.SimpleDateFormat addedFormat=new java.text.SimpleDateFormat("dd/MM/yyyy · HH:mm",new Locale("pt","PT"));
 String addedDate(JSONObject item){
  long stamp=item.optLong("addedAt",-1);
  if(stamp<0)return "Sem data de adição";
  return addedFormat.format(new Date(stamp));
 }
 LinearLayout datedItem(JSONObject item,TextView product,String basket){
  LinearLayout block=box(true);add(block,product,-1,-2,0);
  String summary=ItemDetails.summary(item);
  if(!summary.isEmpty()){
   TextView detail=label(summary,shopping?18:15,0xff095842,false);
   detail.setPadding(dp(product instanceof CheckBox?42:0),0,dp(4),dp(6));add(block,detail,-1,-2,0);
  }
  if(shopping||!prefs.getBoolean("dates."+basket,true))return block;
  TextView date=label(addedDate(item),12,gray,false);
  if(item.optLong("addedAt",-1)>=0)date.setContentDescription("Adicionado a "+date.getText());
  date.setPadding(dp(product instanceof CheckBox?42:0),0,0,dp(7));
  add(block,date,-1,-2,0);return block;
 }
 ArrayList<JSONObject> orderedItems(JSONArray data,boolean group,String basket){
  boolean oldest=prefs.getBoolean("oldest."+basket,false);
  Map<String,Integer> rank=new HashMap<>();
  if(prefs.getBoolean("custom."+basket,false)){
   for(String id:prefs.getString("order."+basket,"").split(","))rank.put(id,rank.size());
  }
  ArrayList<JSONObject> sorted=new ArrayList<>();
  for(int i=0;i<data.length();i++)sorted.add(data.optJSONObject(i));
  java.text.Collator order=java.text.Collator.getInstance(new Locale("pt","PT"));
  sorted.sort((a,b)->{
   int state=Integer.compare(a.optInt("done"),b.optInt("done"));
   if(state!=0)return state;
   if(group){
    String x=a.optString("category"),y=b.optString("category");
    int other=Boolean.compare(x.equals("Outros"),y.equals("Outros"));
    if(other!=0)return other;
    int section=order.compare(x,y);
    if(section!=0)return section;
   }
   if(!rank.isEmpty()){
    int position=Integer.compare(rank.getOrDefault(a.optString("id"),Integer.MAX_VALUE),rank.getOrDefault(b.optString("id"),Integer.MAX_VALUE));
    if(position!=0)return position;
   }
   return BasketActions.compare(a.optLong("addedAt",-1),b.optLong("addedAt",-1),oldest);
  });
  return sorted;
 }
 boolean dragging,refreshing;
 void draggable(LinearLayout row,TextView handle,JSONObject item,ArrayList<JSONObject> sorted,String basket,boolean group){
  handle.setOnLongClickListener(v->{
   if(busy&&!refreshing){note("Aguarda a sincronização.");return true;}
   dragging=row.startDragAndDrop(ClipData.newPlainText("",""),new View.DragShadowBuilder(row),row,0);
   return true;
  });
  row.setTag(item);
  row.setOnDragListener((target,event)->{
   if(!(event.getLocalState() instanceof LinearLayout))return false;
   LinearLayout source=(LinearLayout)event.getLocalState();
   if(source.getParent()!=row.getParent()||!(source.getTag() instanceof JSONObject))return false;
   JSONObject moving=(JSONObject)source.getTag();
   if(moving.optInt("done")!=item.optInt("done")||group&&!moving.optString("category").equals(item.optString("category")))return false;
   switch(event.getAction()){
    case DragEvent.ACTION_DRAG_ENTERED:
     if(row!=source)row.setAlpha(0.55f);
     break;
    case DragEvent.ACTION_DRAG_EXITED:row.setAlpha(1f);break;
    case DragEvent.ACTION_DRAG_ENDED:row.setAlpha(1f);dragging=false;break;
    case DragEvent.ACTION_DROP:
     if(row==source)return true;
     LinearLayout parent=(LinearLayout)row.getParent();
     int index=parent.indexOfChild(row);
     BasketActions.move(sorted,sorted.indexOf(moving),sorted.indexOf(item));
     ArrayList<String> ids=new ArrayList<>();
     for(JSONObject x:sorted)ids.add(x.optString("id"));
     prefs.edit().putBoolean("custom."+basket,true).putString("order."+basket,android.text.TextUtils.join(",",ids)).apply();
     parent.removeView(source);parent.addView(source,index);
     dragging=false;
     break;
   }
   return true;
  });
 }
 void addCategoryButton(LinearLayout row,JSONObject item,String trip){
  if(!item.has("category"))return;
  ImageButton tag=new ImageButton(this);
  tag.setImageResource(getResources().getIdentifier("category","drawable",getPackageName()));
  String hint="Alterar categoria de "+item.optString("name")+" · "+item.optString("category");
  tag.setContentDescription(hint);tag.setTooltipText(hint);bg(tag,0);
  tag.setOnClickListener(v->categoryPicker(item,trip));add(row,tag,48,48,0);
 }
 void categoryPicker(JSONObject item,String trip){
  if(busy){note("Aguarda a sincronização.");return;}
  busy=true;String token=session;
  new Thread(()->{
   try{
    JSONArray labels=call(new JSONObject().put("op","categories"),"",token,"").getJSONObject(0).getJSONArray("labels");
    String[] choices=new String[labels.length()];
    for(int i=0;i<choices.length;i++)choices[i]=labels.getString(i);
    runOnUiThread(()->{
     if(isDestroyed())return;busy=false;
     new AlertDialog.Builder(this).setTitle(item.optString("name")+" · Escolher categoria")
      .setSingleChoiceItems(choices,Arrays.asList(choices).indexOf(item.optString("category")),(d,i)->{
       if(busy){note("Aguarda a sincronização.");return;}
       Map<String,Object> args=new HashMap<>();
       args.put("id",item.optString("id"));args.put("name",item.optString("name"));args.put("category",choices[i]);
       if(trip!=null)args.put("trip",trip);
       d.dismiss();request("categorySet",args);
      }).setNegativeButton("Cancelar",null).show();
    });
   }catch(Exception e){runOnUiThread(()->{
    if(isDestroyed())return;busy=false;
    if("HTTP403".equals(e.getMessage()))reset();else note("Não foi possível obter as categorias.");
   });}
  }).start();
 }
 void showTrip(JSONObject trip,String date,JSONArray entries,int purchased){
  if(busy){note("A atualizar o histórico. Tenta novamente.");return;}
  if(page!=3)historyOffset=((ScrollView)list.getParent()).getScrollY();
  panel(3,"Detalhes da compra");
  int missing=entries.length()-purchased;
  LinearLayout overview=card(date,purchased+" de "+entries.length()+" comprados");
  status=label("",14,gray,false);add(overview,status,-1,-2,0);
  if(missing>0)action(overview,"Passar artigos em falta",false,v->choose(entries,false));
  if(entries.length()==0)add(overview,label("Compra sem artigos.",16,gray,false),-1,-2,4);
  String basket=trip.optString("id");
  action(overview,"Preferências",false,v->viewOptions(basket,()->showTrip(trip,date,entries,purchased)));
  boolean group=prefs.getBoolean("group."+basket,true);
  ArrayList<JSONObject> sorted=orderedItems(entries,group,basket);
  for(int state=0;state<=1;state++){
   int count=state==0?missing:purchased;
   if(count==0)continue;
   String heading=state==0?"Em falta":"Comprados";
   LinearLayout body=card(heading+" · "+count,"");
   String section="";
   for(JSONObject item:sorted){
    if(item==null||item.optInt("done")!=state)continue;
    String category=item.optString("category");
    if(group&&!section.equals(category)){section=category;add(body,label(category,15,0xff095842,true),-1,-2,12);}
    LinearLayout row=box(false);row.setGravity(Gravity.CENTER_VERTICAL);add(body,row,-1,-2,4);
    TextView product=label(item.optString("name"),16,ink,false);
    draggable(row,product,item,sorted,basket,group);
    pad(product,0,4);add(row,datedItem(item,product,basket),0,-2,0);addCategoryButton(row,item,trip.optString("id"));View divider=new View(this);divider.setBackgroundColor(line);add(body,divider,-1,1,0);
   }
  }
  action(column,"Eliminar compra do histórico",true,v->
   new AlertDialog.Builder(this).setTitle("Eliminar esta compra?")
    .setMessage(date+"\n\nA compra será eliminada do histórico de toda a família. A lista atual e as cópias de segurança ficam intactas.")
    .setNegativeButton("Cancelar",null).setPositiveButton("Eliminar",(d,i)->{
     Map<String,Object> args=new HashMap<>();
     args.put("id",trip.optString("id"));args.put("stamp",trip.optLong("stamp",-1));args.put("confirm",true);
     request("removeTrip",args);
    }).show());
 }
 final BasketActions edits=new BasketActions();
 boolean acceptsEdits;
 int remaining;
 void remainingTitle(int left){
  title.setText(left==0?"Tudo comprado":left==1?"Falta 1 artigo":"Faltam "+left+" artigos");
 }
 void mark(CheckBox cb,String id){
  boolean done=cb.isChecked();
  if(busy&&!acceptsEdits){cb.setChecked(!done);note("Aguarda a sincronização.");return;}
  cb.setButtonTintList(android.content.res.ColorStateList.valueOf(done?0xff13805f:gray));
  cb.setPaintFlags(done?cb.getPaintFlags()|16:cb.getPaintFlags()&~16);
  cb.setTextColor(done?gray:ink);
  remaining+=done?-1:1;
  remainingTitle(remaining);
  // Keep rows stable while tapping. Repeated taps replace the queued state.
  last="";
  edits.check(id,done);
  status.setText("A guardar marcações…");
  if(!busy)sendEdit();
 }
 BarcodeScan scanner;
 AlertDialog lookup;
 static final int CAMERA_REQUEST=28;
 boolean canAdd(){return !isDestroyed()&&!isFinishing()&&!login&&!past&&!shopping&&page==0&&!session.isEmpty();}
 void stopBarcode(){
  if(scanner!=null)scanner.close();
  if(lookup!=null){lookup.dismiss();lookup=null;}
 }
 void startBarcode(){
  if(!canAdd()||scanner!=null||lookup!=null)return;
  if(busy&&!refreshing){note("Aguarda a sincronização.");return;}
  if(checkSelfPermission(android.Manifest.permission.CAMERA)!=0){
   requestPermissions(new String[]{android.Manifest.permission.CAMERA},CAMERA_REQUEST);return;
  }
  scanner=new BarcodeScan(this);scanner.show();
 }
 void scanFallback(String message){
  if(!canAdd())return;
  new AlertDialog.Builder(this).setTitle(message).setItems(new String[]{"Introduzir manualmente","Adicionar por voz"},(d,i)->{
   if(!canAdd())return;
   if(i==0)editItem(null,null);else speak();
  }).setNegativeButton("Cancelar",null).show();
 }
 void lookupBarcode(String code){
  if(!canAdd())return;
  AlertDialog wait=new AlertDialog.Builder(this).setTitle("A procurar o produto…")
   .setMessage("A consultar o Open Food Facts.").setNegativeButton("Cancelar",null).create();
  lookup=wait;wait.setOnDismissListener(d->{if(lookup==wait)lookup=null;});wait.show();
  new Thread(()->{
   String result="",error="Produto não encontrado";
   try{result=ProductLookup.find(code);}
   catch(UnknownHostException|NoRouteToHostException e){error="Sem ligação à Internet";}
   catch(Exception e){error="Não foi possível consultar o Open Food Facts";}
   final String name=result,message=error;
   runOnUiThread(()->{
    if(lookup!=wait||!wait.isShowing()||!canAdd())return;
    lookup=null;wait.dismiss();
    if(name.isEmpty())scanFallback(message);else editItem(null,null,name);
   });
  },"ProductLookup").start();
 }
 void editItem(JSONObject item,CheckBox product){editItem(item,product,null);}
 void editItem(JSONObject item,CheckBox product,String scanned){
  boolean adding=item==null;
  String previous=adding?"":item.optString("name"),before=adding?"":ItemDetails.raw(item);
  JSONArray details=adding?new JSONArray():ItemDetails.details(item);
  EditText value=input("Artigo");
  value.setSingleLine();value.setText(scanned!=null?scanned:adding?field.getText().toString():previous);value.setSelection(value.length());
  LinearLayout form=box(true);pad(form,20,8);
  if(scanned!=null){
   add(form,label("Open Food Facts · ODbL · Confirma o produto e o tamanho da embalagem.",14,gray,false),-1,-2,4);
   value.setSingleLine(false);value.setMaxLines(4);value.setMinHeight(dp(54));
  }
  add(form,value,-1,scanned==null?54:-2,0);
  add(form,label("Quantidade e unidade",15,ink,true),-1,-2,12);
  LinearLayout line=box(false);add(form,line,-1,52,4);
  EditText amount=input("Quantidade");amount.setContentDescription("Quantidade");
  amount.setSingleLine();amount.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
  amount.setKeyListener(android.text.method.DigitsKeyListener.getInstance("0123456789.,"));
  amount.setRawInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
  amount.setText(details.optString(0,"1").replace('.',','));amount.setSelectAllOnFocus(true);
  amount.setGravity(Gravity.CENTER);pad(amount,2,0);
  Button minus=btn("−",white,v->step(amount,-1)),plus=btn("+",white,v->step(amount,1));
  minus.setContentDescription("Diminuir quantidade");plus.setContentDescription("Aumentar quantidade");
  add(line,minus,44,48,0);add(line,amount,0,48,0);add(line,plus,44,48,0);
  Spinner unit=new Spinner(this);unit.setContentDescription("Unidade");
  unit.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,ItemDetails.UNITS));
  unit.setSelection(Math.max(0,Arrays.asList(ItemDetails.UNITS).indexOf(details.optString(1))));
  add(line,unit,94,48,0);
  add(form,label("Notas para a família",15,ink,true),-1,-2,12);
  EditText notes=input("Ex.: sem lactose");notes.setText(details.optString(2));notes.setMinLines(2);notes.setMaxLines(5);
  notes.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(240)});
  notes.setContentDescription("Notas partilhadas com a família");
  add(form,notes,-1,-2,4);
  ScrollView scroll=new ScrollView(this);scroll.addView(form);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle(adding?"Adicionar artigo":"Editar artigo").setView(scroll)
   .setNegativeButton("Cancelar",null).setPositiveButton(adding?"Adicionar":"Guardar",null).show();
  dialog.getButton(-1).setOnClickListener(v->{
   String name=value.getText().toString().trim(),qty=amount.getText().toString().trim().replace(',','.');
   if(name.isEmpty()||name.length()>120||name.contains("\n")||name.contains("\r")){value.setError("Indica um artigo com até 120 caracteres.");return;}
   if(!BasketActions.validAmount(qty)){amount.setError("Indica um valor positivo até 99 999,999.");return;}
   String detail=new JSONArray().put(new java.math.BigDecimal(qty).stripTrailingZeros().toPlainString()).put(unit.getSelectedItem().toString()).put(notes.getText().toString().trim().replace('\r',' ')).toString();
   if(busy&&(adding||!acceptsEdits)){note("Aguarda a sincronização.");return;}
   dialog.dismiss();
   if(adding){
    Map<String,String> args=new HashMap<>();args.put("name",name);args.put("details",detail);
    request("addDetailed",args,scanned!=null);return;
   }
   if(previous.equals(name)&&before.equals(detail))return;
   last="";product.setText(name);product.setTag(detail);
   edits.save(item.optString("id"),previous,name,before,detail);
   status.setText("A guardar o artigo…");
   if(!busy)sendEdit();
  });
 }
 void step(EditText amount,int delta){
  String next=BasketActions.step(amount.getText().toString().replace(',','.'),delta);
  if(next!=null){amount.setText(next.replace('.',','));amount.setSelection(amount.length());}
 }
 void sendEdit(){
  BasketActions.Edit edit=edits.next();
  request(edit.operation(),edit.fields());
 }
 void display(JSONArray data)throws Exception{
 String snapshot=data.toString();
 if(last.equals(snapshot))return;
 list.removeAllViews();
 if(past){
 if(data.length()==0)add(list,label("As compras concluídas vão aparecer aqui.",16,gray,false),-1,-2,20);
 for(int i=0;i<data.length();i++){
 JSONObject o=data.getJSONObject(i);JSONArray entries=new JSONArray(o.getString("contents"));int n=0;
 for(int k=0;k<entries.length();k++)n+=entries.getJSONObject(k).getInt("done");
 String date=new java.text.SimpleDateFormat("dd MMM yyyy · HH:mm",new Locale("pt","PT")).format(new Date(o.getLong("stamp")));
 LinearLayout card=box(false);bg(card,white);pad(card,12,10);add(list,card,-1,-2,8);
 LinearLayout summary=box(true);add(card,summary,0,-2,0);
 add(summary,label(date,16,ink,true),-1,-2,0);
 final int boughtCount=n;
 String summaryText=n+" de "+entries.length()+" comprados";
 add(summary,label(summaryText,14,gray,false),-1,-2,3);
 Button details=btn("Detalhes",0xffe6f8f2,v->showTrip(o,date,entries,boughtCount));
 details.setTextColor(0xff095842);details.setContentDescription("Detalhes da compra de "+date);
 add(card,new View(this),6,1,0);add(card,details,-2,48,0);
 }
 }else{
 current=data;
 if(edits.deferredCount()>0){
  JSONArray visible=new JSONArray();
  for(int j=0;j<data.length();j++)if(!edits.hidden(data.getJSONObject(j).optString("id")))visible.put(data.getJSONObject(j));
  data=visible;
 }
 int n=0;
 for(int i=0;i<data.length();i++)n+=data.getJSONObject(i).getInt("done");
 int left=data.length()-n;finishBtn.setVisibility(data.length()==0?8:0);
 remaining=left;
 if(data.length()==0)title.setText("Próxima compra");else remainingTitle(left);
 if(data.length()==0)add(list,label(shopping?"O cesto está vazio. Sai do modo supermercado para adicionar artigos.":"Adiciona um artigo ou toca em Voz para ditar vários.",16,gray,false),-1,-2,22);
 boolean group=prefs.getBoolean("group.current",true);
 ArrayList<JSONObject> sorted=orderedItems(data,group,"current");
 String section="";
 for(int i=0;i<sorted.size();i++){
 JSONObject o=sorted.get(i);boolean bought=o.getInt("done")==1;String id=o.getString("id");
 if(i==left){section="";add(list,label("Comprados · "+n,16,gray,true),-1,-2,15);}
 String category=o.optString("category");
 if(group&&!section.equals(category)){section=category;add(list,label(category,16,0xff095842,true),-1,-2,12);}
 CheckBox cb=new CheckBox(this);cb.setButtonTintList(android.content.res.ColorStateList.valueOf(bought?0xff13805f:gray));cb.setText(o.getString("name"));cb.setTextSize(shopping?22:17);cb.setTextColor(bought?gray:ink);cb.setChecked(bought);if(bought)cb.setPaintFlags(cb.getPaintFlags()|16);
 cb.setOnClickListener(v->mark(cb,id));LinearLayout itemRow=box(false);bg(itemRow,white);bg(cb,0);
 itemRow.setGravity(Gravity.CENTER_VERTICAL);cb.setMinHeight(dp(shopping?68:48));pad(cb,10,3);
 if(!shopping)draggable(itemRow,cb,o,sorted,"current",group);
 add(itemRow,datedItem(o,cb,"current"),0,-2,0);
 if(shopping){add(list,itemRow,-1,-2,8);continue;}
 addCategoryButton(itemRow,o,null);
 ImageButton pencil=new ImageButton(this);
 pencil.setImageResource(getResources().getIdentifier("edit_item","drawable",getPackageName()));
 bg(pencil,0);pencil.setContentDescription("Editar "+o.getString("name"));pencil.setTooltipText("Editar artigo");
 pencil.setOnClickListener(v->{if(cb.getTag()!=null){note("A guardar o artigo…");return;}editItem(o,cb);});add(itemRow,pencil,48,48,0);
 ImageButton remove=new ImageButton(this);
 remove.setImageResource(getResources().getIdentifier("remove_item","drawable",getPackageName()));
 bg(remove,0);remove.setTooltipText("Retirar artigo");
 remove.setOnClickListener(v->{
  String itemName=cb.getText().toString();
  new AlertDialog.Builder(this).setTitle("Retirar «"+itemName+"»?").setMessage("O artigo vai sair da lista atual de toda a família. O histórico mantém-se.").setNegativeButton("Cancelar",null).setPositiveButton("Retirar",(dialog,which)->{
   if(busy&&!acceptsEdits){note("Aguarda a sincronização.");return;}
   last="";
   edits.defer(id,cb.isChecked(),itemName,cb.getTag() instanceof String?(String)cb.getTag():ItemDetails.raw(o));
   handler.removeCallbacks(commitRemoval);handler.postDelayed(commitRemoval,6000);
   int count=edits.deferredCount();
   undoButton.setText((count==1?"Artigo retirado":count+" artigos retirados")+" · Desfazer");
   undoButton.setVisibility(View.VISIBLE);
   if(itemRow.getParent()==list){itemRow.setVisibility(View.GONE);if(!cb.isChecked())remainingTitle(--remaining);}
   status.setText("Podes desfazer durante 6 segundos.");
  }).show();
 });
 remove.setContentDescription("Retirar "+o.getString("name")+" da lista atual");
 add(itemRow,remove,48,48,0);add(list,itemRow,-1,-2,8);
 }}
 last=snapshot;
 }
 void choose(JSONArray a,boolean closing){
 if(closing&&pendingRemoval())return;
 if(closing&&busy){note("Aguarda a sincronização antes de concluir.");return;}
 ArrayList<String> labels=new ArrayList<>(),ids=new ArrayList<>();
 ArrayList<JSONObject> choices=new ArrayList<>();
 for(int i=0;i<a.length();i++){JSONObject x=a.optJSONObject(i);if(x.optInt("done")==0){
 String name=x.optString("name");boolean exists=false;
 if(!closing)for(int j=0;j<current.length();j++)if(name.equalsIgnoreCase(current.optJSONObject(j).optString("name")))exists=true;
 if(!exists){
  String detail=ItemDetails.summary(x);
  labels.add(detail.isEmpty()?name:name+" · "+detail);ids.add(x.optString("id"));choices.add(x);
 }
 }}
 if(!closing&&labels.isEmpty()){note("Os artigos já estão na lista atual.");return;}
 boolean[] selected=new boolean[labels.size()];Arrays.fill(selected,true);
 AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle(closing?"Concluir compra":"Adicionar à lista atual");
 if(labels.isEmpty())b.setMessage("Guardar esta compra no histórico e começar uma lista vazia?");
 else b.setTitle(closing?"O que passa para a próxima compra?":"Artigos em falta").setMultiChoiceItems(labels.toArray(new String[0]),selected,(d,i,on)->selected[i]=on);
 b.setNegativeButton("Cancelar",null).setPositiveButton(closing?"Concluir":"Adicionar",(d,i)->{
 JSONArray picked=new JSONArray(),info=new JSONArray();
 for(int j=0;j<selected.length;j++)if(selected[j]){
  JSONObject item=choices.get(j);
  picked.put(closing?ids.get(j):item.optString("name"));
  info.put(item.isNull("details")?JSONObject.NULL:item.optString("details"));
 }
 Map<String,Object> args=new HashMap<>();
 if(closing){args.put("items",a);args.put("carry",picked);new AlertDialog.Builder(this).setTitle("Guardar no histórico?").setMessage("Artigos que passam para a próxima lista: "+picked.length()+". A alteração será visível para toda a família.").setPositiveButton("Guardar",(x,y)->request("finish",args)).setNegativeButton("Cancelar",null).show();}
 else if(picked.length()>30)note("Seleciona até 30 artigos de cada vez.");
 else if(picked.length()>0){args.put("names",picked);args.put("itemDetails",info);request("many",args);}
 }).show();}
 void submit(){String name=field.getText().toString().trim();if(name.isEmpty()||name.length()>120){field.setError("Indica um artigo com até 120 caracteres.");return;}request("add",Collections.singletonMap("name",name));}
 static final int LIST_MIC=7,DISH_MIC=8,LIST_VOICE=12,DISH_VOICE=13;
 static final String DISH_PROMPT="Diz o nome do prato, por exemplo, bacalhau com natas.";
 android.speech.SpeechRecognizer recognizer;
 AlertDialog listening;
 void stopVoice(){if(recognizer!=null){android.speech.SpeechRecognizer old=recognizer;recognizer=null;old.destroy();}if(listening!=null){listening.dismiss();listening=null;}}
 protected void onDestroy(){recipes.cancel();handler.removeCallbacks(commitRemoval);updates.close();handler.removeCallbacks(enterApp);stopVoice();super.onDestroy();}
 public void onRequestPermissionsResult(int n,String[] p,int[] g){super.onRequestPermissionsResult(n,p,g);
  if(n==FamilyAlerts.PERMISSION){
   if(g.length>0&&g[0]==0&&canAddNotifications())notificationAction();
   else note("As notificações estão desativadas. Podes permiti-las nas definições do Android.");
   return;
  }
  if(n==CAMERA_REQUEST){
   if(g.length>0&&g[0]==0)startBarcode();else scanFallback("Sem acesso à câmara");
   return;
  }
  if((n==LIST_MIC||n==DISH_MIC)&&!login){
   if(g.length>0&&g[0]==0)speak(n==DISH_MIC);
   else note(n==DISH_MIC?"Sem acesso ao microfone. Podes escrever o prato.":"Sem acesso ao microfone. Podes escrever os artigos.");
  }
 }
 SharedPreferences voicePrefs(){return getSharedPreferences("voice_settings",MODE_PRIVATE);}
 boolean preferService(){return voicePrefs().getBoolean("useSystem",false);}
 void chooseVoice(boolean system){voicePrefs().edit().putBoolean("useSystem",system).apply();}
 void voiceOptions(){
  String mode=preferService()?"Serviço do telemóvel":"Tentar primeiro o ditado local";
  new AlertDialog.Builder(this).setTitle("Reconhecimento de voz").setMessage("Opção atual: "+mode+".\n\nO serviço do telemóvel pode enviar o áudio ao fornecedor para reconhecimento. O ditado local é processado no dispositivo.")
   .setPositiveButton("Usar sempre o serviço",(d,i)->{chooseVoice(true);note("Serviço do telemóvel selecionado.");})
   .setNegativeButton("Preferir local",(d,i)->{chooseVoice(false);note("O ditado local terá prioridade.");})
   .setNeutralButton("Cancelar",null).show();
 }
 void fallback(boolean dish,String reason){
  if(isDestroyed()||isFinishing()||login||page!=0)return;
  new AlertDialog.Builder(this).setTitle("Reconhecimento de voz").setMessage(reason+"\n\nO serviço do telemóvel pode enviar o áudio ao fornecedor. Se escolheres «Usar sempre», podes alterar a opção no menu Voz.")
   .setPositiveButton("Usar sempre",(d,i)->externalVoice(dish,true))
   .setNegativeButton("Só desta vez",(d,i)->externalVoice(dish,false))
   .setNeutralButton("Cancelar",null).show();
 }
 void speechError(boolean dish,int code){
  switch(code){
   case 6:case 7:note("Não percebi. Tenta novamente.");break;
   case 3:note("Não foi possível captar áudio. Verifica o microfone.");break;
   case 8:note("O serviço de voz está ocupado. Tenta novamente.");break;
   case 9:note("Verifica a permissão do microfone nas definições do Android.");break;
   case 12:fallback(dish,"O ditado local não suporta português de Portugal neste dispositivo.");break;
   case 13:fallback(dish,"O português de Portugal não está disponível localmente. Pode faltar a instalação do idioma.");break;
   default:fallback(dish,"O ditado local falhou (erro "+code+").");
  }
 }
 void speak(){speak(false);}
 void speak(boolean dish){
  if(dish&&!recipes.acceptsVoice())return;
  if(preferService()){externalVoice(dish,false);return;}
  if(Build.VERSION.SDK_INT<31||!android.speech.SpeechRecognizer.isOnDeviceRecognitionAvailable(this)){fallback(dish,"Este telemóvel não disponibiliza o ditado local à aplicação.");return;}
  if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=0){requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},dish?DISH_MIC:LIST_MIC);return;}
  try{
   stopVoice();
   recognizer=android.speech.SpeechRecognizer.createOnDeviceSpeechRecognizer(this);
   final android.speech.SpeechRecognizer active=recognizer;
   recognizer.setRecognitionListener(new android.speech.RecognitionListener(){
    public void onReadyForSpeech(Bundle b){}
    public void onBeginningOfSpeech(){}
    public void onRmsChanged(float f){}
    public void onBufferReceived(byte[] b){}
    public void onEndOfSpeech(){}
    public void onPartialResults(Bundle b){}
    public void onEvent(int i,Bundle b){}
    public void onError(int i){if(recognizer!=active)return;stopVoice();speechError(dish,i);}
    public void onResults(Bundle b){if(recognizer!=active)return;stopVoice();if(!login)voiceResult(dish,b==null?null:b.getStringArrayList(android.speech.SpeechRecognizer.RESULTS_RECOGNITION));}
   });
   listening=new AlertDialog.Builder(this).setTitle("Ditado no telemóvel").setMessage(dish?DISH_PROMPT:"Diz os artigos separados pela palavra «vírgula».").setNegativeButton("Cancelar",(d,i)->stopVoice()).setOnCancelListener(d->stopVoice()).show();
   recognizer.startListening(new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE,"pt-PT").putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,true).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM));
  }catch(Exception e){stopVoice();fallback(dish,"Não foi possível iniciar o ditado local.");}
 }
 void externalVoice(boolean dish,boolean remember){
 if(dish&&!recipes.acceptsVoice())return;

 Intent intent=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
 intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
 intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"pt-PT");intent.putExtra(RecognizerIntent.EXTRA_PROMPT,dish?DISH_PROMPT:"Diz, por exemplo, leite vírgula pão vírgula seis ovos");
 try{startActivityForResult(intent,dish?DISH_VOICE:LIST_VOICE);if(remember)chooseVoice(true);}catch(Exception e){chooseVoice(false);note("Serviço de voz indisponível. Verifica as definições do Android.");}}
 private String transferAdmin;
 private static final int EXPORT_JSON=51,EXPORT_XLSX=52,IMPORT_JSON=53;
 void chooseFile(String admin,int action){
  if(busy){note("A sincronizar. Tenta novamente.");return;}
  boolean importing=action==IMPORT_JSON,excel=action==EXPORT_XLSX;
  Intent picker=new Intent(importing?Intent.ACTION_OPEN_DOCUMENT:Intent.ACTION_CREATE_DOCUMENT);
  picker.addCategory(Intent.CATEGORY_OPENABLE);
  picker.setType(importing?"*/*":excel?"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet":"application/json");
  if(!importing){
   String stamp=new java.text.SimpleDateFormat("yyyyMMdd-HHmmss",Locale.ROOT).format(new Date());
   picker.putExtra(Intent.EXTRA_TITLE,"MaravilhaBasket-"+stamp+(excel?".xlsx":".json"));
  }
  transferAdmin=admin;busy=true;
  try{startActivityForResult(picker,action);}catch(Exception e){busy=false;transferAdmin=null;note("Não foi possível abrir o seletor de ficheiros.");}
 }
 void filesMenu(String admin){
  new AlertDialog.Builder(this).setTitle("Dados da família").setItems(new String[]{"Exportar Excel (.xlsx)","Exportar cópia JSON","Importar cópia JSON"},(d,i)->{
   int action=i==0?EXPORT_XLSX:i==1?EXPORT_JSON:IMPORT_JSON;
   if(action==IMPORT_JSON){chooseFile(admin,action);return;}
   new AlertDialog.Builder(this).setTitle("Exportar a lista e o histórico completo?").setMessage("O ficheiro não é encriptado. Escolhe uma pasta privada. Os códigos e as sessões ficam de fora.").setNegativeButton("Cancelar",null).setPositiveButton("Escolher destino",(x,y)->chooseFile(admin,action)).show();
  }).show();
 }
 void transferResult(int action,int result,Intent intent){
  String admin=transferAdmin;transferAdmin=null;
  if(admin==null){note("Volta a abrir a administração para repetir a operação.");return;}
  if(result!=RESULT_OK||intent==null||intent.getData()==null){busy=false;return;}
  android.net.Uri uri=intent.getData();
  if(!"content".equals(uri.getScheme())){busy=false;note("Localização inválida.");return;}
  note(action==IMPORT_JSON?"A verificar a cópia…":"A exportar a lista e o histórico…");
  new Thread(()->{
   try{
    if(action==IMPORT_JSON){
     ByteArrayOutputStream bytes=new ByteArrayOutputStream();
     try(InputStream in=getContentResolver().openInputStream(uri)){
      if(in==null)throw new IOException();
      byte[] buf=new byte[16384];int n;
      while((n=in.read(buf))!=-1){if(bytes.size()+n>15000000)throw new IOException("size");bytes.write(buf,0,n);}
     }
     JSONObject data=new JSONObject(bytes.toString("UTF-8"));
     if(!"MaravilhaBasket".equals(data.getString("format"))||data.getInt("version")!=1)throw new IOException("format");
     int items=data.getJSONArray("items").length(),trips=data.getJSONArray("trips").length();
     runOnUiThread(()->{
      if(isDestroyed())return;busy=false;
      new AlertDialog.Builder(this).setTitle("Importar cópia da família?").setMessage("Artigos na lista: "+items+"\nCompras no histórico: "+trips+"\n\nApenas serão acrescentados registos em falta. Os atuais são mantidos. Os outros familiares verão as alterações.").setNegativeButton("Cancelar",null).setPositiveButton("Importar",(d,i)->importData(admin,data)).show();
     });
    }else{
     JSONObject data=call(new JSONObject().put("op","export"),"","",admin).getJSONObject(0);
     try(OutputStream out=getContentResolver().openOutputStream(uri,"wt")){
      if(out==null)throw new IOException();
      if(action==EXPORT_XLSX)Workbook.write(data,out);
      else out.write(data.toString().getBytes("UTF-8"));
     }
     int n=data.getJSONArray("trips").length();
     transferDone("Exportação concluída. Compras no histórico: "+n+".",false);
    }
   }catch(Exception e){
    transferDone("size".equals(e.getMessage())?"O limite de importação é 15 MB.":action==IMPORT_JSON?"Não foi possível ler a cópia JSON da MaravilhaBasket.":"Exportação incompleta. Verifica a ligação e a pasta de destino.",false);
   }
  }).start();
 }
 void transferDone(String message,boolean refresh){
  runOnUiThread(()->{if(isDestroyed())return;busy=false;note(message);if(refresh&&!login)screen();});
 }
 void importData(String admin,JSONObject data){
  if(busy){note("A sincronizar. Tenta novamente.");return;}
  busy=true;
  new Thread(()->{
   try{
    JSONObject count=call(new JSONObject().put("op","import").put("data",data),"","",admin).getJSONObject(0);
    transferDone("Novos artigos: "+count.getInt("items")+". Novas compras: "+count.getInt("trips")+".",true);
   }catch(Exception e){transferDone("HTTP400".equals(e.getMessage())?"Ficheiro inválido. Nenhuma alteração.":"Importação por confirmar. Verifica a lista antes de repetir.",false);}
  }).start();
 }
 protected void onActivityResult(int code,int result,Intent data){
 super.onActivityResult(code,result,data);
 if(code==Updates.PERMISSION){updates.permissionResult();return;}
 if(code==CONFIRM_ADMIN){
  boolean approved=confirmingAdmin&&result==RESULT_OK&&secureLock();
  confirmingAdmin=false;
  if(approved){
   String saved="";
   try{saved=read("admin","");}catch(Exception e){prefs.edit().remove("admin").apply();}
   if(!saved.isEmpty()){panel(1,"Administração");card("A verificar o acesso…","");manage(saved,"devices",null,null);return;}
  }
  adminForm("Para entrar, introduz o código de administração.");return;
 }
 if(code>=EXPORT_JSON&&code<=IMPORT_JSON){transferResult(code,result,data);return;}
 if((code!=LIST_VOICE&&code!=DISH_VOICE)||result!=RESULT_OK||data==null||login)return;
 voiceResult(code==DISH_VOICE,data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS));
 }
 void voiceResult(boolean dish,ArrayList<String> words){
  if(dish)recipes.dictated(words);else review(words);
 }
 void review(ArrayList<String> words){
 if(words==null||words.isEmpty()||words.get(0)==null||words.get(0).length()>4096)return;
 EditText edit=input("Um artigo por linha");edit.setSingleLine(false);edit.setMinLines(3);edit.setMaxLines(8);
 edit.setText(words.get(0).replaceAll("(?iu)\\s*(?:\\bvírgula\\b|\\bvirgula\\b|\\bnova linha\\b|;|,(?!\\d))\\s*","\n").trim());
 AlertDialog dlg=new AlertDialog.Builder(this).setTitle("Confirma os artigos").setMessage("Escreve um artigo por linha.").setView(edit).setNegativeButton("Cancelar",null).setPositiveButton("Adicionar",null).show();
 dlg.getButton(-1).setOnClickListener(v->{JSONArray names=new JSONArray();for(String s:edit.getText().toString().split("\n"))if(!s.trim().isEmpty()){if(s.trim().length()>120){edit.setError("Máximo de 120 caracteres por artigo.");return;}names.put(s.trim());}
 if(names.length()==0||names.length()>30){edit.setError("Indica entre 1 e 30 artigos.");return;}if(!busy){many(names);dlg.dismiss();}else note("Aguarda a sincronização.");});
 }
 void many(JSONArray names){if(names.length()>30){note("Seleciona até 30 artigos de cada vez.");return;}request("many",Collections.singletonMap("names",names));}
 final RecipeAssistant recipes=new RecipeAssistant(this);
 volatile boolean aiEnabled,recipesEnabled;
 void aiOptions(){
  if(!recipesEnabled){habitualItems();return;}
  new AlertDialog.Builder(this).setTitle("Sugestões por IA")
   .setItems(new String[]{"Artigos habituais","Assistente de receitas"},(d,i)->{
    if(i==0)habitualItems();else recipes.open("",4);
   }).setNegativeButton("Cancelar",null).show();
 }
 void habitualItems(){
  new AlertDialog.Builder(this).setTitle("Sugestões por IA").setMessage("Enviar à GroqCloud os nomes e a frequência dos artigos comprados pelo menos duas vezes nas últimas dez compras e que faltam na lista?").setNegativeButton("Cancelar",null).setPositiveButton("Obter sugestões",(d,i)->request("suggest",null)).show();
 }

 void suggestions(JSONArray data){
  status.setText("Lista da família · Atualizada");
  if(data.length()==0){note("Não há artigos habituais em falta nas últimas dez compras.");return;}
  String[] labels=new String[data.length()];boolean[] checked=new boolean[data.length()];
  for(int i=0;i<labels.length;i++){
   JSONObject x=data.optJSONObject(i);
   labels[i]=x.optString("name")+" · "+x.optInt("count")+" compras";
  }
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Sugestões por IA").setMultiChoiceItems(labels,checked,(d,i,on)->checked[i]=on)
   .setNegativeButton("Cancelar",null).setPositiveButton("Guardar",null).show();
  dialog.getButton(-1).setOnClickListener(v->{
   JSONArray selected=new JSONArray();
   for(int i=0;i<checked.length;i++)if(checked[i])selected.put(data.optJSONObject(i).optString("name"));
   if(selected.length()==0){note("Seleciona os artigos a adicionar.");return;}
   if(busy){note("Aguarda a sincronização.");return;}
   dialog.dismiss();request("pick",Collections.singletonMap("names",selected));
  });
 }
 JSONArray call(JSONObject payload,String access,String token,String admin)throws Exception{
  return call(payload,access,token,admin,endpoint);
 }
 JSONArray call(JSONObject payload,String access,String token,String admin,String fixedEndpoint)throws Exception{
  HttpURLConnection c=(HttpURLConnection)new URL(fixedEndpoint).openConnection();
  try{
   c.setConnectTimeout(8500);c.setReadTimeout(20000);c.setInstanceFollowRedirects(false);c.setDoOutput(true);c.setRequestMethod("POST");c.setRequestProperty("Content-Type","application/json");
   if(!access.isEmpty())c.setRequestProperty("X-Cesto",access);
   if(!token.isEmpty())c.setRequestProperty("X-Device",token);
   if(!admin.isEmpty())c.setRequestProperty("X-Admin",admin);
   try(OutputStream out=c.getOutputStream()){out.write(payload.toString().getBytes("UTF-8"));}
   int code=c.getResponseCode();if(code!=200)throw new IOException("HTTP"+code);
   if("list".equals(payload.optString("op"))){
    aiEnabled="1".equals(c.getHeaderField("X-Basket-AI"));
    recipesEnabled=aiEnabled&&"1".equals(c.getHeaderField("X-Basket-Recipes"));
   }
   StringBuilder s=new StringBuilder();try(BufferedReader br=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8"))){String line;while((line=br.readLine())!=null)s.append(line);}
   return new JSONArray(s.toString());
  }finally{c.disconnect();}
 }
 void request(String op,Map<String,?> args){request(op,args,false);}
 void request(String op,Map<String,?> args,boolean preserveDraft){
  if(busy){note("A atualizar. Tenta novamente.");return;}busy=true;
  boolean reading=op.equals("list")||op.equals("history"),adding=op.equals("add")||op.equals("addDetailed");
  refreshing=op.equals("list");
  acceptsEdits=refreshing||op.equals("saveItem")||op.equals("check")||op.equals("removeItem")||(!past&&page==0&&(adding||op.equals("many")||op.equals("recipeAdd")||op.equals("pick")));
  if(login||!reading&&!op.equals("check"))status.setText("A sincronizar…");
  if(adding||login)field.setEnabled(false);
  String access=key,existing=session;
  new Thread(()->{
   try{
    String token=existing;
    if(existing.isEmpty()){
     token=random(32);String id=UUID.randomUUID().toString();
     call(new JSONObject().put("op","enroll").put("id",id).put("name",Build.MODEL).put("secret",token),access,"","");
     if(!prefs.edit().remove("key").putString("session",seal("session",token)).putString("id",seal("id",id)).commit())throw new IOException();
     session=token;deviceId=id;key="";
    }
    JSONObject payload=new JSONObject().put("op",op).put("id",UUID.randomUUID().toString());
    if(args!=null)for(String k:args.keySet())payload.put(k,args.get(k));
    JSONArray data=call(payload,"",token,"");
    if(op.equals("suggest")){
     runOnUiThread(()->{if(isDestroyed())return;busy=false;if(page==0&&!past&&!login)suggestions(data);});return;
    }
    boolean tripEdit=op.equals("categorySet")&&payload.has("trip");
    String cache=tripEdit||op.equals("history")||op.equals("removeTrip")?"history":"list";
    if(!op.equals("logout")&&!read(cache,"").equals(data.toString()))prefs.edit().putString(cache,seal(cache,data.toString())).apply();
    runOnUiThread(()->{
     if(isDestroyed())return;busy=false;
     acceptsEdits=false;refreshing=false;stopRefresh();
     if(dragging&&op.equals("list"))return;
     if(op.equals("logout")){reset();return;}
     if(tripEdit){
      try{
       for(int i=0;i<data.length();i++){
        JSONObject trip=data.getJSONObject(i);
        if(!trip.getString("id").equals(payload.optString("trip")))continue;
        JSONArray entries=new JSONArray(trip.getString("contents"));int purchased=0;
        for(int j=0;j<entries.length();j++)purchased+=entries.getJSONObject(j).getInt("done");
        String date=new java.text.SimpleDateFormat("dd MMM yyyy · HH:mm",new Locale("pt","PT")).format(new Date(trip.getLong("stamp")));
        showTrip(trip,date,entries,purchased);return;
       }
      }catch(Exception ignored){}
      screen();return;
     }
     if(op.equals("removeTrip")){screen(false);note("Compra eliminada do histórico.");return;}
     if(login){screen();return;}
     if(op.equals("list")&&!past&&aiButton!=null)aiButton.setVisibility(aiEnabled?View.VISIBLE:View.GONE);
     if(adding){field.setEnabled(true);if(!preserveDraft)field.setText("");}
     if(op.equals("removeItem"))note("Artigo retirado da lista.");
     if(edits.hasNext()){
      current=data;
      sendEdit();return;
     }
     if(op.equals("finish")){
      if(shopping)shoppingMode(false);
      if(data.length()==0)prefs.edit().remove("order.current").apply();
      note("Compra guardada no histórico.");
     }
     if(past&&!op.equals("history")){past=false;screen();return;}
     try{display(data);status.setText(past?"Até 50 compras · Mais recentes primeiro":"Lista da família · Atualizada");}catch(Exception e){status.setText("Não foi possível ler a lista.");}
    });
   }catch(Exception e){runOnUiThread(()->{if(isDestroyed())return;busy=false;if(login||adding)field.setEnabled(true);if(login)key="";
    acceptsEdits=false;refreshing=false;stopRefresh();
    if((op.equals("saveItem")||op.equals("addDetailed"))&&"HTTP400".equals(e.getMessage())){
     note("Para guardar os detalhes, atualiza o servidor para a versão 2.12.");
     if(edits.hasNext())sendEdit();else{try{display(current);}catch(Exception ignored){}}
     return;
    }
    if((op.equals("saveItem")||op.equals("removeItem"))&&"HTTP409".equals(e.getMessage())){
     note("O artigo foi alterado ou já não está na lista.");
     if(edits.hasNext())sendEdit();else{
      try{display(current);}catch(Exception ignored){}
      request("list",null);
     }
     return;
    }
    if(op.equals("list")&&edits.hasNext()&&!"HTTP403".equals(e.getMessage())){sendEdit();return;}
    if(op.equals("check")||op.equals("removeItem")||op.equals("saveItem")||edits.hasNext()){
     edits.clear();
     if(!"HTTP403".equals(e.getMessage())){
      try{display(current);}catch(Exception ignored){}
      note("Não foi possível confirmar todas as alterações. Verifica a lista.");
      status.setText("Alterações por confirmar");
      request("list",null);return;
     }
    }
    if(op.equals("categorySet")&&"HTTP409".equals(e.getMessage())){note("O artigo já não está disponível.");screen();return;}
    if(op.equals("removeTrip")&&!"HTTP403".equals(e.getMessage())){
     if("HTTP409".equals(e.getMessage())){note("A compra já não está disponível. A atualizar o histórico.");screen();return;}
     String message="HTTP400".equals(e.getMessage())?"O servidor precisa da versão 2.6 para eliminar compras.":"Eliminação por confirmar. Volta ao histórico para verificar.";
     status.setText(message);note(message);return;
    }
    if(op.equals("recipeAdd")&&"HTTP409".equals(e.getMessage())){note("A IA já não está configurada.");request("list",null);return;}
    if("HTTP409".equals(e.getMessage())){note("A lista mudou. Confirma os artigos na lista atualizada.");request("list",null);return;}
    if(op.equals("suggest")&&!"HTTP403".equals(e.getMessage())){
     String msg="HTTP429".equals(e.getMessage())?"Aguarda 15 segundos antes de voltar a pedir sugestões.":"Sugestões indisponíveis. Verifica a ligação e a configuração da GroqCloud.";
     status.setText(msg);note(msg);return;
    }
    if("HTTP403".equals(e.getMessage())){if(login){status.setText("Código da família inválido.");return;}reset();status.setText("Sessão expirada ou revogada. Introduz o código atual da família.");return;}
    if(login&&!session.isEmpty()){screen();return;}
    if("HTTP429".equals(e.getMessage())){status.setText("Demasiadas tentativas. Aguarda 10 minutos.");return;}
    if("HTTP503".equals(e.getMessage())){status.setText("Não foi possível guardar a cópia. Compra por concluir.");return;}
    status.setText("Falha na sincronização. Verifica a ligação.");
    if(!reading)note("Alteração por confirmar. Verifica a lista.");
   });}
  }).start();
 }
}
