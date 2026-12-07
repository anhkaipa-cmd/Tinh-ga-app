import com.anhthu.trungdapvo.EntryRules;
import java.util.*;
public class EntryRulesTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  check(EntryRules.count("0")==0);check(EntryRules.count("12345")==12345);
  for(String s:new String[]{"","-1","1.5","abc","9223372036854775808"}){try{EntryRules.count(s);throw new AssertionError(s);}catch(IllegalArgumentException expected){}}
  check(EntryRules.problem("Trà Tân","V1","D1","100","99").isEmpty());
  check(EntryRules.problem("Trà Tân","V1","D1","100","100").isEmpty());
  check(!EntryRules.problem("Trà Tân","V1","D1","100","101").isEmpty());
  check(!EntryRules.problem("","V1","D1","100","99").isEmpty());
  check(!EntryRules.problem("Trà Tân","","D1","100","99").isEmpty());
  check(!EntryRules.problem("Trà Tân","V1","","100","99").isEmpty());
  List<String> defaults=EntryRules.withTraTanHouses(Collections.emptyList());
  check(defaults.size()==10);
  for(int i=0;i<10;i++)check(defaults.get(i).equals("V"+(i+1)));
  List<String> old=Arrays.asList("V1","Nhà thử"," v6 ");
  List<String> merged=EntryRules.withTraTanHouses(old);
  check(merged.size()==11);check(merged.subList(0,3).equals(old));
  check(!merged.contains("V6"));check(!old.contains("V10"));
  check(EntryRules.withTraTanHouses(merged).equals(merged));
  System.out.println("PASS: entry validation and Trà Tân catalog migration");
 }
}
