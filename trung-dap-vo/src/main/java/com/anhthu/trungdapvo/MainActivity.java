package com.anhthu.trungdapvo;
import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.view.*;
import android.widget.*;
import android.text.*;
import org.json.*;
import java.util.*;
public class MainActivity extends Activity {
 private SharedPreferences prefs;
 private LinearLayout root, panel;
 private Button primary;
 private int step=0;
 private String farm="",house="",d1="",received="",entered="";
 private JSONObject catalog;
 private JSONArray records;
 private EditText field;
 private static final int INK=0xff182230, MUTED=0xff46566b, BLUE=0xff244bc7;
 private static final int PAPER=0xfff3f6fc, WHITE=0xffffffff, LINE=0xffcbd5e4;
 private static final String TRA_TAN="Trà Tân";
 private static final String[] STAGES={"Chọn trại và nhà","Nhập D1","HE nhận","HE nhập","Kiểm tra và lưu"};
 private interface InputChange {void accept(String value);}
 @Override public void onCreate(Bundle b){
  super.onCreate(b); prefs=getSharedPreferences("broken_egg_v1",MODE_PRIVATE);
  try {catalog=new JSONObject(prefs.getString("catalog","{\"Trà Tân\":[\"V1\"]}")); records=new JSONArray(prefs.getString("records","[]"));}
  catch(JSONException e){new AlertDialog.Builder(this).setMessage("Không đọc được dữ liệu đã lưu. Dừng để bảo toàn dữ liệu.").setPositiveButton("Đóng",(d,w)->finish()).setCancelable(false).show();return;}
  try { seedTraTan(); }
  catch(JSONException e){new AlertDialog.Builder(this).setMessage("Không đọc được danh mục Trà Tân. Dữ liệu cũ chưa bị thay đổi.").setPositiveButton("Đóng",(d,w)->finish()).setCancelable(false).show();return;}
  farm=prefs.getString("farm","");house=prefs.getString("house","");d1=prefs.getString("d1","");received=prefs.getString("received","");entered=prefs.getString("entered","");step=Math.max(0,Math.min(4,prefs.getInt("step",0)));render();
 }
 private void seedTraTan() throws JSONException {
  String key=TRA_TAN;
  if(!catalog.has(key))for(Iterator<String> keys=catalog.keys();keys.hasNext();){
   String existing=keys.next();
   if(TRA_TAN.equalsIgnoreCase(existing.trim())){key=existing;break;}
  }
  JSONArray old=catalog.has(key)?catalog.getJSONArray(key):new JSONArray();
  List<String> names=new ArrayList<>();
  for(int i=0;i<old.length();i++)names.add(old.getString(i));
  JSONArray merged=new JSONArray();
  for(String name:EntryRules.withTraTanHouses(names))merged.put(name);
  catalog.put(key,merged);
 }
 private void save(){prefs.edit().putString("catalog",catalog.toString()).putString("farm",farm).putString("house",house).putString("d1",d1).putString("received",received).putString("entered",entered).putInt("step",step).apply();}
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private GradientDrawable surface(int color,int corner,int border){
  GradientDrawable shape=new GradientDrawable();shape.setColor(color);shape.setCornerRadius(dp(corner));
  if(border!=0)shape.setStroke(dp(1),border);
  return shape;
 }
 private void space(LinearLayout into,int h){View v=new View(this);into.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
 private void label(LinearLayout into,String s,int size,int color,boolean bold){
  TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
  if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
  t.setLineSpacing(dp(3),1f);into.addView(t);
 }
 private void button(LinearLayout into,String caption,boolean solid,Runnable action){
  Button b=new Button(this);b.setText(caption);b.setAllCaps(false);b.setTextSize(16);
  b.setMinHeight(dp(52));b.setMinimumHeight(dp(52));b.setPadding(dp(14),dp(10),dp(14),dp(10));
  b.setTextColor(solid?WHITE:INK);
  b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x24244bc7),
      surface(solid?BLUE:WHITE,14,solid?0:LINE),surface(WHITE,14,0)));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(10);into.addView(b,p);
  b.setOnClickListener(v->action.run());if(solid)primary=b;
 }
 private void input(String hint,String value,boolean numeric,InputChange change){
  field=new EditText(this);field.setHint(hint);field.setSingleLine(true);
  field.setInputType(numeric?InputType.TYPE_CLASS_NUMBER:InputType.TYPE_CLASS_TEXT);
  field.setImeOptions(EditorInfo.IME_ACTION_DONE);field.setText(value);field.setSelection(field.length());
  field.setTextSize(24);field.setTextColor(INK);field.setHintTextColor(MUTED);
  field.setPadding(dp(16),dp(12),dp(16),dp(12));field.setMinHeight(dp(60));field.setBackground(surface(PAPER,14,LINE));
  panel.addView(field,new LinearLayout.LayoutParams(-1,-2));
  field.setOnEditorActionListener((v,action,event)->{
   if(action==EditorInfo.IME_ACTION_DONE && primary!=null){primary.performClick();return true;}return false;
  });
  field.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int c){change.accept(s.toString());save();}public void afterTextChanged(Editable e){}});
 }
 private void choose(String title,List<String> values,InputChange onSelect){
  if(values.isEmpty()){toast("Chưa có danh mục. Hãy thêm.");return;}
  new AlertDialog.Builder(this).setTitle(title).setItems(values.toArray(new String[0]),(d,i)->{onSelect.accept(values.get(i));save();render();}).show();
 }
 private List<String> farms(){List<String> a=new ArrayList<>();for(Iterator<String> i=catalog.keys();i.hasNext();)a.add(i.next());Collections.sort(a);return a;}
 private List<String> houses(){List<String>a=new ArrayList<>();JSONArray j=catalog.optJSONArray(farm);if(j!=null)for(int i=0;i<j.length();i++)a.add(j.optString(i));return a;}
 private void add(boolean isFarm){
  EditText e=new EditText(this);e.setSingleLine(true);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle(isFarm?"Thêm trại":"Thêm nhà").setView(e).setNegativeButton("Hủy",null).setPositiveButton("Lưu",null).create();
  dialog.setOnShowListener(d->dialog.getButton(-1).setOnClickListener(v->{String n=e.getText().toString().trim();if(n.isEmpty()){e.setError("Không được để trống");return;}List<String> existing=isFarm?farms():houses();for(String x:existing)if(x.equalsIgnoreCase(n)){e.setError("Đã tồn tại");return;}try{if(isFarm){catalog.put(n,new JSONArray());farm=n;house="";}else{JSONArray a=catalog.optJSONArray(farm);if(a==null)throw new JSONException("Chưa chọn trại");a.put(n);house=n;}save();dialog.dismiss();render();}catch(JSONException ex){toast(ex.getMessage());}}));dialog.show();
 }
 private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 private void go(int n){
  View v=getCurrentFocus();
  if(v!=null)((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(v.getWindowToken(),0);
  step=n;save();render();
 }
 @Override public void onBackPressed(){if(step>0)go(step-1);else super.onBackPressed();}
 private void render(){
  field=null;primary=null;
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(PAPER);
  LinearLayout wrap=new LinearLayout(this);wrap.setOrientation(LinearLayout.VERTICAL);wrap.setGravity(Gravity.CENTER_HORIZONTAL);
  root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setFocusableInTouchMode(true);
  int width=Math.min(getResources().getDisplayMetrics().widthPixels,dp(560));
  wrap.addView(root,new LinearLayout.LayoutParams(width,-2));
  scroll.addView(wrap,new ScrollView.LayoutParams(-1,-1));setContentView(scroll);
  root.setPadding(dp(18),dp(18),dp(18),dp(24));root.requestFocus();
  scroll.setOnApplyWindowInsetsListener((v,in)->{
   wrap.setPadding(in.getSystemWindowInsetLeft(),in.getSystemWindowInsetTop(),in.getSystemWindowInsetRight(),in.getSystemWindowInsetBottom());
   int available=getResources().getDisplayMetrics().widthPixels-in.getSystemWindowInsetLeft()-in.getSystemWindowInsetRight();
   root.getLayoutParams().width=Math.min(available,dp(560));root.requestLayout();return in;
  });
  scroll.requestApplyInsets();
  label(root,"Trứng dập vỡ",28,INK,true);
  label(root,"Bước "+(step+1)+" / "+STAGES.length,14,MUTED,true);space(root,8);
  LinearLayout progress=new LinearLayout(this);progress.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  for(int i=0;i<STAGES.length;i++){
   View segment=new View(this);segment.setBackground(surface(i<=step?BLUE:LINE,4,0));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(5),1f);if(i>0)lp.leftMargin=dp(5);progress.addView(segment,lp);
  }
  root.addView(progress);space(root,16);
  if(step>0){label(root,farm+"  •  "+house,15,MUTED,true);space(root,10);}
  panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(16),dp(16),dp(16),dp(16));
  panel.setBackground(surface(WHITE,20,LINE));root.addView(panel,new LinearLayout.LayoutParams(-1,-2));
  label(panel,STAGES[step],23,INK,true);space(panel,8);
  switch(step){
   case 0:
    button(panel,farm.isEmpty()?"Chọn trại":farm,false,()->choose("Chọn trại",farms(),s->{if(!farm.equals(s)){farm=s;house="";}}));
    button(panel,"+ Thêm trại mới",false,()->add(true));
    if(!farm.isEmpty()){
     button(panel,house.isEmpty()?"Chọn nhà":"Nhà "+house,false,()->choose("Chọn nhà",houses(),s->house=s));
     button(panel,"+ Thêm nhà",false,()->add(false));
    }
    button(panel,"Tiếp tục",true,()->{if(farm.isEmpty()||house.isEmpty())toast("Chọn trại và nhà trước khi tiếp tục");else go(1);});break;
   case 1:
    input("Nhập D1",d1,false,s->d1=s);
    button(panel,"Tiếp tục",true,()->{if(d1.trim().isEmpty()){field.requestFocus();field.setError("Nhập D1");}else go(2);});break;
   case 2:
    input("Số trứng nhận",received,true,s->received=s);
    button(panel,"Tiếp tục",true,()->{try{EntryRules.count(received);go(3);}catch(IllegalArgumentException e){field.requestFocus();field.setError(e.getMessage());}});break;
   case 3:
    input("Số trứng nhập",entered,true,s->entered=s);
    button(panel,"Kiểm tra",true,()->go(4));break;
   case 4:
    String err=EntryRules.problem(farm,house,d1,received,entered);
    if(!err.isEmpty()){
     label(panel,err,17,0xff9f251a,true);space(panel,10);
     reviewRow("trại / nhà",farm+" / "+house,0);
     reviewRow("D1",d1,1);reviewRow("HE nhận",received,2);reviewRow("HE nhập",entered,3);
    }else{
     label(panel,"Dữ liệu đã qua kiểm tra cơ bản.",16,MUTED,false);
     button(panel,"Lưu và nhập tiếp",true,()->store());
    }break;
  }
  if(step>0)button(root,"Quay lại",false,()->go(step-1));
  space(root,12);label(root,"Đã lưu "+records.length()+" lượt trên thiết bị",14,MUTED,false);
 }
 private void reviewRow(String name,String value,int to){
  label(panel,name,14,MUTED,true);label(panel,value.isEmpty()?"Chưa nhập":value,17,INK,false);
  button(panel,"Sửa "+name,false,()->go(to));space(panel,8);
 }
 private void store(){
  if(!EntryRules.problem(farm,house,d1,received,entered).isEmpty())return;
  try {JSONObject j=new JSONObject();j.put("farm",farm);j.put("house",house);j.put("d1",d1);j.put("received",EntryRules.count(received));j.put("entered",EntryRules.count(entered));j.put("time",System.currentTimeMillis());JSONArray next=new JSONArray(records.toString());next.put(j);
   if(!prefs.edit().putString("records",next.toString()).putString("d1","").putString("received","").putString("entered","").putInt("step",0).commit()){toast("Lưu thất bại");return;}records=next;d1="";received="";entered="";step=0;render();toast("Đã lưu");
  }catch(JSONException e){toast("Không lưu được dữ liệu");}
 }
}
