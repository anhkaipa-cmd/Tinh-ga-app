package com.anhthu.trungdapvo;
import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import android.text.*;
import org.json.*;
import java.util.*;
public class MainActivity extends Activity {
 private SharedPreferences prefs;
 private LinearLayout root;
 private int step=0;
 private String farm="",house="",d1="",received="",entered="";
 private JSONObject catalog;
 private JSONArray records;
 private EditText field;
 private static final int TEAL=0xff0b5e63;
 @Override public void onCreate(Bundle b){
  super.onCreate(b); prefs=getSharedPreferences("broken_egg_v1",MODE_PRIVATE);
  try {catalog=new JSONObject(prefs.getString("catalog","{\"Trà Tân\":[\"V1\"]}")); records=new JSONArray(prefs.getString("records","[]"));}
  catch(JSONException e){new AlertDialog.Builder(this).setMessage("Không đọc được dữ liệu đã lưu. Dừng để bảo toàn dữ liệu.").setPositiveButton("Đóng",(d,w)->finish()).setCancelable(false).show();return;}
  farm=prefs.getString("farm","");house=prefs.getString("house","");d1=prefs.getString("d1","");received=prefs.getString("received","");entered=prefs.getString("entered","");step=Math.max(0,Math.min(4,prefs.getInt("step",0)));render();
 }
 private void save(){prefs.edit().putString("catalog",catalog.toString()).putString("farm",farm).putString("house",house).putString("d1",d1).putString("received",received).putString("entered",entered).putInt("step",step).apply();}
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private void label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(TEAL);t.setPadding(0,dp(8),0,dp(8));root.addView(t);}
 private void button(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);root.addView(b);b.setOnClickListener(v->r.run());}
 private void input(String hint,String value,boolean numeric,java.util.function.Consumer<String> change){
  field=new EditText(this);field.setHint(hint);field.setSingleLine(true);if(numeric)field.setInputType(2);field.setText(value);root.addView(field);
  field.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int c){change.accept(s.toString());save();}public void afterTextChanged(Editable e){}});
 }
 private void choose(String title,List<String> values,java.util.function.Consumer<String> onSelect){
  if(values.isEmpty()){toast("Chưa có danh mục. Hãy thêm.");return;}
  new AlertDialog.Builder(this).setTitle(title).setItems(values.toArray(new String[0]),(d,i)->{onSelect.accept(values.get(i));save();render();}).show();
 }
 private List<String> farms(){List<String> a=new ArrayList<>();catalog.keys().forEachRemaining(a::add);Collections.sort(a);return a;}
 private List<String> houses(){List<String>a=new ArrayList<>();JSONArray j=catalog.optJSONArray(farm);if(j!=null)for(int i=0;i<j.length();i++)a.add(j.optString(i));return a;}
 private void add(boolean isFarm){
  EditText e=new EditText(this);e.setSingleLine(true);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle(isFarm?"Thêm trại":"Thêm nhà").setView(e).setNegativeButton("Hủy",null).setPositiveButton("Lưu",null).create();
  dialog.setOnShowListener(d->dialog.getButton(-1).setOnClickListener(v->{String n=e.getText().toString().trim();if(n.isEmpty()){e.setError("Không được để trống");return;}List<String> existing=isFarm?farms():houses();for(String x:existing)if(x.equalsIgnoreCase(n)){e.setError("Đã tồn tại");return;}try{if(isFarm){catalog.put(n,new JSONArray());farm=n;house="";}else{JSONArray a=catalog.optJSONArray(farm);if(a==null)throw new JSONException("Chưa chọn trại");a.put(n);house=n;}save();dialog.dismiss();render();}catch(JSONException ex){toast(ex.getMessage());}}));dialog.show();
 }
 private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 private void go(int n){step=n;save();render();}
 private void render(){
  ScrollView scroll=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(20),dp(20),dp(24));scroll.addView(root);setContentView(scroll);
  scroll.setOnApplyWindowInsetsListener((v,in)->{root.setPadding(dp(20),dp(20)+in.getSystemWindowInsetTop(),dp(20),dp(24)+in.getSystemWindowInsetBottom());return in;});
  label("TRỨNG DẬP VỠ",26);label("Bước "+(step+1)+"/5",14);
  if(step>0)label(farm+" · "+house,16);
  switch(step){
   case 0: label("Chọn trại và nhà",22);button(farm.isEmpty()?"Chọn trại":farm,()->choose("Chọn trại",farms(),s->{if(!farm.equals(s)){farm=s;house="";}}));button("+ Thêm trại mới",()->add(true));if(!farm.isEmpty()){button(house.isEmpty()?"Chọn nhà":house,()->choose("Chọn nhà",houses(),s->house=s));button("+ Thêm nhà",()->add(false));}button("Next",()->{if(farm.isEmpty()||house.isEmpty())toast("Chọn trại và nhà");else go(1);});break;
   case 1:label("D1",22);input("Nhập D1",d1,false,s->d1=s);button("Next",()->{if(d1.trim().isEmpty())toast("Nhập D1");else go(2);});break;
   case 2:label("HE nhận",22);input("Số trứng",received,true,s->received=s);button("Next",()->{try{EntryRules.count(received);go(3);}catch(IllegalArgumentException e){field.setError(e.getMessage());}});break;
   case 3:label("HE nhập",22);input("Số trứng",entered,true,s->entered=s);button("Next",()->go(4));break;
   case 4:String err=EntryRules.problem(farm,house,d1,received,entered);if(!err.isEmpty()){label("Cần chỉnh sửa: "+err,20);label("Trại: "+farm+" / Nhà: "+house+"\nD1: "+d1+"\nHE nhận: "+received+"\nHE nhập: "+entered,18);button("Sửa trại / nhà",()->go(0));button("Sửa D1",()->go(1));button("Sửa HE nhận",()->go(2));button("Sửa HE nhập",()->go(3));}else{label("Dữ liệu hợp lệ theo kiểm tra cơ bản",20);button("Lưu và nhập tiếp",()->store());}break;
  }
  if(step>0)button("Quay lại",()->go(step-1));
  label("Đã lưu "+records.length()+" lượt",14);button("Xem số lượt đã lưu",()->toast("Đã lưu "+records.length()+" lượt trên thiết bị"));
 }
 private void store(){
  if(!EntryRules.problem(farm,house,d1,received,entered).isEmpty())return;
  try {JSONObject j=new JSONObject();j.put("farm",farm);j.put("house",house);j.put("d1",d1);j.put("received",EntryRules.count(received));j.put("entered",EntryRules.count(entered));j.put("time",System.currentTimeMillis());JSONArray next=new JSONArray(records.toString());next.put(j);
   if(!prefs.edit().putString("records",next.toString()).putString("d1","").putString("received","").putString("entered","").putInt("step",0).commit()){toast("Lưu thất bại");return;}records=next;d1="";received="";entered="";step=0;render();toast("Đã lưu");
  }catch(JSONException e){toast("Không lưu được dữ liệu");}
 }
}