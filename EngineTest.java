package com.katleho.pactv;
import java.util.*;
public final class EngineTest {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args){
 Engine e=new Engine(new Random(4));boolean[][] seen=new boolean[21][19];ArrayDeque<int[]> q=new ArrayDeque<>();q.add(new int[]{9,15});seen[15][9]=true;int found=0;
 while(!q.isEmpty()){int[] p=q.remove();if(e.dots[p[1]][p[0]]!=' ')found++;for(int d=0;d<4;d++){int x=p[0]+Engine.DX[d],y=p[1]+Engine.DY[d];if(e.pass(x,y)&&!seen[y][x]){seen[y][x]=true;q.add(new int[]{x,y});}}}
 check(found==e.remaining,"Every pellet must be reachable");e.start();e.input(Engine.UP);e.step();check(e.x==8&&e.y==15,"Blocked turn must preserve movement");check(e.score==10,"Dot scoring");e.input(Engine.DOWN);e.step();check(e.x==7&&e.y==15,"Buffer unavailable turn");e.step();check(e.x==6&&e.y==15,"Continue toward next opening");e.step();check(e.y==16&&e.x==6,"Buffered turn at next opening");
 e.pause("test");int x=e.x;e.step();check(e.x==x&&e.state==2,"Pause halts simulation");e.reset();e.start();e.x=1;e.y=1;e.input(Engine.LEFT);e.dir=Engine.LEFT;e.step();check(e.power>0&&e.score==50,"Power pellet activates");e.gx[0]=1;e.gy[0]=1;e.step();check(e.score>=250&&e.lives==3,"Powered ghost scoring");
 e.reset();e.start();e.x=1;e.y=1;e.dots[1][1]=' ';e.dir=e.want=Engine.LEFT;e.gx[0]=1;e.gy[0]=1;e.step();check(e.lives==2&&e.state==2,"Collision loses life and pauses");
 e.reset();for(int j=0;j<21;j++)Arrays.fill(e.dots[j],' ');e.dots[15][8]='.';e.remaining=1;e.start();e.step();check(e.level==2&&e.state==4,"Level completion");e.start();check(e.remaining>1&&e.state==1,"Next level resets maze");
 for(int k=0;k<10000;k++){if(e.state!=1)e.start();e.input(e.random.nextInt(4));e.step();check(e.pass(e.x,e.y),"Player cannot enter walls");for(int i=0;i<3;i++)check(e.pass(e.gx[i],e.gy[i]),"Ghost cannot enter walls");}
 System.out.println("PASS: reachable maze, queued turns, dots, power pellets, ghost collisions, pause, levels, 10,000 simulated steps.");
 }
}
