package app.atrium;

import android.content.Context;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/**
 * Autopsy, the search engine beside the app, as a process of its own. It lies in the package among the
 * libraries, because that is the one place Android lets an app start a program from. It holds the other
 * end of a line to the app and ends as soon as that is gone, however the app came to its end.
 */
final class Beside {
  private final Context c;
  private final Life life;
  private Process one;

  Beside(Context c, Life life) { this.c = c; this.life = life; }

  /** `start`, a folder, the word it is asked with, and two keys; or `stop`. */
  synchronized void ask(String[] v) {
    stop();
    if (v.length < 5 || !v[0].equals("start")) return;
    File exe = new File(c.getApplicationInfo().nativeLibraryDir, "libautopsy.so");
    if (!exe.isFile()) { life.ended(-1, "Autopsy is missing from this installation. Install Atrium again."); return; }
    try {
      ProcessBuilder b = new ProcessBuilder(exe.getPath(), ".", "--with-parent").directory(new File(v[1])).redirectErrorStream(true);
      // What only it may know goes by the environment, which no other app can read, not by the arguments.
      Map<String, String> e = b.environment();
      e.put("AUTOPSY_TOKEN", v[2]);
      e.put("AUTOPSY_BRAVE_KEY", v[3]);
      e.put("AUTOPSY_MARGINALIA_KEY", v[4]);
      one = b.start();
      watch(one);
    } catch (IOException e) { life.ended(-1, "Android didn't let Autopsy start: " + e.getMessage()); }
  }

  private void stop() {
    Process p = one;
    one = null;
    if (p != null) p.destroy();
  }

  /** Hears what it says, which is only ever why it ends, and waits for that. */
  private void watch(final Process p) {
    Thread t = new Thread("autopsy") {
      @Override public void run() {
        ByteArrayOutputStream said = new ByteArrayOutputStream();
        try (InputStream i = p.getInputStream()) {
          byte[] b = new byte[2048];
          for (int n; (n = i.read(b)) >= 0; ) if (said.size() < 2000) said.write(b, 0, n);
        } catch (IOException e) { /* It was ended from here. */ }
        int code;
        try { code = p.waitFor(); } catch (InterruptedException e) { return; }
        synchronized (Beside.this) { if (one != p) return; one = null; }
        life.ended(code, new String(said.toByteArray(), java.nio.charset.StandardCharsets.UTF_8).trim());
      }
    };
    t.setDaemon(true);
    t.start();
  }
}
