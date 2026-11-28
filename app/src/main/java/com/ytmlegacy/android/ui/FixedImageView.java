package com.ytmlegacy.android.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.widget.ImageView;

/**
 * An ImageView of fixed size (cover thumbnails). A plain ImageView asks for a new layout of
 * the whole list every time an image arrives; with dozens of covers loading while scrolling
 * that made Home and Explore stutter. Its size never depends on the image, so it skips that.
 */
public class FixedImageView extends ImageView {

    private boolean settingImage;

    public FixedImageView(Context context) {
        super(context);
    }

    public FixedImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public void setImageDrawable(Drawable drawable) {
        settingImage = true;
        super.setImageDrawable(drawable);
        settingImage = false;
    }

    @Override
    public void setImageBitmap(Bitmap bm) {
        settingImage = true;
        super.setImageBitmap(bm);
        settingImage = false;
    }

    @Override
    public void setImageResource(int resId) {
        settingImage = true;
        super.setImageResource(resId);
        settingImage = false;
    }

    @Override
    public void requestLayout() {
        if (!settingImage) super.requestLayout();
    }
}
