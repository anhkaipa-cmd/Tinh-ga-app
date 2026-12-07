package com.anhthu.trungdapvo;
import java.io.*;import java.util.*;import java.util.zip.*;import java.nio.charset.StandardCharsets;
public final class ExcelExport {
 static String esc(String s){return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");}
 static String col(int n){String s="";while(n>0){n--;s=(char)('A'+n%26)+s;n/=26;}return s;}
 static void put(ZipOutputStream z,String p,String s)throws IOException{z.putNextEntry(new ZipEntry(p));z.write(s.getBytes(StandardCharsets.UTF_8));z.closeEntry();}
 public static void write(OutputStream out,String[] names,List<List<Object[]>> sheets)throws IOException{
  String ns="http://schemas.openxmlformats.org/spreadsheetml/2006/main", rel="http://schemas.openxmlformats.org/officeDocument/2006/relationships";
  try(ZipOutputStream z=new ZipOutputStream(out)){
   String ct="<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\"><Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/><Default Extension=\"xml\" ContentType=\"application/xml\"/><Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>";
   String wb="<workbook xmlns=\""+ns+"\" xmlns:r=\""+rel+"\"><sheets>",rs="<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">";
   for(int i=0;i<names.length;i++){int id=i+1;ct+="<Override PartName=\"/xl/worksheets/sheet"+id+".xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>";wb+="<sheet name=\""+esc(names[i])+"\" sheetId=\""+id+"\" r:id=\"rId"+id+"\"/>";rs+="<Relationship Id=\"rId"+id+"\" Type=\""+rel+"/worksheet\" Target=\"worksheets/sheet"+id+".xml\"/>";
    StringBuilder b=new StringBuilder("<worksheet xmlns=\""+ns+"\"><sheetViews><sheetView workbookViewId=\"0\"><pane ySplit=\"1\" topLeftCell=\"A2\" activePane=\"bottomLeft\" state=\"frozen\"/></sheetView></sheetViews><sheetData>");
    int row=0;for(Object[] a:sheets.get(i)){row++;b.append("<row r=\""+row+"\">");for(int c=0;c<a.length;c++){Object o=a[c];if(o==null)continue;String ref=col(c+1)+row;if(o instanceof Number)b.append("<c r=\""+ref+"\"><v>"+o+"</v></c>");else b.append("<c r=\""+ref+"\" t=\"inlineStr\"><is><t xml:space=\"preserve\">"+esc(o.toString())+"</t></is></c>");}b.append("</row>");}b.append("</sheetData></worksheet>");put(z,"xl/worksheets/sheet"+id+".xml",b.toString());
   }
   put(z,"[Content_Types].xml",ct+"</Types>");put(z,"_rels/.rels","<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"><Relationship Id=\"rId1\" Type=\""+rel+"/officeDocument\" Target=\"xl/workbook.xml\"/></Relationships>");put(z,"xl/workbook.xml",wb+"</sheets></workbook>");put(z,"xl/_rels/workbook.xml.rels",rs+"</Relationships>");
  }
 }
}
