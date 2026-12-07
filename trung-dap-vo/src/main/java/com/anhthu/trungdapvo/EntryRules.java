package com.anhthu.trungdapvo;
public final class EntryRules {
 private EntryRules(){}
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