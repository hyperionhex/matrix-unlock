package local.unlockfx;

import android.graphics.*;

/** Draws one frame of the Matrix burst. p runs from 0 to 1; nothing is left on screen at either end. */
final class MatrixBurst {
    private final RuntimeShader shader = new RuntimeShader(AGSL);
    private final Paint paint = new Paint();

    MatrixBurst() {
        int w = 80, h = 84; int[] px = new int[w * h];               // 8 x 6 letters, 10 x 14 dots each with a clear border
        for (int k = 0; k < 48; k++) for (int y = 0; y < 12; y++) for (int x = 0; x < 8; x++)
            if ((LETTERS[k][y / 3] >> (23 - (y % 3) * 8 - x) & 1) != 0) px[(k / 8 * 14 + y + 1) * w + k % 8 * 10 + x + 1] = -1;
        BitmapShader atlas = new BitmapShader(Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888), Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        atlas.setFilterMode(2);                                      // linear: smooths the dots into strokes
        shader.setInputShader("atlas", atlas);
    }

    void draw(Canvas c, int w, int h, float x, float y, float p) {
        double far = Math.hypot(Math.max(x, w - x), Math.max(y, h - y));
        shader.setFloatUniform("res", w, h); shader.setFloatUniform("org", x, y);
        shader.setFloatUniform("reach", (float) (far / w)); shader.setFloatUniform("p", p);
        paint.setShader(shader); c.drawRect(0, 0, w, h, paint);
    }

    private static final String AGSL =
        "uniform shader atlas; uniform float2 res; uniform float2 org; uniform float p; uniform float reach;\n" +
        "float hash(float2 v) { float3 a = fract(float3(v.xyx) * 0.1031); a += dot(a, a.yzx + 33.33); return fract((a.x + a.y) * a.z); }\n" +
        "half4 main(float2 xy) {\n" +
        "  float cw = res.x / 42.0; float2 cell = float2(cw, cw * 1.45), g = xy / cell, i = floor(g), f = fract(g);\n" +
        "  float lane = hash(float2(i.x, 12.0));\n" +
        "  float r = length((i + 0.5) * cell - org) / res.x + 0.10 * hash(i) + 0.12 * lane;\n" +
        "  float d = p * (reach + 1.0) - r;\n" +
        "  float life = 0.42 + 0.36 * hash(i + 9.0);\n" +
        "  if (d < 0.0 || d > life) return half4(0.0);\n" +
        "  float keep = 1.0 - smoothstep(life * 0.45, life, d);\n" +
        "  float k = floor(hash(i + 31.0 * floor(p * 14.0) * step(0.6, hash(i + 2.0))) * 47.99);\n" +
        "  float on = atlas.eval(float2(mod(k, 8.0) * 10.0, floor(k / 8.0) * 14.0) + f * float2(9.0, 13.0) + 0.5).a;\n" +
        "  float ink = smoothstep(0.32, 0.62, on), head = exp(-d * 15.0);\n" +
        "  float3 green = mix(float3(0.05, 0.90, 0.30), float3(0.25, 1.0, 0.62), step(0.8, hash(float2(i.x, 21.0))));\n" +
        "  float3 col = mix(green, float3(0.85, 1.0, 0.92), head) * (ink + 0.15 * on) * mix(0.55 + 0.6 * lane, 1.25, head) * keep;\n" +
        "  float back = 0.35 * smoothstep(0.02, 0.32, on) * keep;\n" +
        "  \n" +
        "  col = clamp(col, 0.0, 1.0);\n" +
        "  return half4(half3(col), half(max(back, max(col.r, max(col.g, col.b)))));\n" +
        "}\n";

    private static final int[][] LETTERS = {
        {7200,6307910,4612646,1835008},
        {30828,6710886,6710892,7864320},
        {16998,6710910,6710886,4325376},
        {7172,263172,263244,7864320},
        {15878,265240,1060896,8257536},
        {16934,3414040,1582182,4325376},
        {30820,6710396,7103586,4325376},
        {25190,7763582,7237222,4587520},
        {14372,6710850,6710820,3933184},
        {15904,2105404,2105376,4063232},
        {14436,6710396,6709862,8126464},
        {16996,6844536,6843494,4325376},
        {26214,6707802,5390914,4325376},
        {15456,6316092,394758,3932160},
        {14340,394252,1585184,8126464},
        {14340,265244,394756,3932160},
        {3084,1844260,5012996,262144},
        {15392,2111492,394756,7864320},
        {32260,265224,530448,1048576},
        {15396,6693948,6710886,3932160},
        {14436,6710886,4064772,3670016},
        {6180,6710910,6710820,1572864},
        {7200,6323302,6710822,1835008},
        {15396,6693948,6710886,3932160},
        {0,3671046,4081254,3932160},
        {8224,3941414,2237988,3932160},
        {1028,3941476,4473892,3932160},
        {0,1582178,8273952,1835008},
        {0,3941476,4482084,3933244},
        {8224,3941414,2500134,2359296},
        {8224,2370616,3681318,2228224},
        {0,7625306,5921370,4325376},
        {15904,2105404,2105376,4063232},
        {25190,7763582,7237222,4587520},
        {14372,6710850,6710820,3670016},
        {7736,2631726,6846536,5111808},
        {3600,1052732,3149872,8257536},
        {7216,2127904,7872560,1835008},
        {2076,2631736,920078,3934208},
        {6176,2109552,4869734,3801088},
        {112,5272088,7211530,786432},
        {60,6442578,5395038,6303756},
        {15396,7108712,6578786,3932160},
        {24672,8152166,6448740,8151136},
        {16998,2391576,8263704,1048576},
        {20,1343012,8154152,524288},
        {7200,3160100,2366476,276480},
        {126,4342338,4342338,8257536}};
}
