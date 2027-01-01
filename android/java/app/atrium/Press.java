package app.atrium;

import android.graphics.Bitmap;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;

/** Pages for a printer, or for a PDF the system saves. The app paints them; here they are bound. */
final class Press extends PrintDocumentAdapter {
  /** Dots to the inch: fine enough for small letters, and small enough for many pages. */
  private static final int DPI = 200;

  private final Life life;
  private final String path, name;
  private int w = 595, h = 842, edge = 34;

  Press(Life life, String path, String name) { this.life = life; this.path = path; this.name = name; }

  @Override public void onLayout(PrintAttributes was, PrintAttributes now, CancellationSignal stop, LayoutResultCallback back, Bundle more) {
    if (stop.isCanceled()) { back.onLayoutCancelled(); return; }
    PrintAttributes.MediaSize s = now.getMediaSize();
    if (s != null) { w = s.getWidthMils() * 72 / 1000; h = s.getHeightMils() * 72 / 1000; }
    back.onLayoutFinished(new PrintDocumentInfo.Builder(name + ".pdf").setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN).build(), !now.equals(was));
  }

  @Override public void onWrite(PageRange[] pages, final ParcelFileDescriptor to, final CancellationSignal stop, final WriteResultCallback back) {
    final int w = this.w, h = this.h;
    Thread t = new Thread("press") {
      @Override public void run() {
        PdfDocument d = new PdfDocument();
        try {
          int pw = (w - 2 * edge) * DPI / 72, ph = (h - 2 * edge) * DPI / 72;
          float at = 0;
          for (int i = 1; i <= 500 && at >= 0; i++) {
            if (stop.isCanceled()) { back.onWriteCancelled(); return; }
            byte[] b = life.sheet(new Mail().text(path).i32(pw).i32(ph).f32(DPI / 96f).f32(at).take());
            if (b == null || b.length <= 4) break;
            at = Float.intBitsToFloat((b[0] & 255) | (b[1] & 255) << 8 | (b[2] & 255) << 16 | b[3] << 24);
            Bitmap m = Bitmap.createBitmap(pw, ph, Bitmap.Config.ARGB_8888);
            m.copyPixelsFromBuffer(ByteBuffer.wrap(b, 4, b.length - 4));
            PdfDocument.Page p = d.startPage(new PdfDocument.PageInfo.Builder(w, h, i).create());
            p.getCanvas().drawBitmap(m, null, new RectF(edge, edge, w - edge, h - edge), new Paint(Paint.FILTER_BITMAP_FLAG));
            d.finishPage(p);
            m.recycle();
          }
          try (FileOutputStream o = new FileOutputStream(to.getFileDescriptor())) { d.writeTo(o); }
          back.onWriteFinished(new PageRange[] {PageRange.ALL_PAGES});
        } catch (Exception e) { back.onWriteFailed("The pages couldn't be made."); } finally { d.close(); }
      }
    };
    t.start();
  }
}
