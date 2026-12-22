package local.unlockfx;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Point;
import android.view.View;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;

/** Replaces SystemUI's fingerprint ripple. On any problem it steps aside and the normal ripple is drawn. */
public class Main implements IXposedHookLoadPackage {
    private static final String GUARD = "unlockfx-guard-4";   // change with each version, so an update starts fresh
    private static final float LENGTH_MS = 450f;               // real time, whatever the animation scale is
    private boolean off, checked, drew;
    private MatrixBurst burst;

    static void log(String s) { XposedBridge.log("UnlockFx: " + s); }

    @Override public void handleLoadPackage(XC_LoadPackage.LoadPackageParam p) {
        if (!"com.android.systemui".equals(p.packageName)) return;
        try {
            Class<?> view = Class.forName("com.android.systemui.biometrics.AuthRippleView", false, p.classLoader);
            final Field anim = field(view, "unlockedRippleAnimator"), origin = field(view, "origin");
            int n = XposedBridge.hookAllMethods(view, "onDraw", new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam q) {
                    if (off) return;
                    try {
                        View v = (View) q.thisObject; Canvas c = (Canvas) q.args[0];
                        ValueAnimator a = (ValueAnimator) anim.get(v);
                        int w = v.getWidth(), h = v.getHeight();
                        if (a == null || a.getDuration() <= 0 || w <= 0 || h <= 0 || !c.isHardwareAccelerated()) return;
                        if (!checked) { checked = true; if (!guard(v)) { off = true; return; } }
                        if (burst == null) burst = new MatrixBurst();
                        Point o = (Point) origin.get(v);
                        float x = w / 2f, y = h / 2f;
                        if (o != null && (o.x != 0 || o.y != 0)) { x = Math.max(0, Math.min(w, o.x)); y = Math.max(0, Math.min(h, o.y)); }
                        float scale = ValueAnimator.getDurationScale();
                        if (scale <= 0) return;
                        float ms = Math.min(LENGTH_MS, a.getDuration() * scale);     // must end before the ripple does
                        float t = Math.max(0f, Math.min(1f, a.getCurrentPlayTime() * scale / ms));
                        burst.draw(c, w, h, x, y, t);
                        q.setResult(null);                    // skip the normal ripple
                        if (!drew) { drew = true; log("matrix drawn from " + x + "," + y + " on " + w + "x" + h); }
                    } catch (Throwable e) { off = true; log("switched off, normal ripple is back: " + e); }
                }
            }).size();
            log("matrix ready, hooks: " + n);
        } catch (Throwable e) { log("not started: " + e); }
    }

    private static Field field(Class<?> c, String n) throws Exception { Field f = c.getDeclaredField(n); f.setAccessible(true); return f; }

    /** Leaves a mark before the first drawing and clears it 3 s later. Two marks left behind = SystemUI died twice: stay off. */
    private static boolean guard(View v) throws Exception {
        final File f = new File(v.getContext().createDeviceProtectedStorageContext().getFilesDir(), GUARD);
        if (f.length() >= 2) { log("off: SystemUI stopped twice while drawing"); return false; }
        f.getParentFile().mkdirs();
        try (FileOutputStream o = new FileOutputStream(f, true)) { o.write('x'); }
        v.postDelayed(new Runnable() { @Override public void run() { f.delete(); } }, 3000);
        return true;
    }
}
