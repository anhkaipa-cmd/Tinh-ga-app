package com.anhthu.trungdapvo;
import java.util.*;
public final class EntryRules {
 private EntryRules(){}
 public static List<String> withTraTanHouses(List<String> existing){
  List<String> merged=new ArrayList<>(existing);
  Set<String> seen=new HashSet<>();
  for(String name:existing)seen.add(name.trim().toUpperCase(Locale.ROOT));
  for(int i=1;i<=10;i++){String name="V"+i;if(seen.add(name))merged.add(name);}
  return merged;
 }
 public static long count(String raw) {
  if(raw==null || !raw.trim().matches("[0-9]+")) throw new IllegalArgumentException("Nhập số nguyên không âm");
  try { return Long.parseLong(raw.trim()); } catch(NumberFormatException e){throw new IllegalArgumentException("Số vượt giới hạn");}
 }
 public static String problem(String farm,String house,String d1,String received,String entered){
  if(farm==null || farm.trim().isEmpty()) return "Chưa chọn trại";
  if(house==null || house.trim().isEmpty()) return "Chưa chọn nhà";
  if(d1==null || d1.trim().isEmpty()) return "Chưa nhập D1";
  long r,i;
  try {r=count(received);} catch(IllegalArgumentException e){return "HE nhận: "+e.getMessage();}
  try {i=count(entered);} catch(IllegalArgumentException e){return "HE nhập: "+e.getMessage();}
  if(i>r) return "HE nhập lớn hơn HE nhận";
  return "";
 }
}
