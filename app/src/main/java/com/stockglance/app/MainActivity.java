package com.stockglance.app;
import android.app.*;import android.os.*;import android.widget.*;import android.graphics.Color;import android.view.*;import java.util.*;import java.util.concurrent.*;
public class MainActivity extends Activity {
 LinearLayout rows; EditText input; Button refresh; final ExecutorService worker=Executors.newSingleThreadExecutor(); boolean busy=false;
 @Override public void onCreate(Bundle b){super.onCreate(b); LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(24,48,24,24);root.setBackgroundColor(0xff142332);
 TextView title=new TextView(this);title.setText("StockGlance");title.setTextSize(28);title.setTextColor(Color.WHITE);root.addView(title);
 TextView note=new TextView(this);note.setText("NSE / BSE • Quotes may be delayed • Enter exchange ticker");note.setTextColor(0xffb9cbd7);root.addView(note);
 input=new EditText(this);input.setSingleLine();input.setHint("e.g. JPPOWER or 500325.BO");input.setTextColor(Color.WHITE);input.setHintTextColor(0xffaabbcc);root.addView(input);
 Button add=new Button(this);add.setText("Add stock");root.addView(add);refresh=new Button(this);refresh.setText("Refresh prices");root.addView(refresh);
 ScrollView scroll=new ScrollView(this);rows=new LinearLayout(this);rows.setOrientation(LinearLayout.VERTICAL);scroll.addView(rows);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);
 add.setOnClickListener(v->{String s=input.getText().toString().trim().toUpperCase(Locale.ROOT);if(!s.matches("[A-Z0-9&_-]+(\\.(NS|BO))?")){input.setError("Enter a valid NSE/BSE ticker");return;}if(!s.endsWith(".NS")&&!s.endsWith(".BO"))s+=".NS";List<String> list=Quotes.symbols(this);if(!list.contains(s)){list.add(s);Quotes.save(this,list);}input.setText("");render();load();});
 refresh.setOnClickListener(v->load());render();load();}
 void render(){rows.removeAllViews();for(String s:Quotes.symbols(this)){LinearLayout line=new LinearLayout(this);line.setGravity(Gravity.CENTER_VERTICAL);TextView t=new TextView(this);String q=Quotes.cached(this,s);t.setText(s+"\n"+q);t.setTextSize(16);t.setTextColor(q.contains(" (+")?0xff79e2ac:q.contains(" (-")?0xffff9999:Color.WHITE);t.setPadding(0,18,0,18);line.addView(t,new LinearLayout.LayoutParams(0,-2,1));Button remove=new Button(this);remove.setText("Remove");remove.setOnClickListener(v->{List<String> l=Quotes.symbols(this);l.remove(s);Quotes.save(this,l);render();StockWidget.renderAll(this);});line.addView(remove);rows.addView(line);}}
 void load(){if(busy)return;busy=true;refresh.setEnabled(false);refresh.setText("Refreshing…");List<String> list=Quotes.symbols(this);worker.execute(()->{for(String s:list){String q=Quotes.quote(this,s);if(q.endsWith("[not refreshed]"))Quotes.prefs(this).edit().putString("q:"+s,q.replace(" [not refreshed]","")+" [not refreshed]").apply();}runOnUiThread(()->{if(isDestroyed())return;busy=false;refresh.setEnabled(true);refresh.setText("Refresh prices");render();StockWidget.renderAll(this);});});}
 @Override protected void onDestroy(){worker.shutdownNow();super.onDestroy();}
}
