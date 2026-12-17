package com.katleho.pactv;
import java.io.*;
import java.net.*;
import java.security.SecureRandom;
import java.util.*;
import java.util.concurrent.*;
/** Local-only line protocol. Every session authenticates with the PIN shown on TV. */
public final class Link {
 public interface Listener { void status(String text,boolean connected);void command(String command);void latency(long ms); }
 public static final int PORT=47654;
 private final Listener listener;
 private volatile boolean closed=false;
 private volatile Socket peer;
 private volatile BufferedWriter out;
 private ServerSocket server;
 private final ExecutorService writes=Executors.newSingleThreadExecutor();
 private final ScheduledExecutorService clock=Executors.newSingleThreadScheduledExecutor();
 private volatile long lastPing=0;
 public final String pin=String.format(Locale.US,"%06d",new SecureRandom().nextInt(1000000));
 public Link(Listener l){listener=l;}
 public static String address(){try{Enumeration<NetworkInterface> ns=NetworkInterface.getNetworkInterfaces();while(ns.hasMoreElements()){NetworkInterface n=ns.nextElement();if(!n.isUp()||n.isLoopback())continue;Enumeration<InetAddress> as=n.getInetAddresses();while(as.hasMoreElements()){InetAddress a=as.nextElement();if(a instanceof Inet4Address && a.isSiteLocalAddress())return a.getHostAddress();}}}catch(Exception ignored){}return "No Wi-Fi address — connect to Wi-Fi";}
 public void host(){new Thread(()->{try{server=new ServerSocket();server.setReuseAddress(true);server.bind(new InetSocketAddress(PORT));listener.status("Waiting for your phone",false);while(!closed){Socket s=server.accept();new Thread(()->accept(s),"pac-pair").start();}}catch(Exception e){if(!closed)listener.status("Cannot host: "+e.getMessage(),false);}},"pac-host").start();}
 private void setup(Socket s)throws Exception{s.setTcpNoDelay(true);s.setSoTimeout(4500);s.setKeepAlive(true);}
 private synchronized boolean claim(Socket s,BufferedWriter w){if(peer!=null||closed)return false;peer=s;out=w;return true;}
 private void accept(Socket s){try{setup(s);BufferedReader r=new BufferedReader(new InputStreamReader(s.getInputStream(),"UTF-8"));BufferedWriter w=new BufferedWriter(new OutputStreamWriter(s.getOutputStream(),"UTF-8"));String h=readLine(r);if(!("HELLO "+pin).equals(h)){w.write("ERROR Wrong PIN\n");w.flush();s.close();return;}if(!claim(s,w)){w.write("ERROR Another phone is connected\n");w.flush();s.close();return;}w.write("OK\n");w.flush();listener.status("Phone connected · local Wi-Fi",true);read(s,r,true);}catch(Exception e){drop(s);} }
 public void connect(String ip,String code){new Thread(()->{Socket s=new Socket();try{listener.status("Connecting to TV…",false);s.connect(new InetSocketAddress(ip,PORT),3500);setup(s);BufferedReader r=new BufferedReader(new InputStreamReader(s.getInputStream(),"UTF-8"));BufferedWriter w=new BufferedWriter(new OutputStreamWriter(s.getOutputStream(),"UTF-8"));w.write("HELLO "+code+"\n");w.flush();String response=readLine(r);if(!"OK".equals(response))throw new IOException(response==null?"TV did not answer":response.replace("ERROR ",""));if(!claim(s,w)){s.close();return;}listener.status("Connected · direct Wi-Fi",true);clock.scheduleAtFixedRate(()->{lastPing=System.nanoTime();send("PING "+lastPing);},0,1,TimeUnit.SECONDS);read(s,r,false);}catch(Exception e){if(!closed)listener.status("Unable to connect: "+e.getMessage()+". Check Wi-Fi, TV address and PIN.",false);drop(s);}},"pac-connect").start();}
 private static String readLine(BufferedReader r)throws IOException {StringBuilder b=new StringBuilder();int c;while((c=r.read())!=-1){if(c=='\n')return b.toString();if(c!='\r')b.append((char)c);if(b.length()>128)throw new IOException("Invalid message");}return null;}
 private void read(Socket s,BufferedReader r,boolean host){try{String line;while(!closed&&(line=readLine(r))!=null){if(host){if(line.startsWith("PING "))send("PONG "+line.substring(5));else if(line.matches("DIR [0-3]")||line.equals("START")||line.equals("PAUSE")||line.equals("RESTART"))listener.command(line);}else if(line.startsWith("PONG ")){try{long sent=Long.parseLong(line.substring(5));listener.latency(Math.max(0,(System.nanoTime()-sent)/1000000));}catch(Exception ignored){}}}}catch(Exception ignored){}finally{drop(s);}}
 public void send(String msg){if(closed)return;try{writes.execute(()->{try{BufferedWriter w=out;if(w!=null){w.write(msg);w.write('\n');w.flush();}}catch(Exception e){Socket s=peer;if(s!=null)drop(s);}});}catch(RejectedExecutionException ignored){}}
 private synchronized void drop(Socket s){try{s.close();}catch(Exception ignored){}if(peer==s){peer=null;out=null;if(!closed)listener.status("Connection lost — game paused. Reconnect your phone.",false);}}
 public void close(){closed=true;try{if(server!=null)server.close();}catch(Exception ignored){}Socket s=peer;if(s!=null)drop(s);clock.shutdownNow();writes.shutdownNow();}
}
