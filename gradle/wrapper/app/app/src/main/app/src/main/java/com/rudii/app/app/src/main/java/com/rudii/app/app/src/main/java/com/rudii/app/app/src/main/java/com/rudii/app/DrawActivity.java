package com.rudii.app;

import android.app.Activity;
import android.content.Context;
import android.graphics.*;
import android.os.Bundle;
import android.view.*;

public class DrawActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(new DrawView(this));
    }

    static class DrawView extends View {
        Paint paint = new Paint();
        Path path = new Path();

        DrawView(Context ctx) {
            super(ctx);
            paint.setColor(Color.BLUE);
            paint.setStrokeWidth(8f);
            paint.setStyle(Paint.Style.STROKE);
            paint.setAntiAlias(true);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            canvas.drawColor(Color.WHITE);
            canvas.drawPath(path, paint);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            switch (e.getAction()) {
                case MotionEvent.ACTION_DOWN: path.moveTo(e.getX(), e.getY()); break;
                case MotionEvent.ACTION_MOVE: path.lineTo(e.getX(), e.getY()); break;
            }
            invalidate();
            return true;
        }
    }
}
