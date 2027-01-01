package app.atrium;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.BindException;
import java.net.ConnectException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.NoRouteToHostException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * Lines to other computers. What goes over them is decided in Blood; here they are only opened,
 * read, written and closed. A safe line is checked against the certificates of the system, and
 * against the name that was asked for, before a word is sent.
 */
final class Net {
  /** Where the news goes. */
  interface Ear {
    void heard(Mail m);

    /** Bytes that wait to be read; a line stops reading while there are too many. */
    int waiting();
  }

  private static final long CALLED = 1L << 40;
  private static final byte[] END = new byte[0];

  private final Ear ear;
  private final Map<Long, Line> lines = new HashMap<>();
  private ServerSocket door;
  private long guests = CALLED;

  Net(Ear ear) { this.ear = ear; }

  private Mail news(int kind) { return new Mail().u8(Core.HEARD).u8(kind); }

  private void gone(long id, String why) { synchronized (lines) { lines.remove(id); } ear.heard(news(5).i64(id).text(why)); }

  private Line line(long id) { synchronized (lines) { return lines.get(id); } }

  void dial(long id, String host, int port, boolean safe) { Line l = new Line(id, host, port, safe); synchronized (lines) { lines.put(id, l); } l.start(); }

  void send(long id, byte[] b) { Line l = line(id); if (l != null) l.out.add(b); }

  void pour(long id, String path, long size) { Line l = line(id); if (l != null) l.out.add(new Load(path, size)); }

  void shut(long id) { Line l = line(id); if (l != null) l.shut(); }

  void deaf() { ServerSocket d = door; door = null; close(d); }

  /** Lets others call, on this device alone or for the whole network. */
  void listen(final int port, final boolean open) {
    deaf();
    final ServerSocket s;
    try {
      s = new ServerSocket();
      s.setReuseAddress(true);
      s.bind(new InetSocketAddress(InetAddress.getByAddress(open ? new byte[] {0, 0, 0, 0} : new byte[] {127, 0, 0, 1}), port), 16);
    } catch (BindException e) {
      ear.heard(news(1).text("Port " + port + " is in use by another app, or not free for apps. Choose another number above 1024."));
      return;
    } catch (Exception e) {
      ear.heard(news(1).text("Android can't listen on port " + port + "."));
      return;
    }
    door = s;
    Mail m = news(0).i32(port);
    List<String> h = open ? homes() : new ArrayList<String>();
    m.i32(h.size());
    for (String a : h) m.text(a);
    ear.heard(m);
    Thread t = new Thread("door") {
      @Override public void run() {
        while (door == s) {
          try {
            Socket c = s.accept();
            long id;
            synchronized (lines) { id = ++guests; }
            Line l = new Line(id, c);
            synchronized (lines) { lines.put(id, l); }
            ear.heard(news(2).i64(id).text(String.valueOf(c.getInetAddress().getHostAddress())));
            l.start();
          } catch (IOException e) { break; }
        }
      }
    };
    t.setDaemon(true);
    t.start();
  }

  /** The addresses other devices can reach this one at: those of a home first. */
  static List<String> homes() {
    List<String> o = new ArrayList<>();
    try {
      Enumeration<NetworkInterface> all = NetworkInterface.getNetworkInterfaces();
      while (all != null && all.hasMoreElements()) {
        NetworkInterface n = all.nextElement();
        if (!n.isUp() || n.isLoopback()) continue;
        Enumeration<InetAddress> a = n.getInetAddresses();
        while (a.hasMoreElements()) { InetAddress i = a.nextElement(); if (i instanceof Inet4Address && !i.isLinkLocalAddress()) o.add(i.getHostAddress()); }
      }
    } catch (Exception e) { return o; }
    Collections.sort(o, new Comparator<String>() { @Override public int compare(String a, String b) { return rank(a) - rank(b); } });
    return o;
  }

  private static int rank(String a) { return a.startsWith("192.168.") ? 0 : a.startsWith("10.") ? 1 : a.startsWith("100.") ? 2 : 3; }

  private static void close(java.io.Closeable c) { if (c != null) try { c.close(); } catch (IOException e) { /* It is gone either way. */ } }

  /** A file that is sent in base64. */
  private static final class Load {
    final String path;
    final long size;

    Load(String path, long size) { this.path = path; this.size = size; }
  }

  private final class Line extends Thread {
    final long id;
    final String host;
    final int port;
    final boolean safe;
    final LinkedBlockingQueue<Object> out = new LinkedBlockingQueue<>();
    volatile Socket s;
    volatile boolean ending;
    boolean told;

    Line(long id, String host, int port, boolean safe) { super("line"); this.id = id; this.host = host; this.port = port; this.safe = safe; setDaemon(true); }

    Line(long id, Socket s) { this(id, "", 0, false); this.s = s; }

    /** Closes once everything sent before is on its way. */
    void shut() { ending = true; if (s == null) { interrupt(); end(""); } else out.add(END); }

    /** Only the first word about the end of a line counts, and none does after the app hung up itself. */
    synchronized void end(String why) {
      close(s);
      out.add(END);
      if (told) return;
      told = true;
      if (ending && id < CALLED) { synchronized (lines) { lines.remove(id); } } else gone(id, why);
    }

    @Override public void run() {
      try {
        if (s == null) {
          Socket c = new Socket();
          c.connect(new InetSocketAddress(InetAddress.getByName(host.startsWith("[") ? host.substring(1, host.length() - 1) : host), port), 15000);
          c.setTcpNoDelay(true);
          if (safe) c = seal(c);
          if (ending) { close(c); end(""); return; }
          s = c;
          ear.heard(news(3).i64(id));
        } else s.setTcpNoDelay(true);
        final OutputStream to = s.getOutputStream();
        Thread w = new Thread("line out") { @Override public void run() { write(to); } };
        w.setDaemon(true);
        w.start();
        InputStream in = s.getInputStream();
        byte[] b = new byte[32768];
        int n;
        while ((n = in.read(b)) >= 0) {
          if (n > 0) ear.heard(news(4).i64(id).bytes(b, 0, n));
          while (ear.waiting() > 6000000 && !ending) Thread.sleep(5);
        }
        end("");
      } catch (UnknownHostException e) { end("The name " + host + " can't be found. Is this device online?");
      } catch (SocketTimeoutException e) { end(at() + " doesn't answer. Is it on, and in the same network?");
      } catch (ConnectException e) { end("Nothing answers at " + at() + ". Is the server running there, and is the port right?");
      } catch (NoRouteToHostException e) { end(at() + " can't be reached from this network.");
      } catch (SSLException e) { end("The safe connection to " + host + " failed: " + plain(e));
      } catch (SecurityException e) { end("Android doesn't let Atrium use the network.");
      } catch (Exception e) { end(s == null && !ending ? at() + " can't be reached: " + plain(e) : ""); }
    }

    private String at() { return host + ":" + port; }

    private String plain(Exception e) { String m = e.getMessage(); return m == null ? e.getClass().getSimpleName() : m; }

    private Socket seal(Socket c) throws IOException {
      SSLSocket t = (SSLSocket) ((SSLSocketFactory) SSLSocketFactory.getDefault()).createSocket(c, host, port, true);
      SSLParameters p = t.getSSLParameters();
      p.setEndpointIdentificationAlgorithm("HTTPS");
      t.setSSLParameters(p);
      t.setSoTimeout(20000);
      t.startHandshake();
      t.setSoTimeout(0);
      if (!HttpsURLConnection.getDefaultHostnameVerifier().verify(host, t.getSession())) { t.close(); throw new SSLException("its certificate is for another name."); }
      return t;
    }

    private void write(OutputStream to) {
      try {
        for (;;) {
          Object o = out.take();
          if (o == END) break;
          if (o instanceof byte[]) to.write((byte[]) o); else pour(to, (Load) o);
          if (out.isEmpty()) to.flush();
        }
        to.flush();
        if (ending) end("");
      } catch (Exception e) { end(""); }
    }

    /** Three bytes at a time become four letters, so pieces are cut where that comes out even. */
    private void pour(OutputStream to, Load l) throws IOException {
      byte[] b = new byte[49152];
      long left = l.size;
      try (FileInputStream f = new FileInputStream(l.path)) {
        while (left > 0) {
          int want = (int) Math.min(left, b.length), n = 0;
          while (n < want) { int k = f.read(b, n, want - n); if (k < 0) throw new IOException("shorter than it was"); n += k; }
          to.write(java.util.Base64.getEncoder().encode(n == b.length ? b : java.util.Arrays.copyOf(b, n)));
          left -= n;
        }
      }
    }
  }
}
