package local.unlockfx;
import android.graphics.*; import android.media.*; import java.io.*;
/** Runs outside SystemUI: draws the real effect with the phone's GPU and saves pictures. */
public class Check { public static void main(String[] a) throws Exception {
    int w = 1080, h = 2246; MatrixBurst m = new MatrixBurst(); System.out.println("shader accepted");
    ImageReader r = ImageReader.newInstance(w, h, 1, 3, 0x300L); HardwareRenderer hr = new HardwareRenderer(); RenderNode n = new RenderNode("x"); n.setPosition(0, 0, w, h);
    hr.setContentRoot(n); hr.setSurface(r.getSurface()); hr.start(); Paint q = new Paint(); float[] ps = {0f, .12f, .25f, .4f, .55f, .7f, .85f, 1f};
    long sum = 0, max = 0; int cnt = 0;
    for (int k = 0; k < 68; k++) { float p = k < 8 ? ps[k] : (k - 8) / 60f; long t = System.nanoTime(); Canvas c = n.beginRecording(w, h); c.drawColor(0xff35307f);
        int[] cs = {0xff4caf50, 0xff2196f3, 0xffffffff, 0xffffc107}; for (int i = 0; i < 20; i++) { q.setColor(cs[i % 4]); c.drawCircle(168 + i % 4 * 248, 900 + i / 4 * 250, 84, q); }
        if (a.length < 4) m.draw(c, w, h, Float.parseFloat(a[1]), Float.parseFloat(a[2]), p); n.endRecording(); hr.createRenderRequest().setWaitForPresent(true).syncAndDraw();
        Image im = null; for (int z = 0; z < 400 && im == null; z++) { im = r.acquireNextImage(); if (im == null) Thread.sleep(1); } if (im == null) { System.out.println("no picture at " + k); System.exit(1); }
        Bitmap b = Bitmap.wrapHardwareBuffer(im.getHardwareBuffer(), null).copy(Bitmap.Config.ARGB_8888, false); long e = (System.nanoTime() - t) / 1000;
        if (k < 8) { try (FileOutputStream o = new FileOutputStream(a[0] + "/f" + k + ".png")) { b.compress(Bitmap.CompressFormat.PNG, 100, o); } } else { sum += e; max = Math.max(max, e); cnt++; } im.close(); }
    System.out.println("frames " + cnt + " average " + sum / cnt + " us, slowest " + max + " us (includes copying each picture back)"); System.exit(0); } }
