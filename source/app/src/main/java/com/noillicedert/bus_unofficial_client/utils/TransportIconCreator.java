package com.noillicedert.bus_unofficial_client.utils;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.SparseArray;
import android.util.TypedValue;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import com.noillicedert.bus_unofficial_client.R;
/* loaded from: classes.dex */
public class TransportIconCreator {
    public static float fontSize;
    private static TransportIconCreator mInstance;
    private SparseArray<Bitmap> bitmapCache = new SparseArray<>();
    private MyDrawable drawable;
    private Context mContext;
    private Paint paint;
    private float[] sizes;

    private TransportIconCreator(Context context) {
        this.mContext = context.getApplicationContext();
        initPaint();
        this.drawable = new MyDrawable(this.paint);
    }

    public static TransportIconCreator getInstance(Context context) {
        if (mInstance == null && context != null) {
            mInstance = new TransportIconCreator(context);
        }
        return mInstance;
    }

    public Drawable createDrawable(int i, String str, boolean z, int i2) {
        Bitmap rotateBitmap = rotateBitmap(getBitmap(i, z), i2);
        Canvas canvas = new Canvas(rotateBitmap);
        this.drawable.setNumber(str);
        this.drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        this.drawable.draw(canvas);
        return new BitmapDrawable(this.mContext.getResources(), rotateBitmap);
    }

    private void initPaint() {
        this.paint = new Paint();
        this.paint.setFlags(1);
        this.paint.setColor(-1);
        this.paint.setStrokeWidth(5.0f);
        this.paint.setAntiAlias(true);
        this.paint.setFakeBoldText(true);
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setTextAlign(Paint.Align.LEFT);
    }

    private Bitmap getBitmap(int i, boolean z) {
        if (fontSize == 0.0f) {
            fontSize = PreferenceStorage.getFontSize(this.mContext);
            this.sizes = new float[]{(fontSize * 2.0f) + (fontSize / 1.7f), fontSize - (fontSize / 3.0f), fontSize};
            this.paint.setTextSize(dpToPixels(this.mContext.getResources(), this.sizes[2]));
            this.bitmapCache.clear();
        }
        int i2 = z ? i * 3 : i;
        Bitmap bitmap = this.bitmapCache.get(i2, null);
        if (bitmap == null) {
            Drawable drawable = ContextCompat.getDrawable(this.mContext, R.drawable.ic_mark);
            if (Build.VERSION.SDK_INT < 21) {
                drawable = DrawableCompat.wrap(drawable).mutate();
            }
            int dpToPixels = dpToPixels(this.mContext.getResources(), this.sizes[0]);
            Bitmap createBitmap = Bitmap.createBitmap(dpToPixels, dpToPixels, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(createBitmap);
            drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
            drawable.setColorFilter(Storage.getTransportColor(this.mContext, i, !z), PorterDuff.Mode.SRC_ATOP);
            drawable.draw(canvas);
            this.paint.setColor(-1);
            canvas.drawCircle(canvas.getWidth() / 2.0f, canvas.getHeight() / 2.0f, dpToPixels(this.mContext.getResources(), this.sizes[1]), this.paint);
            this.bitmapCache.put(i2, createBitmap);
            return createBitmap;
        }
        return bitmap;
    }

    private static int dpToPixels(Resources resources, float f) {
        return (int) TypedValue.applyDimension(1, f, resources.getDisplayMetrics());
    }

    private static Bitmap rotateBitmap(Bitmap bitmap, float f) {
        Matrix matrix = new Matrix();
        matrix.postRotate(f);
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }

    /* loaded from: classes.dex */
    private static class MyDrawable extends Drawable {
        private String number;
        private Paint paint;

        @Override // android.graphics.drawable.Drawable
        public int getOpacity() {
            return 0;
        }

        @Override // android.graphics.drawable.Drawable
        public void setAlpha(int i) {
        }

        @Override // android.graphics.drawable.Drawable
        public void setColorFilter(ColorFilter colorFilter) {
        }

        MyDrawable(Paint paint) {
            this.paint = paint;
        }

        public void setNumber(String str) {
            this.number = str;
        }

        @Override // android.graphics.drawable.Drawable
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            Rect rect = new Rect();
            this.paint.getTextBounds(this.number, 0, this.number.length(), rect);
            this.paint.setColor(-16777216);
            canvas.drawText(this.number, (bounds.width() / 2) - (rect.width() / 2), (bounds.height() / 2) + (rect.height() / 2), this.paint);
        }
    }
}
