package app.atrium;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.Key;
import java.security.KeyStore;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.spec.GCMParameterSpec;

/** Keeps the keys for AI services. They are encrypted with a key that never leaves the hardware. */
final class Safe {
  private static final String MINE = "atrium";

  private final File dir;

  Safe(Context c) { dir = new File(Life.home(c), "keys"); }

  private Key key() throws Exception {
    KeyStore s = KeyStore.getInstance("AndroidKeyStore");
    s.load(null);
    if (!s.containsAlias(MINE)) {
      KeyGenerator g = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
      g.init(new KeyGenParameterSpec.Builder(MINE, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setKeySize(256).build());
      return g.generateKey();
    }
    return s.getKey(MINE, null);
  }

  private File file(String name) { return new File(dir, name.replaceAll("[^A-Za-z0-9_-]", "_") + ".bin"); }

  /** An empty one is forgotten. False when it couldn't be kept. */
  boolean put(String name, String value) {
    File f = file(name);
    if (value.isEmpty()) return !f.exists() || f.delete();
    try {
      Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
      c.init(Cipher.ENCRYPT_MODE, key());
      byte[] iv = c.getIV(), v = c.doFinal(Mail.utf8(value));
      if (!dir.isDirectory() && !dir.mkdirs()) return false;
      File t = new File(dir, "new.tmp");
      try (FileOutputStream o = new FileOutputStream(t)) { o.write(iv.length); o.write(iv); o.write(Mail.utf8(name).length); o.write(Mail.utf8(name)); o.write(v); }
      return t.renameTo(f);
    } catch (Exception e) { return false; }
  }

  /** All of them, for the start. */
  void all(Mail m) {
    File[] v = dir.listFiles();
    if (v == null) return;
    for (File f : v) {
      if (!f.getName().endsWith(".bin")) continue;
      try (FileInputStream i = new FileInputStream(f)) {
        byte[] b = Place.all(i, 1 << 20);
        int n = b[0] & 255, k = b[1 + n] & 255, at = 2 + n + k;
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(128, b, 1, n));
        m.u8(Core.SECRET).bytes(Arrays.copyOfRange(b, 2 + n, at)).bytes(c.doFinal(b, at, b.length - at));
      } catch (IOException e) { /* It can't be read now; perhaps the next time. */
      } catch (Exception e) { /* Made on another device: it opens nothing here. */ }
    }
  }
}
