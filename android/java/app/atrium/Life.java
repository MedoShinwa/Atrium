package app.atrium;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Handler;
import android.os.Looper;
import android.view.Choreographer;
import android.view.Surface;
import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.TimeZone;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * The thread the app lives on. It sleeps until something happens or the app has something to do, and
 * follows the screen's own rhythm while something moves. There is one, for as long as the process
 * lasts, however often the window goes and comes back.
 */
final class Life extends Thread implements Net.Ear, Choreographer.FrameCallback {
  private static Life one;

  /** What the app shows itself through: the activity while there is one. */
  interface Face {
    void ask(String name, String[] args);

    void held(int said, int kind, String text, int a, int b);

    void bars(boolean dark, int color);

    void leave();

    void moving(boolean on);

    void fell();
  }

  private final Context c;
  private final Handler front = new Handler(Looper.getMainLooper());
  private final Net net = new Net(this);
  private final Beside beside;
  private final Mail box = new Mail();
  private Looper looper;
  private Handler back;
  private Choreographer beat;
  private long seat;
  private double last;
  private boolean framed;
  private boolean due;
  private boolean moves;
  private boolean dead;
  private volatile int waiting;
  volatile Face face;
  final long born = System.currentTimeMillis();

  /** Pages in pages in pages need a deep stack; the usual one of a thread is small. */
  private Life(Context c) { super(null, null, "atrium", 16 << 20); this.c = c.getApplicationContext(); beside = new Beside(this.c, this); }

  @Override public void run() {
    Looper.prepare();
    synchronized (this) { looper = Looper.myLooper(); notifyAll(); }
    android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_DISPLAY);
    Looper.loop();
  }

  private synchronized Looper looper() {
    while (looper == null) try { wait(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    return looper;
  }

  static synchronized Life of(Context c, Mail first) {
    if (one == null) { one = new Life(c); one.start(); one.begin(first); }
    return one;
  }

  static synchronized boolean alive() { return one != null && !one.dead; }

  // ── Time ──────────────────────────────────────────────────────────────────────────────────

  /**
   * What lies between the clock of the screen, which begins anew with every start of the device, and the
   * date. The app knows one clock only: what moves and what is written down with a date are told the same.
   */
  private static volatile double apart = System.currentTimeMillis() - mono();

  private static double mono() { return System.nanoTime() / 1.0e6; }

  /** A moment on the clock of the screen, in milliseconds since 1970. */
  static double date(double mono) { return mono + apart; }

  static double now() { return date(mono()); }

  /** Minutes east of Greenwich, with summer time. */
  static int zone() { return TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 60000; }

  /** Looks at the calendar again: the other clock stands still while the device sleeps, and people set the time. */
  private void align() {
    double d = System.currentTimeMillis() - mono(), off = d - apart;
    if (Math.abs(off) < 400) return;
    apart = d;
    last += off;
  }

  static File home(Context c) { return new File(c.getFilesDir(), "Atrium"); }

  // ── Beginning ─────────────────────────────────────────────────────────────────────────────

  private void begin(final Mail first) {
    back = new Handler(looper());
    back.post(new Runnable() {
      @Override public void run() {
        beat = Choreographer.getInstance();
        Mail m = new Mail().text(home(c).getPath()).text(docs(c).getPath()).i32(zone());
        fonts(m);
        if (first != null) m.add(first);
        last = now();
        seat = Core.open(last, m.take());
        if (seat == 0) { fall(); return; }
        turn(now());
      }
    });
  }

  /** Where the sample goes: a folder that needs no permission. */
  static File docs(Context c) { File f = c.getExternalFilesDir(null); return f != null ? f : c.getFilesDir(); }

  /** The letters lie in the package as they are, so they are read straight from it. */
  private void fonts(Mail m) {
    try {
      for (String n : c.getAssets().list("fonts")) {
        if (!n.endsWith(".ttf")) continue;
        try (AssetFileDescriptor d = c.getAssets().openFd("fonts/" + n)) {
          m.u8(Core.FONT).text(n.substring(0, n.lastIndexOf('.'))).text(c.getApplicationInfo().sourceDir).i64(d.getStartOffset()).i64(d.getLength());
        }
      }
    } catch (IOException e) { throw new IllegalStateException("fonts", e); }
  }

  // ── News ──────────────────────────────────────────────────────────────────────────────────

  /** Tells the app something; it hears of it at once, or with the next picture while things move. */
  void tell(Mail m) {
    synchronized (box) { box.add(m); waiting = box.size(); if (due || framed) return; due = true; }
    back.post(turner);
  }

  @Override public void heard(Mail m) { tell(m); }

  /** The search engine ended without having been told to, or couldn't be started. */
  void ended(int code, String why) { tell(new Mail().u8(Core.WEB).i32(code).text(why)); }

  @Override public int waiting() { return waiting; }

  private final Runnable turner = new Runnable() { @Override public void run() { align(); turn(now()); } };

  @Override public void doFrame(long nanos) { framed = false; align(); turn(date(nanos / 1.0e6)); }

  /** One turn of the app, and what follows from it. */
  private void turn(double t) {
    if (dead || seat == 0) return;
    byte[] in;
    synchronized (box) { back.removeCallbacks(turner); due = false; in = box.take(); waiting = 0; }
    // What is told may have happened after the picture this turn is for was due.
    last = Math.max(last, t);
    byte[] out = Core.turn(seat, last, in);
    if (out == null) { fall(); return; }
    Mail.In r = new Mail.In(out);
    double rest = r.f64();
    boolean on = r.u8() != 0;
    while (r.more()) obey(r);
    if (on != moves) { moves = on; final boolean m = on; front.post(new Runnable() { @Override public void run() { if (face != null) face.moving(m); } }); }
    synchronized (box) {
      if (framed) return;
      if (on || (rest > 0.0 && rest < 9.0)) { framed = true; beat.postFrameCallback(this); } else if (!due && rest < 1.0e8) { if (rest <= 0.0) { due = true; back.post(turner); } else back.postDelayed(turner, (long) Math.ceil(rest)); }
    }
  }

  private void obey(Mail.In r) {
    switch (r.u8()) {
      case Core.ASK: {
        final String name = r.text();
        final String[] args = new String[r.u8()];
        for (int i = 0; i < args.length; i++) args[i] = r.text();
        // The search engine belongs to the app, not to what shows it.
        if (name.equals("autopsy")) { beside.ask(args); break; }
        front.post(new Runnable() { @Override public void run() { if (face != null) face.ask(name, args); } });
        break;
      }
      case Core.WANT: want(r); break;
      case Core.HELD: {
        final int said = r.i32(), kind = r.u8();
        final String text = r.text();
        final int a = r.i32(), b = r.i32();
        front.post(new Runnable() { @Override public void run() { if (face != null) face.held(said, kind, text, a, b); } });
        break;
      }
      case Core.BARS: { final boolean dark = r.u8() != 0; final int color = r.i32(); front.post(new Runnable() { @Override public void run() { if (face != null) face.bars(dark, color); } }); break; }
      case Core.LEAVE: front.post(new Runnable() { @Override public void run() { if (face != null) face.leave(); } }); break;
      case Core.DRAW: draw(r); break;
      default: r.at = r.b.length;
    }
  }

  private void want(Mail.In r) {
    switch (r.u8()) {
      case 0: { final int port = r.i32(); final boolean open = r.u8() != 0; net.listen(port, open); break; }
      case 1: net.deaf(); break;
      case 2: { long id = r.i64(); String host = r.text(); int port = r.i32(); net.dial(id, host, port, r.u8() != 0); break; }
      case 3: { long id = r.i64(); net.send(id, r.bytes()); break; }
      case 4: { long id = r.i64(); String path = r.text(); net.pour(id, path, r.i64()); break; }
      default: net.shut(r.i64());
    }
  }

  /** The app has stopped by itself. What happened is in a file; the next start tells of it. */
  private void fall() {
    dead = true;
    front.post(new Runnable() { @Override public void run() { if (face != null) face.fell(); else Runtime.getRuntime().exit(2); } });
  }

  // ── The window ────────────────────────────────────────────────────────────────────────────

  /** Waits until it is done: a window that is taken away must not be painted on any more. */
  void window(final Surface s) {
    ask(new Runnable() { @Override public void run() { if (seat != 0 && !dead) { Core.window(seat, s); if (s != null) turn(now()); } } }, 4000);
  }

  /** Tells the app something that has to be done when this returns: the system may end it right after. */
  void settle(Mail m) {
    synchronized (box) { box.add(m); }
    ask(turner, 4000);
  }

  /** The app is about to end because something else failed in the thread `t`: what is typed is written. */
  static void rescue(Thread t) { Life l = one; if (l != null && l != t && !l.dead && l.back != null) l.settle(new Mail().u8(Core.SAVE)); }

  /** One page for the printer, asked from another thread. */
  byte[] sheet(final byte[] what) {
    final byte[][] o = new byte[1][];
    ask(new Runnable() { @Override public void run() { if (seat != 0 && !dead) o[0] = Core.sheet(seat, what); } }, 60000);
    return o[0];
  }

  private void ask(final Runnable r, long ms) {
    final CountDownLatch l = new CountDownLatch(1);
    back.post(new Runnable() { @Override public void run() { try { r.run(); } finally { l.countDown(); } } });
    try { l.await(ms, TimeUnit.MILLISECONDS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
  }

  // ── Letters the system draws ──────────────────────────────────────────────────────────────

  /** The outlines of single letters in scripts whose fonts the app can't read, in ems with y upwards. */
  private void draw(Mail.In r) {
    int n = r.i32();
    Mail m = new Mail().u8(Core.GLYPH).i32(n);
    Paint p = new Paint();
    p.setTextSize(1000);
    HashSet<Integer> done = new HashSet<>();
    for (int i = 0; i < n; i++) {
      int slot = r.u8(), ch = r.i32();
      done.add(ch);
      String s = new String(Character.toChars(ch));
      Path path = new Path();
      p.getTextPath(s, 0, s.length(), 0, 0, path);
      m.u8(slot).i32(ch).f32(p.measureText(s) / 1000f);
      lines(m, path.approximate(2f));
    }
    tell(m);
  }

  /** `v` has three numbers a point: how far along the whole way it is, x and y. A new line begins where
   * the way doesn't grow although the place does. */
  static void lines(Mail m, float[] v) {
    int points = v.length / 3, count = 0;
    for (int i = 0; i < points; i++) if (starts(v, i)) count++;
    m.i32(count);
    for (int i = 0; i < points;) {
      int e = i + 1;
      while (e < points && !starts(v, e)) e++;
      m.i32(e - i);
      for (int k = i; k < e; k++) m.f32(v[k * 3 + 1] / 1000f).f32(-v[k * 3 + 2] / 1000f);
      i = e;
    }
  }

  private static boolean starts(float[] v, int i) { return i == 0 || (v[i * 3] == v[i * 3 - 3] && (v[i * 3 + 1] != v[i * 3 - 2] || v[i * 3 + 2] != v[i * 3 - 1])); }
}
