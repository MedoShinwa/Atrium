package app.atrium;

import android.view.Surface;

/** The way to the app itself, which is written in Blood. See droid/main.blood for the other side. */
final class Core {
  static { System.loadLibrary("atrium"); }

  private Core() {}

  /** Begins; answers the number that the other calls need, or 0 when it failed. */
  static native long open(double now, byte[] first);

  /** One turn: takes what happened, answers what to do. Null when the app has fallen over. */
  static native byte[] turn(long seat, double now, byte[] news);

  /** The window has come, or goes (null). */
  static native void window(long seat, Surface surface);

  /** One page for the printer. */
  static native byte[] sheet(long seat, byte[] what);

  // What is told. The numbers are the same in droid/main.blood.
  static final int SIZE = 1, TOUCH = 2, MOUSE = 3, WHEEL = 4, KEY = 5, TEXT = 6, EDIT = 7, ACTIVE = 8, PASTE = 9, PICTURE = 10, FILE = 11, OPEN = 12, FOLDER = 13,
      HEARD = 14, SOUND = 15, SAY = 16, SECRET = 17, BACK = 18, SAVE = 19, FONT = 20, LOAD = 21, HOMES = 22, LOOK = 23, LOW = 24, GLYPH = 25, GIVEN = 26, WEB = 27, ZONE = 28;

  // What comes back.
  static final int ASK = 1, WANT = 2, HELD = 3, BARS = 4, LEAVE = 5, DRAW = 6;

  static final int CTRL = 1, SHIFT = 2, ALT = 4, FINE = 8;
}
