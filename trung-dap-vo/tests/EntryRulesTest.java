import com.anhthu.trungdapvo.EntryRules;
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
  System.out.println("PASS: 13 basic entry checks");
 }
}