package com.matianju.fm;

/** Allocates the actual space above the mini player, never the whole screen. */
final class PlayerGeometry {
    private PlayerGeometry() {}
    static int[] heights(int available, float scale) {
        int[] result = new int[6];
        int[] preferred = {44, 0, 72, 62, 56, 84};
        int fixed = Math.round(318 * scale);
        float fit = Math.min(1f, Math.max(0, available) / (float)Math.max(1, fixed));
        int used = 0;
        for (int i = 0; i < result.length; i++) {
            if (i == 1) continue;
            result[i] = (int)(preferred[i] * scale * fit);
            used += result[i];
        }
        result[1] = Math.max(0, available - used);
        return result;
    }
}
