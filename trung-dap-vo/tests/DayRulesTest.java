import com.anhthu.trungdapvo.*;import java.io.*;import java.util.*;import java.util.zip.*;
public class DayRulesTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args)throws Exception{
 long[] a={1000,10,2,3,4,5,6,7,8,100};long[] b={2000,0,0,0,0,0,0,0,0,200};
 check(DayRules.good(a)==955);check(DayRules.check(3000,2955,new long[][]{a,b}).isEmpty());check(!DayRules.check(3000,2954,new long[][]{a,b}).isEmpty());check(!DayRules.check(3001,2955,new long[][]{a,b}).isEmpty());check(!DayRules.check(1,0,new long[][]{{1,2,0,0,0,0,0,0,0,0}}).isEmpty());
 check(DayRules.count("")==0);
 check(DayRules.count("   ")==0);
 check(DayRules.count(null)==0);
 check(DayRules.count("0")==0);
 check(DayRules.count("25")==25);
 for(String invalid:new String[]{"-40","1.5","abc","1000000001"}){try{DayRules.count(invalid);throw new AssertionError(invalid);}catch(IllegalArgumentException e){}}
 long[] blanks=new long[10];for(int i=0;i<10;i++)blanks[i]=DayRules.count("");blanks[0]=DayRules.count("100");
 check(DayRules.good(blanks)==100);
 check(DayRules.check(100,100,new long[][]{blanks}).isEmpty());
 check(!DayRules.check(100,99,new long[][]{blanks}).isEmpty());
 check(!DayRules.check(0,0,new long[0][]).isEmpty());
 ByteArrayOutputStream out=new ByteArrayOutputStream();List<Object[]> rows=new ArrayList<>();rows.add(new Object[]{"Trà Tân & V1",100,DayRules.count("")});ExcelExport.write(out,new String[]{"Chi tiết"},Collections.singletonList(rows));int entries=0;try(ZipInputStream z=new ZipInputStream(new ByteArrayInputStream(out.toByteArray()))){ZipEntry e;while((e=z.getNextEntry())!=null){entries++;String xml=new String(z.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new ByteArrayInputStream(xml.getBytes(java.nio.charset.StandardCharsets.UTF_8)));if(e.getName().contains("sheet1"))check(xml.contains("Trà Tân &amp; V1")&&xml.contains("<v>100</v>")&&xml.contains("<v>0</v>"));}}check(entries==5);System.out.println("PASS: day reconciliation, dirty exclusion, validation and XLSX structure");}
}
