package app.atrium;

import android.content.Context;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.text.Selection;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.view.InputDevice;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputContentInfo;
import android.view.inputmethod.InputMethodManager;

/** The glass: fingers, pens, mice and keys go down to the app, and its pictures come up. */
final class Page extends SurfaceView implements SurfaceHolder.Callback {
  private final Atrium home;
  private int w, h;
  private int[] in = new int[4];
  private float k;
  private int accent;

  Page(Atrium c) {
    super(c);
    home = c;
    k = c.getResources().getDisplayMetrics().density;
    getHolder().setFormat(PixelFormat.RGBA_8888);
    getHolder().addCallback(this);
    setFocusable(true);
    setFocusableInTouchMode(true);
    setDefaultFocusHighlightEnabled(false);
  }

  private void tell(Mail m) { home.tell(m); }

  // ── The window ────────────────────────────────────────────────────────────────────────────

  @Override public void surfaceCreated(SurfaceHolder s) { /* What counts comes right after, with the size. */ }

  @Override public void surfaceChanged(SurfaceHolder s, int format, int w, int h) { this.w = w; this.h = h; size(); home.life.window(s.getSurface()); }

  @Override public void surfaceDestroyed(SurfaceHolder s) { home.life.window(null); }

  /** What bars, camera and keyboard take away: left, top, right, bottom. */
  void insets(int l, int t, int r, int b) {
    if (in[0] == l && in[1] == t && in[2] == r && in[3] == b) return;
    in = new int[] {l, t, r, b};
    size();
  }

  void scale(float to) { if (k != to) { k = to; size(); } }

  private void size() { if (w > 0 && h > 0) tell(new Mail().u8(Core.SIZE).i32(w).i32(h).f32(k).i32(in[0]).i32(in[1]).i32(in[2]).i32(in[3])); }

  /** A screen that can change its speed is asked for all of it while something moves. */
  void moving(boolean on, float fastest) {
    if (Build.VERSION.SDK_INT < 30) return;
    Surface s = getHolder().getSurface();
    if (s != null && s.isValid()) try { s.setFrameRate(on ? fastest : 0f, Surface.FRAME_RATE_COMPATIBILITY_DEFAULT); } catch (IllegalStateException e) { /* The window has just gone. */ }
  }

  // ── Fingers, pens and mice ────────────────────────────────────────────────────────────────

  private static boolean points(MotionEvent e, int i) { int t = e.getToolType(i); return t == MotionEvent.TOOL_TYPE_MOUSE || t == MotionEvent.TOOL_TYPE_STYLUS || t == MotionEvent.TOOL_TYPE_ERASER; }

  private static int mods(int meta) { return ((meta & (KeyEvent.META_CTRL_ON | KeyEvent.META_META_ON)) != 0 ? Core.CTRL : 0) | ((meta & KeyEvent.META_SHIFT_ON) != 0 ? Core.SHIFT : 0) | ((meta & KeyEvent.META_ALT_ON) != 0 ? Core.ALT : 0); }

  private void finger(MotionEvent e, int i, int what) { tell(new Mail().u8(Core.TOUCH).i32(e.getPointerId(i)).u8(what).f32(e.getX(i)).f32(e.getY(i)).f64(Life.date(e.getEventTime()))); }

  private void mouse(MotionEvent e, int i, int what, int btn) { tell(new Mail().u8(Core.MOUSE).u8(what).u8(btn).f32(e.getX(i)).f32(e.getY(i)).u8(mods(e.getMetaState())).f64(Life.date(e.getEventTime()))); }

  private static int button(MotionEvent e) {
    int b = e.getButtonState();
    if ((b & (MotionEvent.BUTTON_SECONDARY | MotionEvent.BUTTON_STYLUS_PRIMARY)) != 0) return 2;
    return (b & MotionEvent.BUTTON_TERTIARY) != 0 ? 1 : 0;
  }

  @Override public boolean onTouchEvent(MotionEvent e) {
    int i = e.getActionIndex(), act = e.getActionMasked();
    boolean lost = Build.VERSION.SDK_INT >= 33 && (e.getFlags() & MotionEvent.FLAG_CANCELED) != 0;
    if (act == MotionEvent.ACTION_DOWN) { if (!isFocused()) requestFocus(); requestUnbufferedDispatch(e); }
    switch (act) {
      case MotionEvent.ACTION_DOWN: case MotionEvent.ACTION_POINTER_DOWN: if (points(e, i)) mouse(e, i, 1, button(e)); else finger(e, i, 0); break;
      case MotionEvent.ACTION_UP: case MotionEvent.ACTION_POINTER_UP: if (points(e, i)) mouse(e, i, lost ? 4 : 2, 0); else finger(e, i, lost ? 3 : 2); break;
      case MotionEvent.ACTION_CANCEL: for (int q = 0; q < e.getPointerCount(); q++) if (points(e, q)) mouse(e, q, 4, 0); else finger(e, q, 3); break;
      case MotionEvent.ACTION_MOVE: {
        Mail m = new Mail();
        for (int q = 0; q < e.getPointerCount(); q++)
          if (points(e, q)) m.u8(Core.MOUSE).u8(0).u8(0).f32(e.getX(q)).f32(e.getY(q)).u8(mods(e.getMetaState())).f64(Life.date(e.getEventTime()));
          else m.u8(Core.TOUCH).i32(e.getPointerId(q)).u8(1).f32(e.getX(q)).f32(e.getY(q)).f64(Life.date(e.getEventTime()));
        tell(m);
        break;
      }
      default: return super.onTouchEvent(e);
    }
    return true;
  }

  @Override public boolean onHoverEvent(MotionEvent e) {
    if (e.getActionMasked() == MotionEvent.ACTION_HOVER_EXIT) mouse(e, 0, 3, 0); else mouse(e, 0, 0, 0);
    return true;
  }

  @Override public boolean onGenericMotionEvent(MotionEvent e) {
    if (e.getActionMasked() != MotionEvent.ACTION_SCROLL) return super.onGenericMotionEvent(e);
    float y = e.getAxisValue(MotionEvent.AXIS_VSCROLL), x = e.getAxisValue(MotionEvent.AXIS_HSCROLL);
    int q = mods(e.getMetaState());
    // Touchpads take steps that are no whole notches.
    if (y != Math.rint(y) || x != Math.rint(x) || (e.getSource() & InputDevice.SOURCE_TOUCHPAD) == InputDevice.SOURCE_TOUCHPAD) q |= Core.FINE;
    if ((q & Core.SHIFT) != 0 && x == 0) { x = -y; y = 0; q &= ~Core.SHIFT; }
    tell(new Mail().u8(Core.WHEEL).f32(e.getX()).f32(e.getY()).f32(x * 108f).f32(-y * 108f).u8(q).f64(Life.date(e.getEventTime())));
    return true;
  }

  // ── Keys ──────────────────────────────────────────────────────────────────────────────────

  void key(String name, int mods) { tell(new Mail().u8(Core.KEY).text(name).u8(mods)); }

  private static String name(int c) {
    if (c >= KeyEvent.KEYCODE_A && c <= KeyEvent.KEYCODE_Z) return String.valueOf((char) ('A' + c - KeyEvent.KEYCODE_A));
    if (c >= KeyEvent.KEYCODE_0 && c <= KeyEvent.KEYCODE_9) return String.valueOf((char) ('0' + c - KeyEvent.KEYCODE_0));
    if (c >= KeyEvent.KEYCODE_F1 && c <= KeyEvent.KEYCODE_F12) return "F" + (1 + c - KeyEvent.KEYCODE_F1);
    switch (c) {
      case KeyEvent.KEYCODE_DEL: return "Backspace";
      case KeyEvent.KEYCODE_FORWARD_DEL: return "Delete";
      case KeyEvent.KEYCODE_TAB: return "Tab";
      case KeyEvent.KEYCODE_ENTER: case KeyEvent.KEYCODE_NUMPAD_ENTER: case KeyEvent.KEYCODE_DPAD_CENTER: return "Enter";
      case KeyEvent.KEYCODE_ESCAPE: return "Escape";
      case KeyEvent.KEYCODE_PAGE_UP: return "PageUp";
      case KeyEvent.KEYCODE_PAGE_DOWN: return "PageDown";
      case KeyEvent.KEYCODE_MOVE_HOME: return "Home";
      case KeyEvent.KEYCODE_MOVE_END: return "End";
      case KeyEvent.KEYCODE_DPAD_LEFT: return "ArrowLeft";
      case KeyEvent.KEYCODE_DPAD_RIGHT: return "ArrowRight";
      case KeyEvent.KEYCODE_DPAD_UP: return "ArrowUp";
      case KeyEvent.KEYCODE_DPAD_DOWN: return "ArrowDown";
      case KeyEvent.KEYCODE_SEMICOLON: return ";";
      case KeyEvent.KEYCODE_EQUALS: return "=";
      case KeyEvent.KEYCODE_COMMA: return ",";
      case KeyEvent.KEYCODE_MINUS: return "-";
      case KeyEvent.KEYCODE_PERIOD: return ".";
      case KeyEvent.KEYCODE_SLASH: return "/";
      case KeyEvent.KEYCODE_GRAVE: return "`";
      case KeyEvent.KEYCODE_LEFT_BRACKET: return "[";
      case KeyEvent.KEYCODE_BACKSLASH: return "\\";
      case KeyEvent.KEYCODE_RIGHT_BRACKET: return "]";
      case KeyEvent.KEYCODE_APOSTROPHE: return "'";
      default: return "";
    }
  }

  @Override public boolean onKeyDown(int code, KeyEvent e) {
    int q = mods(e.getMetaState());
    String n = name(code);
    int c = e.getUnicodeChar(e.getMetaState() & ~(KeyEvent.META_CTRL_MASK | KeyEvent.META_META_MASK));
    // The right Alt key of many keyboards writes letters; it is no shortcut.
    boolean third = (e.getMetaState() & KeyEvent.META_ALT_RIGHT_ON) != 0 && c != 0;
    if (n.length() > 1 || ((q & (Core.CTRL | Core.ALT)) != 0 && !third && !n.isEmpty())) { key(n, q); return true; }
    if ((c & KeyCharacterMap.COMBINING_ACCENT) != 0) { accent = c & KeyCharacterMap.COMBINING_ACCENT_MASK; return true; }
    if (c == 0) return super.onKeyDown(code, e);
    if (accent != 0) { int d = KeyEvent.getDeadChar(accent, c); accent = 0; if (d != 0) c = d; }
    if (c < 32) return super.onKeyDown(code, e);
    tell(new Mail().u8(Core.TEXT).text(new String(Character.toChars(c))));
    return true;
  }

  @SuppressWarnings("deprecation")
  @Override public boolean onKeyMultiple(int code, int n, KeyEvent e) {
    if (code != KeyEvent.KEYCODE_UNKNOWN || e.getCharacters() == null) return super.onKeyMultiple(code, n, e);
    tell(new Mail().u8(Core.TEXT).text(e.getCharacters()));
    return true;
  }

  // ── The keyboard on the glass ─────────────────────────────────────────────────────────────
  //
  // It works on a copy of the text around the caret. After each of its changes, what is different
  // is told to the app; when the app has changed the text itself, a new copy comes back. A copy that
  // was made before the last change was heard is of no use and is left aside.

  private final SpannableStringBuilder ink = new SpannableStringBuilder();
  private int kind;
  private int said;
  private String was = "";
  private int a0, b0;

  private InputMethodManager board() { return (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE); }

  /** It should come up as soon as there is something to write in. */
  private boolean wish;

  /** Shows or hides it. */
  void board(boolean on) {
    InputMethodManager m = board();
    wish = on && kind == 0;
    if (on && kind != 0) { if (!isFocused()) requestFocus(); m.showSoftInput(this, 0); } else if (!on) m.hideSoftInputFromWindow(getWindowToken(), 0);
  }

  /** The text around the caret as the app has it now. */
  void held(int heard, int kind, String text, int a, int b) {
    if (heard != said) return;
    InputMethodManager m = board();
    a = Math.max(0, Math.min(a, text.length()));
    b = Math.max(0, Math.min(b, text.length()));
    if (kind != this.kind) {
      this.kind = kind;
      fresh(text, a, b);
      m.restartInput(this);
      if (kind == 0) board(false); else if (wish) board(true);
      return;
    }
    if (kind == 0) return;
    if (TextUtils.equals(ink, text)) {
      if (Selection.getSelectionStart(ink) != a || Selection.getSelectionEnd(ink) != b) { BaseInputConnection.removeComposingSpans(ink); Selection.setSelection(ink, a, b); }
      note();
      place();
      return;
    }
    // Written on by the app itself: brackets that close, a list that goes on, another part of a long
    // page. If the words before the caret are the same, the keyboard can go on with its guess.
    int at = Selection.getSelectionEnd(ink), cs = BaseInputConnection.getComposingSpanStart(ink), ce = BaseInputConnection.getComposingSpanEnd(ink);
    boolean same = at > 0 && a == b && at == Selection.getSelectionStart(ink) && alike(ink, at, text, b);
    fresh(text, a, b);
    if (same) { if (cs >= 0 && ce == at && b - (at - cs) >= 0) new BaseInputConnection(this, true) { @Override public android.text.Editable getEditable() { return ink; } }.setComposingRegion(b - (at - cs), b); place(); } else m.restartInput(this);
  }

  /**
   * Whether the same words stand before `p` in the one text and before `q` in the other. Another page or
   * the chat may have taken the place of the page, so the other text can be much shorter, or empty.
   * (The system's own comparison throws when there is less text than it is asked to compare.)
   */
  static boolean alike(CharSequence one, int p, CharSequence two, int q) {
    int n = Math.min(48, p);
    if (q < n || p > one.length() || q > two.length()) return false;
    for (int i = 1; i <= n; i++) if (one.charAt(p - i) != two.charAt(q - i)) return false;
    return true;
  }

  private void fresh(String text, int a, int b) {
    BaseInputConnection.removeComposingSpans(ink);
    ink.replace(0, ink.length(), text);
    Selection.setSelection(ink, a, b);
    note();
  }

  private void note() { was = ink.toString(); a0 = Math.max(0, Selection.getSelectionStart(ink)); b0 = Math.max(0, Selection.getSelectionEnd(ink)); }

  /** Tells the keyboard where the caret is. */
  private void place() { board().updateSelection(this, Selection.getSelectionStart(ink), Selection.getSelectionEnd(ink), BaseInputConnection.getComposingSpanStart(ink), BaseInputConnection.getComposingSpanEnd(ink)); }

  /** Tells the app what the keyboard has changed. */
  private void changed() {
    String now = ink.toString();
    int a = Math.max(0, Selection.getSelectionStart(ink)), b = Math.max(0, Selection.getSelectionEnd(ink));
    int[] d = diff(was, now, Math.max(a, b));
    if (d[0] == d[1] && d[0] == d[2] && a == a0 && b == b0) { place(); return; }
    int lo = Math.min(a0, b0), hi = Math.max(a0, b0), from = d[0], to = d[1], end = d[2];
    if (from == to && from == end) { from = to = end = lo; tell(edit(0, lo - hi, "", a - lo, b - lo)); } else tell(edit(from - lo, to - hi, now.substring(from, end), a - from, b - from));
    note();
    place();
  }

  private Mail edit(int from, int to, String put, int a, int b) { return new Mail().u8(Core.EDIT).i32(from).i32(to).text(put).i32(a).i32(b).i32(++said); }

  /**
   * What is different between two texts: `was[0..1]` became `now[0..2]`. Where letters repeat there is
   * more than one answer; the one that ends at the caret is what the keyboard meant.
   */
  static int[] diff(String was, String now, int caret) {
    int n = was.length(), m = now.length(), tail = 0, most = Math.min(Math.min(n, m), m - caret);
    while (tail < most && was.charAt(n - 1 - tail) == now.charAt(m - 1 - tail)) tail++;
    int head = 0, left = Math.min(n, m) - tail;
    while (head < left && was.charAt(head) == now.charAt(head)) head++;
    // The two halves of one letter stay together.
    if (head > 0 && Character.isHighSurrogate(now.charAt(head - 1)) && head < Math.max(n, m)) head--;
    if (tail > 0 && Character.isLowSurrogate(now.charAt(m - tail))) tail--;
    return new int[] {head, n - tail, m - tail};
  }

  @Override public boolean onCheckIsTextEditor() { return kind != 0; }

  @Override public InputConnection onCreateInputConnection(EditorInfo o) {
    if (kind == 0) return null;
    o.inputType = kind == 3 ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        : kind == 1 ? InputType.TYPE_CLASS_TEXT : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES | InputType.TYPE_TEXT_FLAG_AUTO_CORRECT;
    o.imeOptions = EditorInfo.IME_FLAG_NO_EXTRACT_UI | EditorInfo.IME_FLAG_NO_FULLSCREEN | (kind == 2 ? EditorInfo.IME_FLAG_NO_ENTER_ACTION | EditorInfo.IME_ACTION_NONE : EditorInfo.IME_ACTION_DONE);
    if (kind == 3) o.imeOptions |= EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
    if (kind == 2) o.contentMimeTypes = new String[] {"image/*"};
    o.initialSelStart = Selection.getSelectionStart(ink);
    o.initialSelEnd = Selection.getSelectionEnd(ink);
    if (Build.VERSION.SDK_INT >= 30) o.setInitialSurroundingText(ink);
    Quill q = new Quill();
    o.initialCapsMode = q.getCursorCapsMode(o.inputType);
    return q;
  }

  private final class Quill extends BaseInputConnection {
    private int deep;

    Quill() { super(Page.this, true); }

    @Override public android.text.Editable getEditable() { return ink; }

    private boolean done(boolean ok) { if (deep == 0) changed(); return ok; }

    @Override public boolean beginBatchEdit() { deep++; return true; }

    @Override public boolean endBatchEdit() { if (deep > 0 && --deep == 0) changed(); return deep > 0; }

    @Override public void closeConnection() { super.closeConnection(); if (deep > 0) { deep = 0; changed(); } }

    @Override public boolean commitText(CharSequence t, int at) { return done(super.commitText(t, at)); }

    @Override public boolean setComposingText(CharSequence t, int at) { return done(super.setComposingText(t, at)); }

    @Override public boolean setComposingRegion(int a, int b) { return done(super.setComposingRegion(a, b)); }

    @Override public boolean finishComposingText() { return done(super.finishComposingText()); }

    @Override public boolean deleteSurroundingText(int a, int b) { return done(super.deleteSurroundingText(a, b)); }

    @Override public boolean deleteSurroundingTextInCodePoints(int a, int b) { return done(super.deleteSurroundingTextInCodePoints(a, b)); }

    @Override public boolean setSelection(int a, int b) { return done(super.setSelection(a, b)); }

    @Override public boolean performEditorAction(int what) { key("Enter", 0); return true; }

    @Override public ExtractedText getExtractedText(ExtractedTextRequest r, int flags) {
      ExtractedText t = new ExtractedText();
      t.text = ink.toString();
      t.partialStartOffset = -1;
      t.partialEndOffset = -1;
      t.selectionStart = Math.max(0, Selection.getSelectionStart(ink));
      t.selectionEnd = Math.max(0, Selection.getSelectionEnd(ink));
      return t;
    }

    @Override public boolean performContextMenuAction(int id) {
      if (id == android.R.id.selectAll) key("A", Core.CTRL); else if (id == android.R.id.cut) key("X", Core.CTRL); else if (id == android.R.id.copy) key("C", Core.CTRL);
      else if (id == android.R.id.paste || id == android.R.id.pasteAsPlainText) key("V", Core.CTRL); else if (id == android.R.id.undo) key("Z", Core.CTRL); else if (id == android.R.id.redo) key("Y", Core.CTRL); else return false;
      return true;
    }

    /** Pictures and stickers that a keyboard offers. */
    @Override public boolean commitContent(InputContentInfo c, int flags, Bundle more) {
      if ((flags & InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION) != 0) try { c.requestPermission(); } catch (Exception e) { return false; }
      return home.picture(c.getContentUri());
    }
  }
}
