package com.katleho.pactv;
import java.util.concurrent.*;
import java.io.*;import java.net.*;
public final class LinkTest {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args)throws Exception{
 CountDownLatch hosting=new CountDownLatch(1),paired=new CountDownLatch(1),input=new CountDownLatch(1),pong=new CountDownLatch(1),lost=new CountDownLatch(1);
 Link host=new Link(new Link.Listener(){public void status(String s,boolean c){if(s.startsWith("Waiting"))hosting.countDown();if(c)paired.countDown();if(s.startsWith("Connection lost"))lost.countDown();}public void command(String s){if(s.equals("DIR 1"))input.countDown();}public void latency(long ms){}});
 Link client=new Link(new Link.Listener(){public void status(String s,boolean c){}public void command(String s){}public void latency(long ms){pong.countDown();}});
 try{host.host();check(hosting.await(3,TimeUnit.SECONDS),"Host must start");
 Socket invalid=new Socket("127.0.0.1",Link.PORT);invalid.setSoTimeout(2000);PrintWriter w=new PrintWriter(invalid.getOutputStream(),true);w.println("HELLO wrong");String response=new BufferedReader(new InputStreamReader(invalid.getInputStream())).readLine();check(response.equals("ERROR Wrong PIN"),"PIN protection");invalid.close();
 client.connect("127.0.0.1",host.pin);check(paired.await(3,TimeUnit.SECONDS),"Pairing succeeds");check(pong.await(3,TimeUnit.SECONDS),"Heartbeat roundtrip");client.send("DIR 1");check(input.await(3,TimeUnit.SECONDS),"Direction relayed");client.close();check(lost.await(3,TimeUnit.SECONDS),"Disconnect detected");System.out.println("PASS: real local sockets, PIN rejection, pairing, direction relay, heartbeat and disconnect detection.");
 }finally{host.close();client.close();}
 }
}
