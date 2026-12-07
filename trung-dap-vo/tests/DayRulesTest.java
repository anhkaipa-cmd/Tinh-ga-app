import com.anhthu.trungdapvo.*;import java.io.*;import java.util.*;import java.util.zip.*;
public class DayRulesTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args)throws Exception{
 long[] a={1000,10,2,3,4,5,6,7,8,100};long[] b={2000,0,0,0,0,0,0,0,0,200};
 check(DayRules.good(a)==955);check(DayRules.check(3000,2955,new long[][]{a,b}).isEmpty());check(!DayRules.check(3000,2954,new long[][]{a,b}).isEmpty());check(!DayRules.check(3001,2955,new long[][]{a,b}).isEmpty());check(!DayRules.check(1,0,new long[][]{{1,2,0,0,0,0,0,0,0,0}}).isEmpty());
 try{DayRules.count("-40");throw new AssertionError();}catch(IllegalArgumentException e){}
 ByteArrayOutputStream out=new ByteArrayOutputStream();List<Object[]> rows=new ArrayList<>();rows.add(new Object[]{"Trà Tân & V1",100});ExcelExport.write(out,new String[]{"Chi tiết"},Collections.singletonList(rows));int entries=0;try(ZipInputStream z=new ZipInputStream(new ByteArrayInputStream(out.toByteArray()))){ZipEntry e;while((e=z.getNextEntry())!=null){entries++;String xml=new String(z.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new ByteArrayInputStream(xml.getBytes(java.nio.charset.StandardCharsets.UTF_8)));if(e.getName().contains("sheet1"))check(xml.contains("Trà Tân &amp; V1")&&xml.contains("<v>100</v>"));}}check(entries==5);System.out.println("PASS: day reconciliation, dirty exclusion, validation and XLSX structure");}
}
