package app.atrium;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

/**
 * Lends single files to other apps. Nobody can ask for one by himself: an app may read only the file
 * it was given, and only because Atrium gave it.
 */
public final class Files extends ContentProvider {
  static Uri of(String path) { return new Uri.Builder().scheme("content").authority("app.atrium.files").path(path).build(); }

  private File file(Uri u) throws FileNotFoundException {
    try {
      File f = new File(u.getPath()).getCanonicalFile();
      Context c = getContext();
      // The settings and the keys of the app are nobody's business; a new version and the log may be read.
      String home = c == null ? "" : Life.home(c).getCanonicalPath();
      if (c == null || f.getPath().startsWith(c.getDataDir().getCanonicalPath() + "/") && !f.getPath().startsWith(c.getCacheDir().getCanonicalPath() + "/") && !f.getPath().startsWith(home + "/update/") && !f.getPath().equals(home + "/log.txt") || !f.isFile()) throw new FileNotFoundException(u.toString());
      return f;
    } catch (IOException e) { throw new FileNotFoundException(u.toString()); }
  }

  @Override public boolean onCreate() { return true; }

  @Override public ParcelFileDescriptor openFile(Uri u, String mode) throws FileNotFoundException { return ParcelFileDescriptor.open(file(u), mode.contains("w") ? ParcelFileDescriptor.parseMode(mode) : ParcelFileDescriptor.MODE_READ_ONLY); }

  @Override public String getType(Uri u) { return Place.type(String.valueOf(u.getPath())); }

  @Override public Cursor query(Uri u, String[] want, String s, String[] a, String o) {
    String[] all = want != null ? want : new String[] {OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
    MatrixCursor c = new MatrixCursor(all, 1);
    try {
      File f = file(u);
      MatrixCursor.RowBuilder r = c.newRow();
      for (String k : all) r.add(OpenableColumns.DISPLAY_NAME.equals(k) ? f.getName() : OpenableColumns.SIZE.equals(k) ? Long.valueOf(f.length()) : null);
    } catch (FileNotFoundException e) { /* An empty answer. */ }
    return c;
  }

  @Override public Uri insert(Uri u, ContentValues v) { return null; }

  @Override public int delete(Uri u, String s, String[] a) { return 0; }

  @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
