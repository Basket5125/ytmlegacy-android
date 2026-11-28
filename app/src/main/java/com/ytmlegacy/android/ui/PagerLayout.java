package com.ytmlegacy.android.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.Scroller;

/**
 * The page area under the tabs. Normally it holds the current page only; while the finger
 * swipes between tabs it also holds the neighbouring tabs' pages, one screen width to the left
 * and right, and scrolls between them. Layout offsets and scrollTo (no property animations), so
 * it works the same on Android 2.3.
 */
public class PagerLayout extends FrameLayout {

    private View left;
    private View right;
    private Scroller scroller;
    private Runnable done;

    public PagerLayout(Context context) {
        super(context);
    }

    public PagerLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    /** Puts {@code v} beside the current page: side -1 left, +1 right. */
    public void addSide(View v, int side) {
        if (v.getParent() != null) ((android.view.ViewGroup) v.getParent()).removeView(v);
        if (side < 0) left = v;
        else right = v;
        addView(v);
    }

    public View side(int side) {
        return side < 0 ? left : right;
    }

    /** Removes everything but {@code keep}, and scrolls back to the start. */
    public void keepOnly(View keep) {
        stopSettle();
        // A side page becoming the page: back to the middle now, not only at the next layout.
        if (keep != null && keep == left) keep.offsetLeftAndRight(getWidth());
        else if (keep != null && keep == right) keep.offsetLeftAndRight(-getWidth());
        for (int i = getChildCount() - 1; i >= 0; i--) {
            if (getChildAt(i) != keep) removeViewAt(i);
        }
        left = null;
        right = null;
        scrollTo(0, 0);
        if (keep != null) requestLayout();
    }

    /** Glides to {@code x} (0, the width or minus the width), then runs {@code then}. */
    public void settle(int x, Runnable then) {
        stopSettle();
        done = then;
        int distance = x - getScrollX();
        int w = Math.max(1, getWidth());
        scroller = new Scroller(getContext(), new DecelerateInterpolator(1.4f));
        scroller.startScroll(getScrollX(), 0, distance, 0, Math.max(120, 300 * Math.abs(distance) / w));
        post(step);
    }

    public boolean settling() {
        return scroller != null;
    }

    /** Ends a running glide at once (a new touch arrived). */
    public void finishSettle() {
        Scroller s = scroller;
        if (s == null) return;
        scrollTo(s.getFinalX(), 0);
        stopSettle();
        Runnable r = done;
        done = null;
        if (r != null) r.run();
    }

    private void stopSettle() {
        removeCallbacks(step);
        scroller = null;
    }

    private final Runnable step = new Runnable() {
        @Override
        public void run() {
            Scroller s = scroller;
            if (s == null) return;
            boolean more = s.computeScrollOffset();
            scrollTo(s.getCurrX(), 0);
            if (more) {
                post(this);
            } else {
                scroller = null;
                Runnable r = done;
                done = null;
                if (r != null) r.run();
            }
        }
    };

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);
        int w = r - l;
        if (left != null && left.getParent() == this) left.offsetLeftAndRight(-w);
        if (right != null && right.getParent() == this) right.offsetLeftAndRight(w);
    }
}
