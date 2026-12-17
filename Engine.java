package com.katleho.pactv;
import java.util.Random;
public final class Engine {
 public static final String[] MAP={
 "###################","#o.......#.......o#","#.##.###.#.###.##.#","#.................#","#.##.#.#####.#.##.#","#....#...#...#....#","####.###.#.###.####","#....#.......#....#","#.##.#.## ##.#.##.#","#......#   #......#","#.##.#.#   #.#.##.#","#....#.......#....#","####.#.#####.#.####","#........#........#","#.##.###.#.###.##.#","#o.#..... .....#.o#","##.#.#.#####.#.#.##","#....#...#...#....#","#.######.#.######.#","#.................#","###################"};
 public static final int LEFT=0,UP=1,RIGHT=2,DOWN=3;
 static final int[] DX={-1,0,1,0},DY={0,-1,0,1};
 public int x,y,dir=LEFT,want=LEFT,score=0,lives=3,level=1,power=0,remaining=0,tick=0;
 public int state=0; // 0 ready, 1 playing, 2 paused, 3 over, 4 level clear
 public String message="Ready to chase?";
 public final int[] gx={8,10,9},gy={9,9,10},gd={UP,UP,UP};
 public final char[][] dots=new char[21][19];
 public int revision=0; public final Random random;
 public Engine(){this(new Random());} public Engine(Random rng){random=rng;reset();}
 public void reset(){score=0;lives=3;level=1;tick=0;newLevel();state=0;message="Ready to chase?";}
 void positions(){x=9;y=15;dir=want=LEFT;gx[0]=8;gx[1]=10;gx[2]=9;gy[0]=9;gy[1]=9;gy[2]=10;gd[0]=gd[1]=gd[2]=UP;power=0;}
 void newLevel(){remaining=0;for(int y=0;y<21;y++)for(int x=0;x<19;x++){char c=MAP[y].charAt(x);dots[y][x]=(c=='.'||c=='o')?c:' ';if(dots[y][x]!=' ')remaining++;}positions();revision++;}
 public boolean pass(int x,int y){return x>=0&&x<19&&y>=0&&y<21&&MAP[y].charAt(x)!='#';}
 public boolean can(int x,int y,int d){return pass(x+DX[d],y+DY[d]);}
 public void input(int d){if(d>=0&&d<4)want=d;}
 public void start(){if(state==3)reset();if(state==4)newLevel();state=1;}
 public void pause(String reason){if(state==1){state=2;message=reason;}}
 public void toggle(){if(state==1)pause("Take a breather");else start();}
 public int interval(){return Math.max(105,175-(level-1)*10);}
 boolean collide(){for(int i=0;i<3;i++)if(gx[i]==x&&gy[i]==y){if(power>0){score+=200;gx[i]=9;gy[i]=9;}else{lives--;positions();state=lives==0?3:2;message=lives==0?"Game over":"Caught! Ready to try again?";return true;}}return false;}
 public void step(){if(state!=1)return;tick++;if(power>0)power--;if(can(x,y,want))dir=want;if(can(x,y,dir)){x+=DX[dir];y+=DY[dir];}char c=dots[y][x];if(c!=' '){score+=c=='o'?50:10;if(c=='o')power=55;dots[y][x]=' ';remaining--;revision++;}if(collide())return;
 if(tick%(power>0?3:2)==0)for(int i=0;i<3;i++){int chosen=-1,best=power>0?Integer.MIN_VALUE:Integer.MAX_VALUE;int count=0;for(int d=0;d<4;d++)if(can(gx[i],gy[i],d))count++;for(int d=0;d<4;d++){if(!can(gx[i],gy[i],d)||(count>1&&d==(gd[i]+2)%4))continue;int distance=Math.abs(gx[i]+DX[d]-x)+Math.abs(gy[i]+DY[d]-y);distance+=random.nextInt(4);if((power>0&&distance>best)||(power==0&&distance<best)){best=distance;chosen=d;}}if(chosen>=0){gd[i]=chosen;gx[i]+=DX[chosen];gy[i]+=DY[chosen];}}
 if(collide())return;if(remaining==0){level++;state=4;message="Maze cleared! Next level";}}
}
