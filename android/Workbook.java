package pt.ruialexrib.maravilhabasket;

import java.io.*;
import java.util.*;
import java.util.zip.*;
import org.json.*;

final class Workbook {
 private static final String NS="http://schemas.openxmlformats.org/spreadsheetml/2006/main";
 private static final String REL="http://schemas.openxmlformats.org/officeDocument/2006/relationships";
 private static final String TYPES="application/vnd.openxmlformats-officedocument.spreadsheetml.";
 private static final String RELS="<Relationships xmlns='http://schemas.openxmlformats.org/package/2006/relationships'>";
 private final ZipOutputStream out;
 private int line;
 private Workbook(OutputStream stream){out=new ZipOutputStream(new BufferedOutputStream(stream));}
 static void write(JSONObject data,OutputStream stream)throws Exception{
  Workbook file=new Workbook(stream);
  try{file.create(data);}finally{file.out.close();}
 }
 private void text(String s)throws IOException{out.write(s.getBytes("UTF-8"));}
 private void entry(String path,String content)throws IOException{
  out.putNextEntry(new ZipEntry(path));text("<?xml version='1.0' encoding='UTF-8'?>"+content);
 }
 private String escape(String s){
  return s.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F\\uFFFE\\uFFFF]","").replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
 }
 private void row(String... values)throws IOException{
  if(++line>1048576)throw new IOException("Excel");
  StringBuilder xml=new StringBuilder("<row ht='23' customHeight='1'>");
  for(String v:values){
   int style=line==1?1:"Purchased".equals(v)?2:line%2==0?3:0;
   xml.append("<c t='inlineStr' s='").append(style).append("'><is><t xml:space='preserve'>").append(escape(v)).append("</t></is></c>");
  }
  text(xml.append("</row>").toString());
 }
 private void sheet(int n,String... headings)throws IOException{
  line=0;entry("xl/worksheets/sheet"+n+".xml","<worksheet xmlns='"+NS+"'><sheetViews><sheetView workbookViewId='0'><pane ySplit='1' topLeftCell='A2' activePane='bottomLeft' state='frozen'/></sheetView></sheetViews><cols>");
  int[] widths=n==1?new int[]{60,22,44,24,16,14,55}:new int[]{24,60,22,44,44,24,16,14,55};
  for(int j=1;j<=widths.length;j++)text("<col min='"+j+"' max='"+j+"' width='"+widths[j-1]+"' customWidth='1'/>");
  text("</cols><sheetData>");row(headings);
 }
 private void end(String col)throws IOException{text("</sheetData><autoFilter ref='A1:"+col+line+"'/></worksheet>");}
 private String state(JSONObject item)throws Exception{return item.getInt("done")==1?"Purchased":"To buy";}
 private void create(JSONObject data)throws Exception{
  entry("[Content_Types].xml","<Types xmlns='http://schemas.openxmlformats.org/package/2006/content-types'><Default Extension='rels' ContentType='application/vnd.openxmlformats-package.relationships+xml'/><Default Extension='xml' ContentType='application/xml'/><Override PartName='/xl/workbook.xml' ContentType='"+TYPES+"sheet.main+xml'/><Override PartName='/xl/styles.xml' ContentType='"+TYPES+"styles+xml'/><Override PartName='/xl/worksheets/sheet1.xml' ContentType='"+TYPES+"worksheet+xml'/><Override PartName='/xl/worksheets/sheet2.xml' ContentType='"+TYPES+"worksheet+xml'/></Types>");
  entry("_rels/.rels",RELS+"<Relationship Id='rId1' Type='"+REL+"/officeDocument' Target='xl/workbook.xml'/></Relationships>");
  entry("xl/workbook.xml","<workbook xmlns='"+NS+"' xmlns:r='"+REL+"'><sheets><sheet name='Current list' sheetId='1' r:id='rId1'/><sheet name='History' sheetId='2' r:id='rId2'/></sheets></workbook>");
  entry("xl/_rels/workbook.xml.rels",RELS+"<Relationship Id='rId1' Type='"+REL+"/worksheet' Target='worksheets/sheet1.xml'/><Relationship Id='rId2' Type='"+REL+"/worksheet' Target='worksheets/sheet2.xml'/><Relationship Id='rId3' Type='"+REL+"/styles' Target='styles.xml'/></Relationships>");
  String fonts="<fonts count='2'><font><sz val='11'/><color rgb='FF172033'/><name val='Calibri'/></font><font><b/><sz val='11'/><color rgb='FFFFFFFF'/><name val='Calibri'/></font></fonts>";
  String fills="<fills count='5'><fill><patternFill patternType='none'/></fill><fill><patternFill patternType='gray125'/></fill>";
  for(String rgb:new String[]{"FF111B2E","FFD1FAE5","FFF1F5F9"})fills+="<fill><patternFill patternType='solid'><fgColor rgb='"+rgb+"'/><bgColor indexed='64'/></patternFill></fill>";
  String styles="</fills><borders count='1'><border/></borders><cellStyleXfs count='1'><xf numFmtId='0' fontId='0' fillId='0' borderId='0'/></cellStyleXfs><cellXfs count='4'>";
  for(int i=0;i<4;i++)styles+="<xf numFmtId='0' fontId='"+(i==1?1:0)+"' fillId='"+(i==0?0:i+1)+"' borderId='0' xfId='0' applyFill='1' applyAlignment='1'><alignment vertical='center' indent='1' horizontal='left'/></xf>";
  entry("xl/styles.xml","<styleSheet xmlns='"+NS+"'>"+fonts+fills+styles+"</cellXfs><cellStyles count='1'><cellStyle name='Normal' xfId='0' builtinId='0'/></cellStyles></styleSheet>");
  java.text.SimpleDateFormat fmt=new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss",Locale.ROOT);
  fmt.setTimeZone(TimeZone.getTimeZone("Europe/Lisbon"));
  sheet(1,"Item and quantity","Status","Item ID","Added (Lisbon)","Quantity","Unit","Notes");
  JSONArray items=data.getJSONArray("items");
  for(int i=0;i<items.length();i++){JSONObject x=items.getJSONObject(i);JSONArray d=ItemDetails.details(x);row(x.getString("name"),state(x),x.getString("id"),x.isNull("addedAt")?"":fmt.format(new Date(x.getLong("addedAt"))),d.optString(0),d.optString(1),d.optString(2));}
  end("G");
  sheet(2,"Date and time (Lisbon)","Item and quantity","Status","Trip ID","Item ID","Added (Lisbon)","Quantity","Unit","Notes");
  JSONArray trips=data.getJSONArray("trips");
  for(int j=0;j<trips.length();j++){
   JSONObject trip=trips.getJSONObject(j);
   String date=fmt.format(new Date(trip.getLong("stamp")));
   JSONArray contents=trip.getJSONArray("items");
   if(contents.length()==0)row(date,"","",trip.getString("id"),"","");
   for(int i=0;i<contents.length();i++){
    JSONObject x=contents.getJSONObject(i);JSONArray d=ItemDetails.details(x);row(date,x.getString("name"),state(x),trip.getString("id"),x.getString("id"),x.isNull("addedAt")?"":fmt.format(new Date(x.getLong("addedAt"))),d.optString(0),d.optString(1),d.optString(2));
   }
  }
  end("I");
 }
}
