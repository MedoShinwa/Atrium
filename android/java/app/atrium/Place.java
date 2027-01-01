package app.atrium;

import android.Manifest;
import android.content.ContentResolver;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.provider.OpenableColumns;
import android.webkit.MimeTypeMap;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;

/** Where files are. Android speaks of them in addresses of its own; the app wants paths. */
final class Place {
  private Place() {}

  /** Whether the app may use folders that anyone can see, and not only its own. */
  static boolean free(Context c) {
    if (Build.VERSION.SDK_INT >= 30) return Environment.isExternalStorageManager();
    return c.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
  }

  /** The path of a folder that was chosen, or null when it isn't one of this device. */
  static String folder(Uri tree) {
    String id;
    try { id = DocumentsContract.getTreeDocumentId(tree); } catch (Exception e) { return null; }
    return path(tree.getAuthority(), id);
  }

  static String path(String who, String id) {
    if (id == null || who == null) return null;
    if (id.startsWith("raw:/")) return id.substring(4);
    if (id.startsWith("/")) return id;
    if (who.equals("com.android.externalstorage.documents")) {
      int i = id.indexOf(':');
      if (i < 0) return null;
      String vol = id.substring(0, i), rest = id.substring(i + 1), root = Environment.getExternalStorageDirectory().getPath();
      String base = vol.equals("primary") ? root : vol.equals("home") ? root + "/Documents" : "/storage/" + vol;
      return rest.isEmpty() ? base : base + "/" + rest;
    }
    if (who.equals("com.android.providers.downloads.documents") && id.equals("downloads")) return Environment.getExternalStorageDirectory().getPath() + "/Download";
    return null;
  }

  /** The path of a file another app hands over, if there is one that can be read. */
  static String file(Context c, Uri u) {
    if ("file".equals(u.getScheme())) return u.getPath();
    if (!"content".equals(u.getScheme())) return null;
    String p = null;
    try { if (DocumentsContract.isDocumentUri(c, u)) p = path(u.getAuthority(), DocumentsContract.getDocumentId(u)); } catch (Exception e) { /* Then it has no path. */ }
    if (p == null) p = ask(c, u, "_data");
    return p != null && new File(p).canRead() ? p : null;
  }

  private static String ask(Context c, Uri u, String column) {
    try (Cursor q = c.getContentResolver().query(u, new String[] {column}, null, null, null)) {
      if (q != null && q.moveToFirst()) { int i = q.getColumnIndex(column); return i < 0 ? null : q.getString(i); }
    } catch (Exception e) { /* Not every app answers this. */ }
    return null;
  }

  /** The name a file has where it comes from, without anything that could lead out of a folder. */
  static String name(Context c, Uri u) {
    String n = "file".equals(u.getScheme()) ? u.getLastPathSegment() : ask(c, u, OpenableColumns.DISPLAY_NAME);
    if (n == null || n.isEmpty()) n = u.getLastPathSegment();
    n = n == null ? "File" : n.replaceAll("[\\\\/:*?\"<>|\\x00-\\x1F]", " ").trim();
    while (n.startsWith(".")) n = n.substring(1);
    if (n.isEmpty()) n = "File";
    if (n.lastIndexOf('.') <= 0) { String t = c.getContentResolver().getType(u), x = t == null ? null : MimeTypeMap.getSingleton().getExtensionFromMimeType(t); if (x != null) n += "." + x; }
    return n.length() > 120 ? n.substring(n.length() - 120) : n;
  }

  /** A copy of what another app hands over, for a moment. */
  static File copy(Context c, Uri u) throws IOException {
    File dir = new File(c.getCacheDir(), "in/" + System.nanoTime());
    if (!dir.mkdirs() && !dir.isDirectory()) throw new IOException("no room");
    File f = new File(dir, name(c, u));
    try (InputStream i = open(c, u); OutputStream o = new FileOutputStream(f)) { pipe(i, o); }
    return f;
  }

  static InputStream open(Context c, Uri u) throws IOException {
    ContentResolver r = c.getContentResolver();
    InputStream i = r.openInputStream(u);
    if (i == null) throw new IOException("nothing there");
    return i;
  }

  static byte[] all(InputStream i, int most) throws IOException {
    ByteArrayOutputStream o = new ByteArrayOutputStream();
    byte[] b = new byte[65536];
    int n;
    while ((n = i.read(b)) >= 0) { o.write(b, 0, n); if (o.size() > most) throw new IOException("too large"); }
    return o.toByteArray();
  }

  static void pipe(InputStream i, OutputStream o) throws IOException { byte[] b = new byte[65536]; int n; while ((n = i.read(b)) >= 0) o.write(b, 0, n); }

  static void clear(File f) { File[] v = f.listFiles(); if (v != null) for (File x : v) clear(x); f.delete(); }

  static String type(String path) {
    int i = path.lastIndexOf('.');
    String x = i < 0 ? "" : path.substring(i + 1).toLowerCase(Locale.ROOT);
    if (x.equals("md")) return "text/markdown";
    if (x.equals("canvas") || x.equals("json")) return "application/json";
    String t = MimeTypeMap.getSingleton().getMimeTypeFromExtension(x);
    return t == null ? "application/octet-stream" : t;
  }
}
