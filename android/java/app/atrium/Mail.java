package app.atrium;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** Bytes on their way to the app, lowest byte first. */
final class Mail {
  private byte[] b = new byte[256];
  private int n;

  int size() { return n; }

  private void room(int more) { if (n + more > b.length) b = Arrays.copyOf(b, Math.max(b.length * 2, n + more)); }

  Mail u8(int v) { room(1); b[n++] = (byte) v; return this; }

  Mail i32(int v) { room(4); for (int i = 0; i < 4; i++) b[n++] = (byte) (v >>> (8 * i)); return this; }

  Mail i64(long v) { room(8); for (int i = 0; i < 8; i++) b[n++] = (byte) (v >>> (8 * i)); return this; }

  Mail f32(float v) { return i32(Float.floatToRawIntBits(v)); }

  Mail f64(double v) { return i64(Double.doubleToRawLongBits(v)); }

  Mail bytes(byte[] v, int from, int len) { i32(len); room(len); System.arraycopy(v, from, b, n, len); n += len; return this; }

  Mail bytes(byte[] v) { return bytes(v, 0, v.length); }

  Mail text(String s) { return bytes(utf8(s)); }

  Mail add(Mail o) { room(o.n); System.arraycopy(o.b, 0, b, n, o.n); n += o.n; return this; }

  byte[] take() { byte[] o = Arrays.copyOf(b, n); n = 0; if (b.length > 1 << 16) b = new byte[256]; return o; }

  /** Half of a letter, which a keyboard can leave behind, would become a question mark. */
  static byte[] utf8(String s) { return s == null ? new byte[0] : s.getBytes(StandardCharsets.UTF_8); }

  /** Reads what the app answered. */
  static final class In {
    final byte[] b;
    int at;

    In(byte[] b) { this.b = b; }

    boolean more() { return at < b.length; }

    int u8() { return b[at++] & 255; }

    int i32() { int v = 0; for (int i = 0; i < 4; i++) v |= (b[at++] & 255) << (8 * i); return v; }

    long i64() { long v = 0; for (int i = 0; i < 8; i++) v |= (b[at++] & 255L) << (8 * i); return v; }

    float f32() { return Float.intBitsToFloat(i32()); }

    double f64() { return Double.longBitsToDouble(i64()); }

    byte[] bytes() { int n = i32(); byte[] o = Arrays.copyOfRange(b, at, at + n); at += n; return o; }

    String text() { int n = i32(); String s = new String(b, at, n, StandardCharsets.UTF_8); at += n; return s; }
  }
}
