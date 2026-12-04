package com.arceas.attackplanner;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.ArrayList;

public class MainActivity extends Activity {
 final int BG=0xff10141c, FG=0xffe9eef7, GOLD=0xffffcb68, TEAL=0xff55e3cc;
 ArrayList<Mark> marks=new ArrayList<>(); Bitmap image; Board board; Spinner kind, army; TextView plan; float[] route;
 static class Mark { float x,y; int t; Mark(float x,float y,int t){this.x=x;this.y=y;this.t=t;} }
 int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
 TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(FG);t.setPadding(0,dp(8),0,dp(8));return t;}
 Button button(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setOnClickListener(v->r.run());return b;}
 Spinner spinner(String... s){Spinner v=new Spinner(this);ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,s);a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);v.setAdapter(a);return v;}
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
 ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(BG);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(16),dp(12),dp(16),dp(24));scroll.addView(root);setContentView(scroll);
 root.addView(text("WAR PLANNER",28));root.addView(text("Offline screenshot planning • Manual deployment",14));
 root.addView(button("Import full base screenshot",()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,1);}));
 root.addView(text("1. Select a marker and tap the base",19));kind=spinner("Town Hall","Major defense","Air defense / sweeper");root.addView(kind);board=new Board();root.addView(board,new LinearLayout.LayoutParams(-1,dp(310)));
 LinearLayout row=new LinearLayout(this);root.addView(row);row.addView(button("Undo",()->{if(!marks.isEmpty())marks.remove(marks.size()-1);changed();}),new LinearLayout.LayoutParams(0,-2,1));row.addView(button("Clear",()->{marks.clear();changed();}),new LinearLayout.LayoutParams(0,-2,1));
 root.addView(text("2. Select attack style",19));army=spinner("Air: dragons / balloons","Ground: smash / funnel");root.addView(army);root.addView(button("Generate plan",()->generate()));plan=text("Mark the Town Hall and two or more defenses.",16);root.addView(plan);
 army.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){changed();}public void onNothingSelected(android.widget.AdapterView<?> p){}});
 root.addView(text("Unofficial planning tool. No automatic recognition or gameplay. Verify the route, troop capacity and deployment boundaries in-game.",12));}
 @Override protected void onActivityResult(int req,int code,Intent data){super.onActivityResult(req,code,data);if(req!=1||code!=RESULT_OK||data==null||data.getData()==null)return;try{
 BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;try(java.io.InputStream in=getContentResolver().openInputStream(data.getData())){BitmapFactory.decodeStream(in,null,o);}if(o.outWidth<=0||o.outHeight<=0)throw new Exception();o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>2000)o.inSampleSize*=2;o.inJustDecodeBounds=false;Bitmap next;try(java.io.InputStream in=getContentResolver().openInputStream(data.getData())){next=BitmapFactory.decodeStream(in,null,o);}if(next==null)throw new Exception();image=next;marks.clear();changed();}catch(Exception e){Toast.makeText(this,"Could not open screenshot",Toast.LENGTH_LONG).show();}}
 void changed(){route=null;if(plan!=null)plan.setText(marks.size()+" marks. Generate a new plan when ready.");if(board!=null)board.invalidate();}
 float clamp(float x){return Math.max(.02f,Math.min(.98f,x));}
 void generate(){Mark hall=null;int n=0;for(Mark m:marks){if(m.t==0)hall=m;else n++;}if(image==null||hall==null||n<2){plan.setText("Import a screenshot and mark the Town Hall and at least two defenses.");return;}boolean air=army.getSelectedItemPosition()==0;float best=Float.MAX_VALUE,bx=0,by=0;
 for(int k=0;k<24;k++){double a=k*Math.PI/12;float dx=(float)Math.cos(a),dy=(float)Math.sin(a),r=.46f/Math.max(Math.abs(dx),Math.abs(dy));float x=.5f+r*dx,y=.5f+r*dy,vx=hall.x-x,vy=hall.y-y;float score=1.8f*(float)Math.hypot(vx,vy);for(Mark m:marks){if(m.t==0)continue;float t=Math.max(0,Math.min(1,((m.x-x)*vx+(m.y-y)*vy)/(vx*vx+vy*vy+.00001f)));float d=(float)Math.hypot(m.x-x-t*vx,m.y-y-t*vy);float w=air?(m.t==2?1.5f:.7f):(m.t==1?1.3f:.2f);score+=w*(float)Math.exp(-d*d/.018f);}if(score<best){best=score;bx=x;by=y;}}
 float vx=hall.x-bx,vy=hall.y-by,l=(float)Math.hypot(vx,vy);if(l<.001){plan.setText("Adjust screenshot framing.");return;}float px=-vy/l*.12f,py=vx/l*.12f;route=new float[]{bx,by,clamp(bx+px),clamp(by+py),clamp(bx-px),clamp(by-py),hall.x,hall.y};int clock=(int)Math.round(Math.atan2(bx-.5,.5-by)*6/Math.PI);clock=((clock%12)+12)%12;if(clock==0)clock=12;
 plan.setText("ENTRY: "+clock+" o'clock\n\nARMY ROLES\n"+(air?"Dragons, balloon support, funnel troops, rage and freeze as available.":"Tank troops, damage support, wall-opening and funnel troops, rage/heal/freeze as appropriate.")+"\n\nDEPLOYMENT GUIDE\n1. Establish both sides of the funnel near the teal side markers.\n2. Deploy the main force near the central teal marker.\n3. Add support behind it. Use spells as needed.\n4. Reserve suitable cleanup troops.\n\nThis is an approximate heuristic, not a guaranteed route. Check walls, traps, troop capacity, equipment and deployment boundaries.");board.invalidate();}
 class Board extends View {Paint p=new Paint(3);RectF r=new RectF();Board(){super(MainActivity.this);setContentDescription("Base annotation board");}float X(float x){return r.left+x*r.width();}float Y(float y){return r.top+y*r.height();}
 @Override protected void onDraw(Canvas c){c.drawColor(0xff1b2330);if(image==null){p.setColor(FG);p.setTextSize(dp(14));p.setTextAlign(Paint.Align.CENTER);c.drawText("No screenshot loaded",getWidth()/2f,getHeight()/2f,p);return;}float s=Math.min(getWidth()/(float)image.getWidth(),getHeight()/(float)image.getHeight()),w=image.getWidth()*s,h=image.getHeight()*s;r.set((getWidth()-w)/2,(getHeight()-h)/2,(getWidth()+w)/2,(getHeight()+h)/2);c.drawBitmap(image,null,r,p);if(route!=null){p.setColor(TEAL);p.setStrokeWidth(dp(3));c.drawLine(X(route[0]),Y(route[1]),X(route[6]),Y(route[7]),p);for(int i=0;i<6;i+=2)c.drawCircle(X(route[i]),Y(route[i+1]),dp(i==0?9:6),p);}for(Mark m:marks){p.setColor(m.t==0?GOLD:m.t==1?0xffff666d:0xffce98ff);c.drawCircle(X(m.x),Y(m.y),dp(10),p);p.setColor(BG);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(dp(10));c.drawText(m.t==0?"TH":m.t==1?"D":"A",X(m.x),Y(m.y)+dp(3),p);}}
 @Override public boolean onTouchEvent(MotionEvent e){if(image==null)return false;if(e.getAction()==MotionEvent.ACTION_DOWN){getParent().requestDisallowInterceptTouchEvent(true);return true;}if(e.getAction()==MotionEvent.ACTION_UP){getParent().requestDisallowInterceptTouchEvent(false);if(r.contains(e.getX(),e.getY())){int t=kind.getSelectedItemPosition();if(t==0)marks.removeIf(m->m.t==0);marks.add(new Mark((e.getX()-r.left)/r.width(),(e.getY()-r.top)/r.height(),t));changed();performClick();}return true;}if(e.getAction()==MotionEvent.ACTION_CANCEL)getParent().requestDisallowInterceptTouchEvent(false);return true;}
 @Override public boolean performClick(){super.performClick();return true;}}
}
