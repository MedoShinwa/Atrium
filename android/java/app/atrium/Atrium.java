package app.atrium;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;
import android.print.PrintAttributes;
import android.print.PrintManager;
import android.provider.DocumentsContract;
import android.provider.Settings;
import android.view.Display;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

/** The window of the app, and everything only the system can do for it. */
public final class Atrium extends Activity implements Life.Face {
  private static final int FOLDER = 1, FILE = 2, SAVE = 3, LOAD = 4, ALLOW = 5, MIC = 6, STORE = 7;

  Life life;
  private Page page;
  private Safe safe;
  private Ear ear;
  /** What to do once the app may use folders, and what if it may not. */
  private Runnable then;
  private String choosing = "";
  private String saving = "";
  private boolean show, dark = true, away, typing;
  private float fastest = 60f;

  void tell(Mail m) { life.tell(m); }

  private void say(String t, boolean bad) { tell(new Mail().u8(Core.SAY).text(t).u8(bad ? 1 : 0)); }

  // ── Coming and going ──────────────────────────────────────────────────────────────────────

  @Override protected void onCreate(Bundle old) {
    super.onCreate(old);
    String fell = Life.alive() ? "" : report();
    watch();
    safe = new Safe(this);
    Mail first = null;
    if (!Life.alive()) { first = new Mail(); safe.all(first); Place.clear(new File(getCacheDir(), "in")); }
    life = Life.of(this, first);
    life.face = this;
    ear = new Ear(life);
    Window w = getWindow();
    if (Build.VERSION.SDK_INT >= 30) w.setDecorFitsSystemWindows(false);
    w.setStatusBarColor(Color.TRANSPARENT);
    w.setNavigationBarColor(Color.TRANSPARENT);
    if (Build.VERSION.SDK_INT >= 29) { w.setNavigationBarContrastEnforced(false); w.setStatusBarContrastEnforced(false); }
    WindowManager.LayoutParams p = w.getAttributes();
    p.layoutInDisplayCutoutMode = Build.VERSION.SDK_INT >= 30 ? WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS : WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
    p.preferredDisplayModeId = swift();
    w.setAttributes(p);
    page = new Page(this);
    setContentView(page);
    page.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { @Override public WindowInsets onApplyWindowInsets(View v, WindowInsets i) { edges(i); return i; } });
    page.requestFocus();
    bars();
    if (!fell.isEmpty()) told(fell);
    if (old == null) opened(getIntent());
  }

  @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); setIntent(i); opened(i); }

  @Override protected void onStart() { super.onStart(); if (away) { away = false; tell(new Mail().u8(Core.LOOK)); } }

  @Override public void onWindowFocusChanged(boolean on) { super.onWindowFocusChanged(on); if (on) bars(); }

  @Override protected void onResume() { super.onResume(); tell(new Mail().u8(Core.ZONE).i32(Life.zone()).u8(Core.ACTIVE).u8(1)); if (then != null && Place.free(this)) { Runnable r = then; then = null; r.run(); } }

  /** From here on the system may end the app at any time, so everything typed is written first. */
  @Override protected void onPause() { super.onPause(); life.settle(new Mail().u8(Core.SAVE).u8(Core.ACTIVE).u8(0)); }

  @Override protected void onStop() { super.onStop(); away = true; ear.close(); }

  @Override protected void onDestroy() { if (life.face == this) life.face = null; super.onDestroy(); }

  @Override public void onTrimMemory(int level) { super.onTrimMemory(level); if (level >= TRIM_MEMORY_UI_HIDDEN || level == TRIM_MEMORY_RUNNING_CRITICAL) tell(new Mail().u8(Core.LOW)); }

  @Override public void onConfigurationChanged(Configuration c) { super.onConfigurationChanged(c); page.scale(getResources().getDisplayMetrics().density); bars(); }

  @SuppressWarnings("deprecation")
  @Override public void onBackPressed() { tell(new Mail().u8(Core.BACK)); }

  @Override public void leave() { moveTaskToBack(true); }

  @Override public boolean onKeyShortcut(int code, KeyEvent e) { return page.onKeyDown(code, e) || super.onKeyShortcut(code, e); }

  private static boolean watched;

  /** If this half of the app ever fails, the notes are written first, and what went wrong is told at the next start. */
  private void watch() {
    if (watched) return;
    watched = true;
    final File f = new File(Life.home(this), "running.txt");
    final Thread.UncaughtExceptionHandler next = Thread.getDefaultUncaughtExceptionHandler();
    Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
      @Override public void uncaughtException(Thread t, Throwable e) {
        try (PrintWriter w = new PrintWriter(new FileOutputStream(f, true))) { w.println("In the thread " + t.getName() + ", Android " + Build.VERSION.RELEASE + ", " + Build.MANUFACTURER + " " + Build.MODEL); e.printStackTrace(w); } catch (Throwable x) { /* Nothing more can be done. */ }
        try { Life.rescue(t); } catch (Throwable x) { /* Nothing more can be done. */ }
        if (next != null) next.uncaughtException(t, e); else Runtime.getRuntime().exit(2);
      }
    });
  }

  /** What the last run left behind if it ended by itself. */
  private String report() {
    File f = new File(Life.home(this), "running.txt");
    if (f.length() == 0) return "";
    try (InputStream i = new FileInputStream(f)) { return new String(Place.all(i, 1 << 20), "UTF-8"); } catch (IOException e) { return ""; }
  }

  private void told(final String what) {
    new AlertDialog.Builder(this).setTitle("Atrium stopped by itself last time").setMessage("Your notes are safe. What happened was written down; it helps to repair it.")
        .setPositiveButton("OK", null).setNeutralButton("Copy the report", new DialogInterface.OnClickListener() { @Override public void onClick(DialogInterface d, int i) { copy(what); } }).show();
  }

  /** Whose work is in the app. */
  private void papers() throws IOException {
    TextView t = new TextView(this);
    int q = (int) (20 * getResources().getDisplayMetrics().density);
    t.setPadding(q, q / 2, q, 0);
    t.setTextSize(12);
    t.setTextIsSelectable(true);
    try (InputStream i = getAssets().open("licences.md")) { t.setText(new String(Place.all(i, 1 << 20), "UTF-8")); }
    ScrollView s = new ScrollView(this);
    s.addView(t);
    new AlertDialog.Builder(this).setTitle("Licences").setView(s).setPositiveButton("OK", null).show();
  }

  @Override public void fell() {
    // Straight on with a new start, unless it falls right at the beginning: then it would never end.
    if (System.currentTimeMillis() - life.born > 8000) startActivity(Intent.makeRestartActivityTask(getComponentName())); else finishAndRemoveTask();
    Runtime.getRuntime().exit(2);
  }

  // ── The edges of the screen ───────────────────────────────────────────────────────────────

  @SuppressWarnings("deprecation")
  private void edges(WindowInsets i) {
    if (Build.VERSION.SDK_INT >= 30) {
      Insets b = i.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()), k = i.getInsets(WindowInsets.Type.ime());
      typing = k.bottom > b.bottom;
      page.insets(b.left, b.top, b.right, Math.max(b.bottom, k.bottom));
      return;
    }
    // Older ones only tell of all that is taken at the bottom; no bar is as high as a keyboard.
    typing = i.getSystemWindowInsetBottom() > 140 * getResources().getDisplayMetrics().density;
    page.insets(i.getSystemWindowInsetLeft(), i.getSystemWindowInsetTop(), i.getSystemWindowInsetRight(), i.getSystemWindowInsetBottom());
  }

  /** The number of the mode with the most pictures a second at the size the screen has now. */
  private int swift() {
    Display d = getWindowManager().getDefaultDisplay();
    Display.Mode now = d.getMode(), best = now;
    for (Display.Mode m : d.getSupportedModes()) if (m.getPhysicalWidth() == now.getPhysicalWidth() && m.getPhysicalHeight() == now.getPhysicalHeight() && m.getRefreshRate() > best.getRefreshRate() + 0.5f) best = m;
    fastest = best.getRefreshRate();
    return best.getModeId();
  }

  @Override public void moving(boolean on) { page.moving(on, fastest); }

  @Override public void bars(boolean dark, int color) { this.dark = dark; getWindow().getDecorView().setBackgroundColor(color | 0xFF000000); bars(); }

  @SuppressWarnings("deprecation")
  private void bars() {
    if (Build.VERSION.SDK_INT >= 30) {
      WindowInsetsController c = getWindow().getInsetsController();
      if (c == null) return;
      int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
      c.setSystemBarsAppearance(dark ? 0 : light, light);
      c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
      if (show) c.hide(WindowInsets.Type.systemBars()); else c.show(WindowInsets.Type.systemBars());
      return;
    }
    int f = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
    if (!dark) f |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
    if (show) f |= View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
    getWindow().getDecorView().setSystemUiVisibility(f);
  }

  /** Gives the whole screen to a presentation, which keeps it awake, or takes it back. */
  private void whole(boolean on, boolean slides) {
    show = on;
    if (on && slides) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    setRequestedOrientation(on && slides && getResources().getConfiguration().smallestScreenWidthDp < 600 ? ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE : ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
    bars();
  }

  @Override public void held(int said, int kind, String text, int a, int b) { page.held(said, kind, text, a, b); }

  // ── What the app asks for ─────────────────────────────────────────────────────────────────

  @Override public void ask(String what, final String[] v) {
    final String x = v.length > 0 ? v[0] : "";
    try {
      switch (what) {
        case "copy": copy(x); break;
        case "paste": paste(x.equals("text")); break;
        case "keyboard": final boolean flip = x.equals("flip"); page.post(new Runnable() { @Override public void run() { page.board(!flip || !typing); } }); break;
        case "window":
          if (x.equals("show")) whole(true, true); else if (x.equals("full")) whole(true, false); else if (x.equals("close")) finish(); else whole(false, false);
          break;
        case "pick": pick(x); break;
        case "files": need("Your notes are in a folder that Atrium may not open yet.", new Runnable() { @Override public void run() { tell(new Mail().u8(Core.OPEN).text(x)); } }, null); break;
        case "attach": choose(FILE, "*/*"); break;
        case "chat-file": choose(FILE, "*/*"); break;
        case "prefs-in": choose(LOAD, "*/*"); break;
        case "prefs-out": saving = x; startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json").putExtra(Intent.EXTRA_TITLE, "Atrium settings.json"), SAVE); break;
        case "licences": papers(); break;
        case "url": if (x.startsWith("http://") || x.startsWith("https://") || x.startsWith("mailto:") || x.startsWith("obsidian:")) startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(x)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); break;
        case "outside": lend(Intent.ACTION_VIEW, x); break;
        // Android asks whether Atrium may be replaced, and the first time whether Atrium may ask that.
        case "update": startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(Files.of(x), "application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)); break;
        case "share": lend(Intent.ACTION_SEND, x); break;
        case "clipfile": ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newUri(getContentResolver(), new File(x).getName(), Files.of(x))); break;
        case "show": reveal(x); break;
        case "secret": if (!safe.put(x, v.length > 1 ? v[1] : "")) say("The key works now, but Android couldn't store it. It is asked for again after the next start.", true); break;
        case "new-key": { String k = chance(); safe.put(x, k); tell(new Mail().u8(Core.SECRET).text(x).text(k)); break; }
        case "homes": { List<String> h = Net.homes(); Mail m = new Mail().u8(Core.HOMES).i32(h.size()); for (String a : h) m.text(a); tell(m); break; }
        case "mic":
          if (!x.equals("on")) ear.close(); else if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) ear.open(); else requestPermissions(new String[] {Manifest.permission.RECORD_AUDIO}, MIC);
          break;
        case "sound": ear.beat(); break;
        case "print": { String n = new File(x).getName(); int i = n.lastIndexOf('.'); if (i > 0) n = n.substring(0, i); ((PrintManager) getSystemService(PRINT_SERVICE)).print("Atrium: " + n, new Press(life, x, n), new PrintAttributes.Builder().build()); break; }
        default: break;
      }
    } catch (ActivityNotFoundException e) { say(what.equals("url") ? "There is no app that opens this address." : "There is no app on this device for that.", true);
    } catch (Exception e) { say("Android refused that: " + e.getMessage(), true); }
  }

  private String chance() {
    String all = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
    SecureRandom r = new SecureRandom();
    StringBuilder b = new StringBuilder();
    for (int i = 0; i < 28; i++) b.append(all.charAt(r.nextInt(all.length())));
    return b.toString();
  }

  // ── Copying ───────────────────────────────────────────────────────────────────────────────

  private void copy(String t) { ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Atrium", t)); }

  void paste() { paste(false); }

  /** Into a line of text go only words; elsewhere pictures and files can be pasted as well. */
  private void paste(boolean words) {
    ClipData d = ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).getPrimaryClip();
    if (d == null || d.getItemCount() == 0) { if (words) say("There is no text on the clipboard to paste.", true); return; }
    ClipData.Item i = d.getItemAt(0);
    if (words) {
      CharSequence t = i.getText() != null ? i.getText() : i.getUri() == null ? i.coerceToText(this) : null;
      if (t == null || t.toString().trim().isEmpty()) say("There is no text on the clipboard to paste.", true); else tell(new Mail().u8(Core.PASTE).text(t.toString()));
      return;
    }
    if (i.getUri() != null && i.getText() == null) {
      String t = getContentResolver().getType(i.getUri());
      if (t != null && t.startsWith("image/") && picture(i.getUri())) return;
      if (t != null && !t.startsWith("text/")) { bring(i.getUri(), Core.FILE); return; }
    }
    CharSequence t = i.coerceToText(this);
    if (t != null && t.length() > 0) tell(new Mail().u8(Core.PASTE).text(t.toString()));
  }

  /** A picture from the clipboard or the keyboard. */
  boolean picture(final Uri u) {
    new Thread("picture") {
      @Override public void run() {
        try (InputStream i = Place.open(Atrium.this, u)) { byte[] b = Place.all(i, 60000000); tell(new Mail().u8(Core.PICTURE).text(Place.name(Atrium.this, u)).bytes(b)); } catch (Exception e) { say("That picture couldn't be read.", true); }
      }
    }.start();
    return true;
  }

  // ── Files of others ───────────────────────────────────────────────────────────────────────

  private void choose(int code, String type) { startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(type), code); }

  /** Takes a copy of a file into the vault: `how` says whether it is put into the open note or opened. */
  private void bring(final Uri u, final int how) {
    new Thread("bring") {
      @Override public void run() { try { tell(new Mail().u8(how).text(Place.copy(Atrium.this, u).getPath())); } catch (Exception e) { say("That file couldn't be read.", true); } }
    }.start();
  }

  /** What another app sends here: words become words, files are opened where they are or brought in. */
  private void opened(Intent i) {
    if (i == null || i.getAction() == null || (i.getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0) return;
    if (Intent.ACTION_VIEW.equals(i.getAction()) && i.getData() != null) {
      final Uri u = i.getData();
      final String p = Place.file(this, u);
      if (p != null && Place.free(this)) tell(new Mail().u8(Core.OPEN).text(p)); else bring(u, Core.GIVEN);
    } else if (Intent.ACTION_SEND.equals(i.getAction())) {
      Parcelable f = i.getParcelableExtra(Intent.EXTRA_STREAM);
      String t = i.getStringExtra(Intent.EXTRA_TEXT);
      if (f instanceof Uri) bring((Uri) f, Core.GIVEN); else if (t != null) note(i.getStringExtra(Intent.EXTRA_SUBJECT), t);
    } else if (Intent.ACTION_SEND_MULTIPLE.equals(i.getAction())) {
      ArrayList<Parcelable> v = i.getParcelableArrayListExtra(Intent.EXTRA_STREAM);
      if (v != null) for (Parcelable f : v) if (f instanceof Uri) bring((Uri) f, Core.GIVEN);
    }
  }

  /** Words that were shared become a note of their own. */
  private void note(String title, String t) {
    try {
      File d = new File(getCacheDir(), "in/" + System.nanoTime());
      if (!d.mkdirs()) throw new IOException();
      String n = (title == null || title.trim().isEmpty() ? "Shared" : title).replaceAll("[\\\\/:*?\"<>|#^\\[\\]\\x00-\\x1F]", " ").trim();
      File f = new File(d, (n.isEmpty() ? "Shared" : n.length() > 80 ? n.substring(0, 80).trim() : n) + ".md");
      try (OutputStream o = new java.io.FileOutputStream(f)) { o.write(Mail.utf8(t)); }
      tell(new Mail().u8(Core.GIVEN).text(f.getPath()));
    } catch (IOException e) { say("That couldn't be taken in.", true); }
  }

  private void lend(String how, String path) {
    Uri u = Files.of(path);
    Intent i = new Intent(how);
    if (how.equals(Intent.ACTION_SEND)) i.setType(Place.type(path)).putExtra(Intent.EXTRA_STREAM, u); else i.setDataAndType(u, Place.type(path));
    i.setClipData(ClipData.newRawUri("", u));
    i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
    startActivity(Intent.createChooser(i, new File(path).getName()));
  }

  /** Shows the folder in the app for files that Android has. */
  private void reveal(String path) {
    File f = new File(path);
    String dir = f.isDirectory() ? path : f.getParent(), root = android.os.Environment.getExternalStorageDirectory().getPath();
    if (dir != null && dir.startsWith(root)) {
      String id = "primary:" + (dir.length() > root.length() ? dir.substring(root.length() + 1) : "");
      Intent i = new Intent(Intent.ACTION_VIEW).setDataAndType(DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", id), DocumentsContract.Document.MIME_TYPE_DIR);
      try { startActivity(i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)); return; } catch (Exception e) { /* Not every phone has one that takes this. */ }
    }
    copy(path);
    say("No app here shows folders. The path is copied: " + path, false);
  }

  // ── Folders ───────────────────────────────────────────────────────────────────────────────

  private void pick(final String how) {
    if (how.equals("sample")) { tell(new Mail().u8(Core.FOLDER).text(new File(Life.docs(this), "Atrium sample").getPath()).text("sample")); return; }
    final Runnable own = new Runnable() { @Override public void run() { File f = new File(Life.docs(Atrium.this), "Notes"); if (f.isDirectory() || f.mkdirs()) tell(new Mail().u8(Core.FOLDER).text(f.getPath()).text("open")); } };
    need(how.equals("new") ? "Your notes should be in a folder that other apps can see too, so that you can copy and sync them." : "To open a folder with notes, Atrium has to be allowed to use files on this device.", new Runnable() {
      @Override public void run() {
        choosing = how;
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        i.putExtra(DocumentsContract.EXTRA_INITIAL_URI, DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", "primary:Documents"));
        try { startActivityForResult(i, FOLDER); } catch (ActivityNotFoundException e) { say("This device has no way to choose a folder.", true); }
      }
    }, how.equals("new") ? own : null);
  }

  /** Does `r` when the app may use folders, and asks for it first if it may not. */
  private void need(String why, final Runnable r, final Runnable otherwise) {
    if (Place.free(this)) { r.run(); return; }
    AlertDialog.Builder b = new AlertDialog.Builder(this).setTitle("Access to your files").setMessage(why + (Build.VERSION.SDK_INT >= 30 ? "\n\nAndroid shows a page with a switch. Turn it on for Atrium and come back. Nothing is uploaded." : ""))
        .setPositiveButton("Continue", new DialogInterface.OnClickListener() { @Override public void onClick(DialogInterface d, int i) { then = r; allow(); } }).setNegativeButton("Not now", null);
    if (otherwise != null) b.setNeutralButton("Use a private folder", new DialogInterface.OnClickListener() { @Override public void onClick(DialogInterface d, int i) { otherwise.run(); } });
    b.show();
  }

  private void allow() {
    if (Build.VERSION.SDK_INT < 30) { requestPermissions(new String[] {Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE}, STORE); return; }
    try { startActivityForResult(new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:" + getPackageName())), ALLOW); } catch (ActivityNotFoundException e) { startActivityForResult(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION), ALLOW); }
  }

  @Override public void onRequestPermissionsResult(int code, String[] p, int[] r) {
    boolean ok = r.length > 0 && r[0] == PackageManager.PERMISSION_GRANTED;
    if (code == MIC) { if (ok) ear.open(); else tell(new Mail().u8(Core.SOUND).bytes(new byte[0]).text("The microphone is not allowed. Allow it in Android: Settings, Apps, Atrium, Permissions.")); }
    if (code == STORE) { Runnable q = then; then = null; if (ok && q != null) q.run(); else if (!ok) say("Without access to files only a private folder can be used.", true); }
  }

  @Override protected void onActivityResult(int code, int result, Intent d) {
    final Uri u = result == RESULT_OK && d != null ? d.getData() : null;
    switch (code) {
      case FOLDER: {
        if (u == null) return;
        String p = Place.folder(u);
        if (p == null) say("That folder isn't on this device, or Android doesn't say where it is. Choose one in its own storage or on its memory card.", true); else tell(new Mail().u8(Core.FOLDER).text(p).text(choosing));
        break;
      }
      case FILE: if (u != null) bring(u, Core.FILE); break;
      case LOAD: if (u != null) try (InputStream i = Place.open(this, u)) { tell(new Mail().u8(Core.LOAD).bytes(Place.all(i, 1 << 20))); } catch (Exception e) { say("That file couldn't be read.", true); } break;
      case SAVE: if (u != null) try (OutputStream o = getContentResolver().openOutputStream(u, "wt")) { if (o == null) throw new IOException(); o.write(Mail.utf8(saving)); say("The settings are saved.", false); } catch (Exception e) { say("The settings couldn't be saved there.", true); } break;
      case ALLOW: if (!Place.free(this)) { then = null; say("Without access to files only a private folder can be used.", true); } break;
      default: super.onActivityResult(code, result, d);
    }
  }
}
