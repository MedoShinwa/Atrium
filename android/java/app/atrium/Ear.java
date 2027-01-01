package app.atrium;

import android.annotation.SuppressLint;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.AudioTrack;
import android.media.MediaRecorder;

/** The microphone while someone speaks, and the two soft thumps of the heart. */
final class Ear {
  /** A tenth of a second: 16,000 numbers of two bytes in one. */
  private static final int PART = 3200;

  private final Life life;
  private volatile AudioRecord mic;
  private AudioTrack thump;

  Ear(Life life) { this.life = life; }

  private void tell(byte[] b, int n, String why) { life.tell(new Mail().u8(Core.SOUND).bytes(b, 0, n).text(why)); }

  @SuppressLint("MissingPermission")
  void open() {
    if (mic != null) return;
    final AudioRecord r;
    try {
      int least = AudioRecord.getMinBufferSize(16000, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
      r = new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, 16000, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, Math.max(least, PART * 4));
      if (r.getState() != AudioRecord.STATE_INITIALIZED) { r.release(); throw new IllegalStateException(); }
      r.startRecording();
      if (r.getRecordingState() != AudioRecord.RECORDSTATE_RECORDING) { r.release(); throw new IllegalStateException(); }
    } catch (Exception e) { tell(new byte[0], 0, "The microphone doesn't start. Another app may be using it."); return; }
    mic = r;
    Thread t = new Thread("ear") {
      @Override public void run() {
        byte[] b = new byte[PART];
        while (mic == r) { int n = r.read(b, 0, PART); if (n < 0) { if (mic == r) { mic = null; tell(b, 0, "The microphone was taken away."); } break; } if (n > 0 && mic == r) tell(b, n, ""); }
        try { r.stop(); } catch (IllegalStateException e) { /* It has stopped already. */ }
        r.release();
      }
    };
    t.setDaemon(true);
    t.start();
  }

  void close() { mic = null; }

  void beat() {
    if (thump == null) {
      short[] v = new short[9600];
      for (int i = 0; i < v.length; i++) { double t = i / 16000.0; v[i] = (short) (Math.max(-1, Math.min(1, one(t, 58, 26) * 0.8 + (t > 0.24 ? one(t - 0.24, 72, 34) * 0.55 : 0))) * 14000); }
      thump = new AudioTrack.Builder().setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
          .setAudioFormat(new AudioFormat.Builder().setSampleRate(16000).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
          .setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(v.length * 2).build();
      thump.write(v, 0, v.length);
    } else { thump.stop(); thump.reloadStaticData(); }
    thump.play();
  }

  private static double one(double t, double hz, double fall) { return Math.sin(t * 6.2832 * (hz - t * 90)) * Math.exp(-t * fall) * Math.min(t * 400, 1); }
}
