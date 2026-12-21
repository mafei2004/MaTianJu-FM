package com.matianju.fm;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

/** Six measured sections, with artwork absorbing changes in the available height. */
final class PlayerPage extends ViewGroup {
    PlayerPage(Context context) { super(context); }
    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec), height = MeasureSpec.getSize(heightSpec);
        float density = getResources().getDisplayMetrics().density;
        int innerHeight = Math.max(0, height - getPaddingTop() - getPaddingBottom());
        int[] heights = PlayerGeometry.heights(innerHeight, density);
        int innerWidth = Math.max(0, width - getPaddingLeft() - getPaddingRight());
        for (int i = 0; i < getChildCount(); i++) {
            getChildAt(i).measure(MeasureSpec.makeMeasureSpec(innerWidth, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(heights[i], MeasureSpec.EXACTLY));
        }
        setMeasuredDimension(width, height);
    }
    @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int y = getPaddingTop();
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            child.layout(getPaddingLeft(), y, getWidth()-getPaddingRight(), y+child.getMeasuredHeight());
            y += child.getMeasuredHeight();
        }
    }
}
