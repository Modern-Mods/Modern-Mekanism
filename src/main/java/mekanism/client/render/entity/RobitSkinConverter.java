package mekanism.client.render.entity;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapts a regular 64x64 (or old 64x32) player skin to the 32x32 texture of the robit model. Each face of the robit takes the colors of the matching face of the player
 * (head, torso, arms and legs), keeping part of the luminosity of the original robit texture so the shape of the robit stays readable. This is the same conversion that was
 * used for the built in character skins.
 */
public final class RobitSkinConverter {

    private static final int SIZE = 32;

    private RobitSkinConverter() {
    }

    /**
     * Simple ARGB image.
     */
    public static final class Img {

        private final int width;
        private final int height;
        private final int[] pixels;

        public Img(int width, int height) {
            this.width = width;
            this.height = height;
            this.pixels = new int[width * height];
        }

        public int width() {
            return width;
        }

        public int height() {
            return height;
        }

        public int get(int x, int y) {
            return x < 0 || y < 0 || x >= width || y >= height ? 0 : pixels[y * width + x];
        }

        public void set(int x, int y, int argb) {
            pixels[y * width + x] = argb;
        }

        private Img copy() {
            Img img = new Img(width, height);
            System.arraycopy(pixels, 0, img.pixels, 0, pixels.length);
            return img;
        }
    }

    public record Face(double[] uv, int rotation) {
    }

    /**
     * Reads the faces (uv and rotation) of each element of the robit model.
     */
    public static Map<String, Map<String, Face>> parseModel(JsonObject model) {
        Map<String, Map<String, Face>> result = new HashMap<>();
        for (JsonElement elementJson : model.getAsJsonArray("elements")) {
            JsonObject element = elementJson.getAsJsonObject();
            Map<String, Face> faces = new HashMap<>();
            for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject("faces").entrySet()) {
                JsonObject face = entry.getValue().getAsJsonObject();
                JsonArray uvArray = face.getAsJsonArray("uv");
                double[] uv = new double[4];
                for (int i = 0; i < 4; i++) {
                    uv[i] = uvArray.get(i).getAsDouble();
                }
                faces.put(entry.getKey(), new Face(uv, face.has("rotation") ? face.get("rotation").getAsInt() : 0));
            }
            result.put(element.get("name").getAsString(), faces);
        }
        return result;
    }

    /**
     * @param skin     Skin of the player, 64x64 or 64x32.
     * @param original Texture of the robit (32x32) the result is based on.
     * @param model    Parsed robit model.
     */
    public static Img convert(Img skin, Img original, Map<String, Map<String, Face>> model) {
        return convertComposited(composite(skin), original, model);
    }

    // ---------- skin ----------

    private static void mirrorLimb(Img s, int sx, int sy, int dx, int dy) {
        //Faces of a 4x12x4 limb: top(4,0) bottom(8,0) right(0,4) front(4,4) left(8,4) back(12,4)
        int[][] faces = {{4, 0, 4, 4, 4, 0}, {8, 0, 4, 4, 8, 0}, {0, 4, 4, 12, 8, 4}, {4, 4, 4, 12, 4, 4}, {8, 4, 4, 12, 0, 4}, {12, 4, 4, 12, 12, 4}};
        for (int[] q : faces) {
            for (int y = 0; y < q[3]; y++) {
                for (int x = 0; x < q[2]; x++) {
                    s.set(dx + q[4] + (q[2] - 1 - x), dy + q[5] + y, s.get(sx + q[0] + x, sy + q[1] + y));
                }
            }
        }
    }

    /**
     * Draws the outer layer (hat, jacket, sleeves, pants) over the base layer.
     */
    private static Img composite(Img raw) {
        Img s = new Img(64, 64);
        for (int y = 0; y < Math.min(64, raw.height); y++) {
            for (int x = 0; x < 64; x++) {
                s.set(x, y, raw.get(x, y));
            }
        }
        boolean oldFormat = raw.height < 64;
        if (oldFormat) {
            mirrorLimb(s, 40, 16, 32, 48);
            mirrorLimb(s, 0, 16, 16, 48);
        }
        Img c = s.copy();
        int[][] overlays = {{32, 0, 0, 0, 32, 16}, {16, 32, 16, 16, 24, 16}, {40, 32, 40, 16, 16, 16}, {0, 32, 0, 16, 16, 16}, {48, 48, 32, 48, 16, 16}, {0, 48, 16, 48, 16, 16}};
        for (int[] o : overlays) {
            if (oldFormat && o[1] >= 48) {
                continue;
            }
            for (int y = 0; y < o[5]; y++) {
                for (int x = 0; x < o[4]; x++) {
                    //Old skins only have the hat as an outer layer
                    int top = oldFormat && o[1] != 0 ? 0 : s.get(o[0] + x, o[1] + y);
                    c.set(o[2] + x, o[3] + y, over(top, c.get(o[2] + x, o[3] + y)));
                }
            }
        }
        return c;
    }

    private static int over(int top, int base) {
        int ta = top >>> 24;
        if (ta == 0) {
            return base;
        } else if (ta == 255) {
            return top;
        }
        int ba = base >>> 24;
        double a1 = ta / 255.0;
        double a2 = ba / 255.0;
        double ao = a1 + a2 * (1 - a1);
        int result = 0;
        for (int shift = 16; shift >= 0; shift -= 8) {
            double c1 = (top >> shift) & 255;
            double c2 = (base >> shift) & 255;
            result |= (int) Math.round((c1 * a1 + c2 * a2 * (1 - a1)) / ao) << shift;
        }
        return ((int) Math.round(ao * 255) << 24) | result;
    }

    // ---------- helpers ----------

    /**
     * Box filter that takes the alpha into account.
     */
    private static Img box(Img s, double sx, double sy, double sw, double sh, int dw, int dh) {
        Img d = new Img(dw, dh);
        for (int j = 0; j < dh; j++) {
            for (int i = 0; i < dw; i++) {
                double x0 = sx + i * sw / dw, x1 = sx + (i + 1) * sw / dw, y0 = sy + j * sh / dh, y1 = sy + (j + 1) * sh / dh;
                double sr = 0, sg = 0, sb = 0, sa = 0, area = 0;
                for (int y = (int) Math.floor(y0); y < Math.ceil(y1 - 1e-9); y++) {
                    for (int x = (int) Math.floor(x0); x < Math.ceil(x1 - 1e-9); x++) {
                        double w = (Math.min(x1, x + 1) - Math.max(x0, x)) * (Math.min(y1, y + 1) - Math.max(y0, y));
                        if (w <= 0) {
                            continue;
                        }
                        area += w;
                        int c = s.get(x, y);
                        double a = (c >>> 24) / 255.0;
                        sr += ((c >> 16) & 255) * a * w;
                        sg += ((c >> 8) & 255) * a * w;
                        sb += (c & 255) * a * w;
                        sa += a * w;
                    }
                }
                if (area <= 0 || sa / area < 0.05) {
                    d.set(i, j, 0);
                    continue;
                }
                int a = (int) Math.round(255 * sa / area);
                d.set(i, j, (a << 24) | (clamp(sr / sa) << 16) | (clamp(sg / sa) << 8) | clamp(sb / sa));
            }
        }
        return d;
    }

    private static int clamp(double v) {
        return (int) Math.max(0, Math.min(255, Math.round(v)));
    }

    private static Img solid(int rgb) {
        Img i = new Img(1, 1);
        i.set(0, 0, 0xFF000000 | rgb);
        return i;
    }

    private static double lum(int c) {
        return 0.299 * ((c >> 16) & 255) + 0.587 * ((c >> 8) & 255) + 0.114 * (c & 255);
    }

    private static double[] hsv(int c) {
        double r = ((c >> 16) & 255) / 255.0, g = ((c >> 8) & 255) / 255.0, b = (c & 255) / 255.0;
        double mx = Math.max(r, Math.max(g, b)), mn = Math.min(r, Math.min(g, b)), d = mx - mn, h = 0;
        if (d > 0) {
            if (mx == r) {
                h = 60 * (((g - b) / d) % 6);
            } else if (mx == g) {
                h = 60 * ((b - r) / d + 2);
            } else {
                h = 60 * ((r - g) / d + 4);
            }
        }
        if (h < 0) {
            h += 360;
        }
        return new double[]{h, mx == 0 ? 0 : d / mx, mx};
    }

    private static boolean vivid(int c) {
        if ((c >>> 24) < 200) {
            return false;
        }
        double[] v = hsv(c);
        if (v[1] < 0.40 || v[2] < 0.30) {
            return false;
        }
        //Skin and brown tones are not vivid
        return !(v[0] >= 8 && v[0] <= 50 && v[1] < 0.70);
    }

    /**
     * Average of the most common vivid hue of the skin, or 0 if it has none.
     */
    private static int vividMost(Img c) {
        long[] r = new long[12], g = new long[12], b = new long[12];
        int[] n = new int[12];
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 64; x++) {
                int p = c.get(x, y);
                if (vivid(p)) {
                    double[] hsv = hsv(p);
                    if (hsv[1] > 0.5 && hsv[2] > 0.4) {
                        int k = (int) (hsv[0] / 30) % 12;
                        r[k] += (p >> 16) & 255;
                        g[k] += (p >> 8) & 255;
                        b[k] += p & 255;
                        n[k]++;
                    }
                }
            }
        }
        int best = -1, bestCount = 5;
        for (int k = 0; k < 12; k++) {
            if (n[k] > bestCount) {
                bestCount = n[k];
                best = k;
            }
        }
        if (best < 0) {
            return 0;
        }
        return (int) (r[best] / n[best]) << 16 | (int) (g[best] / n[best]) << 8 | (int) (b[best] / n[best]);
    }

    private static int[] map(Face f, double fu, double fv) {
        double tu, tv;
        switch (f.rotation) {
            case 90 -> {
                tu = fv;
                tv = 1 - fu;
            }
            case 180 -> {
                tu = 1 - fu;
                tv = 1 - fv;
            }
            case 270 -> {
                tu = 1 - fv;
                tv = fu;
            }
            default -> {
                tu = fu;
                tv = fv;
            }
        }
        double x = f.uv[0] * 2 + tu * (f.uv[2] - f.uv[0]) * 2;
        double y = f.uv[1] * 2 + tv * (f.uv[3] - f.uv[1]) * 2;
        return new int[]{(int) Math.floor(x), (int) Math.floor(y)};
    }

    // ---------- conversion ----------

    private static final class Converter {

        private final Img original;
        private final Map<String, Map<String, Face>> model;
        @SuppressWarnings("unchecked")
        private final List<double[]>[] candidates = new List[SIZE * SIZE];

        private Converter(Img original, Map<String, Map<String, Face>> model) {
            this.original = original;
            this.model = model;
        }

        /**
         * @param a     Proportion of the luminosity of the original texture that is mixed in.
         * @param flipD If the displayed face has to be flipped horizontally.
         */
        private void job(String element, String face, Img src, double sx, double sy, double sw, double sh, int priority, double a, boolean flipD) {
            Face f = model.get(element).get(face);
            int w = (int) Math.round(Math.abs(f.uv[2] - f.uv[0]) * 2);
            int h = (int) Math.round(Math.abs(f.uv[3] - f.uv[1]) * 2);
            boolean swapped = f.rotation % 180 != 0;
            int dw = swapped ? h : w;
            int dh = swapped ? w : h;
            Img d = box(src, sx, sy, sw, sh, dw, dh);
            List<int[]> tex = new ArrayList<>();
            double meanLum = 0;
            int n = 0;
            for (int j = 0; j < dh; j++) {
                for (int i = 0; i < dw; i++) {
                    int[] t = map(f, (i + 0.5) / dw, (j + 0.5) / dh);
                    tex.add(t);
                    int oc = original.get(t[0], t[1]);
                    if ((oc >>> 24) > 0) {
                        meanLum += lum(oc);
                        n++;
                    }
                }
            }
            meanLum = n > 0 ? meanLum / n : 128;
            if (meanLum < 8) {
                meanLum = 8;
            }
            int k = 0;
            for (int j = 0; j < dh; j++) {
                for (int i = 0; i < dw; i++) {
                    int[] t = tex.get(k++);
                    int c = d.get(flipD ? dw - 1 - i : i, j);
                    if ((c >>> 24) == 0) {
                        continue;
                    }
                    int oc = original.get(t[0], t[1]);
                    double s = (oc >>> 24) > 0 ? lum(oc) / meanLum : 1;
                    s = Math.max(0.5, Math.min(1.6, s));
                    double m = 1 - a + a * s;
                    int idx = t[1] * SIZE + t[0];
                    if (idx < 0 || idx >= SIZE * SIZE) {
                        continue;
                    }
                    if (candidates[idx] == null) {
                        candidates[idx] = new ArrayList<>();
                    }
                    candidates[idx].add(new double[]{priority, ((c >> 16) & 255) * m, ((c >> 8) & 255) * m, (c & 255) * m});
                }
            }
        }

        private void keepOriginal(String element, String face, int priority) {
            Face f = model.get(element).get(face);
            job(element, face, original, f.uv[0] * 2, f.uv[1] * 2, (f.uv[2] - f.uv[0]) * 2, (f.uv[3] - f.uv[1]) * 2, priority, 0, false);
        }

        private Img result() {
            Img r = original.copy();
            for (int i = 0; i < SIZE * SIZE; i++) {
                if (candidates[i] == null) {
                    continue;
                }
                double maxPriority = 0;
                for (double[] c : candidates[i]) {
                    maxPriority = Math.max(maxPriority, c[0]);
                }
                double red = 0, green = 0, blue = 0;
                int n = 0;
                for (double[] c : candidates[i]) {
                    if (c[0] == maxPriority) {
                        red += c[1];
                        green += c[2];
                        blue += c[3];
                        n++;
                    }
                }
                r.pixels[i] = 0xFF000000 | (clamp(red / n) << 16) | (clamp(green / n) << 8) | clamp(blue / n);
            }
            return r;
        }
    }

    private static Img convertComposited(Img c, Img original, Map<String, Map<String, Face>> model) {
        Converter v = new Converter(original, model);
        //Origin of the limbs: right arm (40,16), left arm (32,48), right leg (0,16), left leg (16,48)
        int[] ra = {40, 16}, la = {32, 48}, rl = {0, 16}, ll = {16, 48};
        //Head
        v.job("head", "south", c, 8, 11, 8, 5, 4, 0.3, false);
        v.job("head", "north", c, 24, 8, 8, 8, 3, 0.3, false);
        v.job("head", "east", c, 16, 8, 8, 8, 3, 0.3, false);
        v.job("head", "west", c, 0, 8, 8, 8, 3, 0.3, false);
        v.job("head", "up", c, 8, 0, 8, 8, 3, 0.3, false);
        v.job("head", "down", c, 16, 0, 8, 8, 3, 0.3, false);
        //The eyes always stay green like the ones of the robit
        v.keepOriginal("eyeRight", "south", 6);
        v.keepOriginal("eyeLeft", "south", 6);
        //Body
        v.job("body", "south", c, 20, 20, 8, 12, 4, 0.3, false);
        v.job("body", "north", c, 32, 20, 8, 12, 3, 0.3, false);
        v.job("body", "east", c, 28, 20, 4, 12, 3, 0.3, false);
        v.job("body", "west", c, 16, 20, 4, 12, 3, 0.3, true);
        v.job("body", "up", c, 20, 16, 8, 4, 3, 0.3, false);
        //Backpack
        v.job("backpack", "north", c, 32, 20, 8, 12, 3, 0.3, false);
        v.job("backpack", "east", c, 28, 20, 4, 12, 3, 0.3, false);
        v.job("backpack", "west", c, 16, 20, 4, 12, 3, 0.3, false);
        v.job("backpack", "up", c, 20, 16, 8, 4, 3, 0.3, false);
        v.job("backpack", "down", c, 28, 16, 8, 4, 3, 0.3, false);
        //Arms and hands
        for (int[] arm : new int[][]{ra, la}) {
            String armName = arm == ra ? "armRight" : "armLeft";
            String handName = arm == ra ? "handRight" : "handLeft";
            v.job(armName, "up", c, arm[0] + 4, arm[1] + 4, 4, 12, 3, 0.3, false);
            v.job(armName, "south", c, arm[0] + 8, arm[1], 4, 4, 4, 0.3, false);
            Img hand = box(c, arm[0] + 4, arm[1] + 4 + 9, 4, 3, 1, 1);
            v.job(handName, "south", hand, 0, 0, 1, 1, 4, 0.3, false);
        }
        //Tracks
        for (int[] leg : new int[][]{ll, rl}) {
            String track = leg == ll ? "trackLeft" : "trackRight";
            v.job(track, "up", c, leg[0] + 4, leg[1] + 4, 4, 12, 3, 1.0, false);
            v.job(track, "down", c, leg[0] + 4, leg[1] + 4, 4, 12, 3, 1.0, false);
            v.job(track, "south", c, leg[0] + 4, leg[1] + 4 + 6, 4, 6, 4, 1.0, false);
            v.job(track, "north", c, leg[0] + 12, leg[1] + 4, 4, 12, 3, 1.0, false);
        }
        v.job("trackLeft", "east", c, ll[0] + 8, ll[1] + 4, 4, 12, 3, 1.0, false);
        v.job("trackRight", "west", c, rl[0], rl[1] + 4, 4, 12, 3, 1.0, false);
        //Base: hips are the front of both legs
        Img hipsFront = new Img(8, 12);
        Img hipsBack = new Img(8, 12);
        for (int y = 0; y < 12; y++) {
            for (int x = 0; x < 4; x++) {
                hipsFront.set(x, y, c.get(rl[0] + 4 + x, rl[1] + 4 + y));
                hipsFront.set(4 + x, y, c.get(ll[0] + 4 + x, ll[1] + 4 + y));
                hipsBack.set(x, y, c.get(ll[0] + 12 + x, ll[1] + 4 + y));
                hipsBack.set(4 + x, y, c.get(rl[0] + 12 + x, rl[1] + 4 + y));
            }
        }
        v.job("base", "south", hipsFront, 0, 0, 8, 6, 4, 1.0, false);
        v.job("base", "north", hipsBack, 0, 0, 8, 6, 3, 1.0, false);
        v.job("base", "up", hipsFront, 0, 0, 8, 12, 3, 1.0, false);
        v.job("base", "down", hipsFront, 0, 0, 8, 12, 3, 1.0, false);
        //Tiny pieces
        int hair = box(c, 8, 0, 8, 8, 1, 1).get(0, 0) & 0xFFFFFF;
        int skinColor = box(c, 8, 14, 8, 2, 1, 1).get(0, 0) & 0xFFFFFF;
        for (String face : new String[]{"north", "east", "west", "up", "down"}) {
            v.job("headBack", face, solid(hair), 0, 0, 1, 1, 1, 0.3, false);
        }
        for (String face : new String[]{"north", "east", "south", "west"}) {
            v.job("neck", face, solid(skinColor), 0, 0, 1, 1, 5, 0.3, false);
        }
        int backLight = vividMost(c);
        if (backLight != 0) {
            v.job("backLight", "north", solid(backLight), 0, 0, 1, 1, 4, 0, false);
        } else {
            v.keepOriginal("backLight", "north", 4);
        }
        return v.result();
    }
}
