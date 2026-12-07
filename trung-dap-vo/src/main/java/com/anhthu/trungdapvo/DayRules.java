package com.anhthu.trungdapvo;
public final class DayRules {
 public static final String[] FIELDS={"HE nhận","Nứt chân chim tại trại","Nứt chân chim vận chuyển","Trứng dập tại trại","Trứng dập vận chuyển","Trứng dập phòng lạnh","Trứng vỡ tại trại","Trứng vỡ vận chuyển","Trứng vỡ phòng lạnh","Trứng dơ"};
 public static long count(String s){if(s==null||s.trim().isEmpty())return 0L;long n=EntryRules.count(s);if(n>1000000000L)throw new IllegalArgumentException("Số quá lớn");return n;}
 public static long sum(long[] a,int start,int end){long n=0;for(int i=start;i<end;i++)n+=a[i];return n;}
 public static long good(long[] a){return a[0]-sum(a,1,9);}
 public static String check(long received,long good,long[][] houses){
  if(received<0||good<0||good>received)return "HE tổng trại không hợp lệ";
  if(houses.length==0)return "Chưa chọn nhà";
  long r=0,g=0;
  for(long[] a:houses){if(a.length!=10)return "Thiếu chỉ tiêu";for(long n:a)if(n<0||n>1000000000L)return "Số lượng không hợp lệ";if(good(a)<0||a[9]>a[0])return "Chi tiết vượt HE nhận";r+=a[0];g+=good(a);}
  if(r!=received||g!=good)return "Sai lệch HE nhận: "+(r-received)+"; HE tốt: "+(g-good);
  return "";
 }
}
