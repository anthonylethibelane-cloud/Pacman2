package com.katleho.pactv;
import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.*;
public final class GameView extends View {
 public interface Events {void state(boolean playing);void best(int score);}
 public final Engine game=new Engine();
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final RectF rect=new RectF();
 private static final int[] COLORS={0xffff6e8a,0xff5de4e2,0xffbd99ff};
 private final Bitmap board=Bitmap.createBitmap(570,630,Bitmap.Config.RGB_565);
 private final Canvas bc=new Canvas(board);
 private final Events events;
 private int revision=-1,best=0,lastState=-1;
 private long previous=0,accum=0;
 private float oldX=9,oldY=15;private final float[] oldGX={8,10,9},oldGY={9,9,10};
 private boolean active=true,paired=false,solo=false;
 public String ip="",pin="",connection="Waiting for phone";
 public GameView(Context c,Events e,int high){super(c);events=e;best=high;setFocusable(true);setFocusableInTouchMode(true);setLayerType(View.LAYER_TYPE_NONE,null);}
 public void setSolo(boolean s){solo=s;}
 public void setConnected(String s,boolean ready){connection=s;paired=ready;if(!ready&&!solo)game.pause("Controller disconnected");invalidate();}
 public void command(String cmd){if(cmd.startsWith("DIR ")){game.input(Integer.parseInt(cmd.substring(4)));}else if(solo||paired){if(cmd.equals("START"))game.start();if(cmd.equals("PAUSE"))game.toggle();if(cmd.equals("RESTART"))game.reset();}previous=SystemClock.uptimeMillis();invalidate();}
 public void suspend(){active=false;game.pause("Paused");invalidate();}
 public void resume(){active=true;previous=0;invalidate();}
 private void color(int c){p.setColor(c);p.setStyle(Paint.Style.FILL);p.setAlpha(255);}
 private void text(Canvas c,String t,float x,float y,float size,int col){color(col);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));c.drawText(t,x,y,p);}
 private void cache(){bc.drawColor(Color.rgb(7,10,20));for(int y=0;y<21;y++)for(int x=0;x<19;x++){char ch=Engine.MAP[y].charAt(x);if(ch=='#'){rect.set(x*30+3,y*30+3,x*30+27,y*30+27);color(0xff152648);bc.drawRoundRect(rect,6,6,p);color(0xff375ca4);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1);bc.drawRoundRect(rect,6,6,p);p.setStyle(Paint.Style.FILL);}else if(game.dots[y][x]!=' '){color(game.dots[y][x]=='o'?0xffe9ff69:0xffffe4ae);bc.drawCircle(x*30+15,y*30+15,game.dots[y][x]=='o'?6:2.4f,p);}}revision=game.revision;}
 @Override protected void onDraw(Canvas c){super.onDraw(c);long now=SystemClock.uptimeMillis();if(previous==0)previous=now;long dt=Math.min(150,now-previous);previous=now;if(active&&game.state==1){accum+=dt;while(accum>=game.interval()){accum-=game.interval();oldX=game.x;oldY=game.y;for(int i=0;i<3;i++){oldGX[i]=game.gx[i];oldGY[i]=game.gy[i];}game.step();if(game.state!=1)break;}}else{accum=0;oldX=game.x;oldY=game.y;for(int i=0;i<3;i++){oldGX[i]=game.gx[i];oldGY[i]=game.gy[i];}}
 if(game.state!=lastState){lastState=game.state;events.state(game.state==1);}if(game.score>best){best=game.score;events.best(best);}if(revision!=game.revision)cache();
 c.drawColor(0xff080c17);float unit=getHeight()/720f;c.scale(unit,unit);float w=getWidth()/unit,h=720;boolean wide=w>h*1.25f;float scale=Math.min((wide?w*.56f:w-24)/570,(h-100)/630);float bw=570*scale,bh=630*scale,ox=(w-bw)/2,oy=(h-bh)/2+14;
 text(c,"PAC",24,35,24,0xfff3f4ed);text(c,"TV",76,35,24,0xffe9ff69);text(c,"MADE BY KATLEHO LETHIBELANE",wide?w-340:140,32,wide?14:9,0xff8da4bf);
 c.save();c.translate(ox,oy);c.scale(scale,scale);color(0xffffffff);c.drawBitmap(board,0,0,p);
 float f=game.state==1?Math.min(1,(float)accum/game.interval()):1;
 float px=oldX+(game.x-oldX)*f,py=oldY+(game.y-oldY)*f;if(Math.abs(oldX-game.x)>1||Math.abs(oldY-game.y)>1){px=game.x;py=game.y;}
 color(0xffe9ff69);float mouth=game.state==1?15+15*(float)Math.abs(Math.sin(now/100.0)):28;rect.set(px*30+3,py*30+3,px*30+27,py*30+27);float a=game.dir==Engine.LEFT?180:game.dir==Engine.UP?270:game.dir==Engine.DOWN?90:0;c.drawArc(rect,a+mouth,360-mouth*2,true,p);
 for(int i=0;i<3;i++){float xx=oldGX[i]+(game.gx[i]-oldGX[i])*f,yy=oldGY[i]+(game.gy[i]-oldGY[i])*f;if(Math.abs(oldGX[i]-game.gx[i])>1||Math.abs(oldGY[i]-game.gy[i])>1){xx=game.gx[i];yy=game.gy[i];}float cx=xx*30+15,cy=yy*30+15;color(game.power>0?0xff497cff:COLORS[i]);rect.set(cx-12,cy-12,cx+12,cy+12);c.drawRoundRect(rect,10,10,p);color(0xff080c17);for(int j=-1;j<=1;j++)c.drawCircle(cx+j*8,cy+13,3,p);color(Color.WHITE);c.drawOval(cx-8,cy-6,cx-1,cy+3,p);c.drawOval(cx+2,cy-6,cx+9,cy+3,p);color(0xff111c32);c.drawCircle(cx-3,cy-1,2,p);c.drawCircle(cx+7,cy-1,2,p);}
 if(game.state!=1){color(0xe8070a14);c.drawRect(0,240,570,400,p);p.setTextAlign(Paint.Align.CENTER);text(c,game.message,285,290,26,0xffe9ff69);text(c,(!solo&&!paired)?"Connect your phone to begin":"Press START on your phone or OK on the remote",285,334,17,0xffc1cde0);text(c,"Score "+game.score+"   •   Lives "+game.lives,285,370,18,Color.WHITE);p.setTextAlign(Paint.Align.LEFT);}c.restore();
 if(wide){float left=Math.max(22,ox-230),right=ox+bw+24;text(c,"SCORE",left,120,14,0xff8da4bf);text(c,""+game.score,left,166,40,Color.WHITE);text(c,"BEST  "+best,left,205,16,0xff8da4bf);text(c,"LEVEL  "+game.level,left,275,20,0xffe9ff69);text(c,"LIVES  "+game.lives,left,315,20,0xffff9cae);text(c,solo?"LOCAL PLAY":"DIRECT WI-FI",right,120,15,0xffe9ff69);if(!solo){text(c,"TV ADDRESS",right,166,12,0xff8da4bf);text(c,ip,right,196,18,Color.WHITE);text(c,"PAIRING PIN",right,242,12,0xff8da4bf);text(c,pin,right,280,30,0xffe9ff69);text(c,paired?"● Phone connected":"○ Waiting for phone",right,325,14,paired?0xff91e3ac:0xffc2cde0);}text(c,"OK  Start / pause",right,h-130,14,0xff8da4bf);text(c,"BACK  Menu",right,h-100,14,0xff8da4bf);}
 else{text(c,"SCORE "+game.score+"    LEVEL "+game.level+"    LIVES "+game.lives,20,62,14,Color.WHITE);if(!solo)text(c,ip+"   PIN "+pin,20,h-15,13,0xffe9ff69);}
 if(active&&game.state==1)postInvalidateDelayed(33);
 }
 @Override public boolean onKeyDown(int key,KeyEvent e){if(e.getRepeatCount()>0)return true;switch(key){case KeyEvent.KEYCODE_DPAD_LEFT:command("DIR 0");return true;case KeyEvent.KEYCODE_DPAD_UP:command("DIR 1");return true;case KeyEvent.KEYCODE_DPAD_RIGHT:command("DIR 2");return true;case KeyEvent.KEYCODE_DPAD_DOWN:command("DIR 3");return true;case KeyEvent.KEYCODE_DPAD_CENTER:case KeyEvent.KEYCODE_ENTER:case KeyEvent.KEYCODE_SPACE:command(game.state==1?"PAUSE":"START");return true;}return super.onKeyDown(key,e);}
}
