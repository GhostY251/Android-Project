package com.example.a_ghosty_tn;



import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;

/**
 * Title: com.example.zqd.testbezial
 *
 * Description:
 *
 * Copyright: Copyright (c) 2017
 *
 * Company:
 *
 * @Author zhangqingdong
 * @Date 2018/6/22 10:30
 */
public class MyView extends View {
    /**
     * 波浪画笔
     */
    private Paint wavePaint;

    /**
     * 圆圈画笔
     */
    private Paint circlePaint;

    /**
     * 文字画笔
     */
    private Paint textPaint;

    /**
     * 控件宽度
     */
    private int screenWidth = 0;

    /**
     * 控件高度
     */
    private int screenHeight = 0;

    /**
     * 振幅
     */
    private final int amplitude = 100;
    private Path path;

    /**
     * 进度
     */
    private float progress = 0f;
    private float textProgress = 0f;
    private String waveColor;

    /**
     * 起始点
     */
    private final Point startPoint = new Point();

    /**
     * 设置进度
     *
     * @param progress
     */
    public void setProgress(float progress) {
        textProgress = progress;
        if (progress == 100f) {
            this.progress = progress + amplitude;
        } else {
            this.progress = progress;
        }
        invalidate();
    }

    public void setColor(String color) {

        this.waveColor = color;

        invalidate(); // trigger redraw
    }


    private void init() {
        wavePaint = new Paint();
        wavePaint.setAntiAlias(true);
        wavePaint.setStrokeWidth(1f);

        textPaint = new Paint();
        textPaint.setStyle(Paint.Style.STROKE);
        textPaint.setAntiAlias(true);
        textPaint.setColor(Color.parseColor("#000000"));
        textPaint.setTextSize(50f);

        circlePaint = new Paint();
        circlePaint.setAntiAlias(true);
        circlePaint.setColor(Color.parseColor("#292929"));
        circlePaint.setStrokeWidth(10f);
        circlePaint.setStyle(Paint.Style.STROKE);
    }

    public MyView(Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init();
    }
    public MyView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }


    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int size = Math.min(measureSize(400, widthMeasureSpec), measureSize(400, heightMeasureSpec));
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        screenWidth = w;
        screenHeight = h;
        startPoint.x = -screenWidth;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        /**
         * 剪裁圆形区域
         */
        clipCircle(canvas);
        /**
         * 画圆边线
         */
        drawCircle(canvas);
        /**
         * 画波浪线
         */
        drawWave(canvas);
        /**
         * 画进度文字
         */
        drawText(canvas);
        postInvalidateDelayed(10);
    }

    /**
     * 绘制文字
     *
     * @param canvas
     */
    private void drawText(Canvas canvas) {
        Rect targetRect = new Rect(0, -screenHeight, screenWidth, 0);
        Paint.FontMetricsInt fontMetrics = textPaint.getFontMetricsInt();
        int baseline = (targetRect.bottom + targetRect.top - fontMetrics.bottom - fontMetrics.top) / 2;
        textPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(textProgress + "%", targetRect.centerX(), baseline, textPaint);
    }

    /**
     * 画波浪
     *
     * @param canvas
     */
     private void drawWave(Canvas canvas) {
        int height = (int) (progress / 100 * screenHeight);
        startPoint.y = -height;
        canvas.translate(0, screenHeight);
        path = new Path();
        wavePaint.setStyle(Paint.Style.FILL);
         if (this.waveColor != null) {
             wavePaint.setColor(Color.parseColor(this.waveColor));
         } else {
             // Default color if waveColor is not set
             wavePaint.setColor(Color.parseColor("#ff0303"));

         }
        int wave = screenWidth / 4;
        path.moveTo(startPoint.x, startPoint.y);
        for (int i = 0; i <= 3; i++) {
            int startX = startPoint.x + i * wave * 2;
            int endX = startX + 2 * wave;
            if (i % 2 == 0) {
                path.quadTo(
                        (startX + endX) / 2f,
                        startPoint.y + amplitude,
                        endX,
                        startPoint.y
                );
            } else {
                path.quadTo(
                        (startX + endX) / 2f,
                        startPoint.y - amplitude,
                        endX,
                        startPoint.y
                );
            }
        }
        path.lineTo(screenWidth, screenHeight / 2f);
        path.lineTo(-screenWidth, screenHeight / 2f);
        path.lineTo(-screenWidth, 0);
        path.close();
        canvas.drawPath(path, wavePaint);
        startPoint.x += 10;
        if (startPoint.x > 0) {
            startPoint.x = -screenWidth;
        }
        path.reset();
    }

    /**
     * 画圆形
     *
     * @param canvas
     */
    private void drawCircle(Canvas canvas) {
        canvas.drawCircle(
                screenHeight / 2f,
                screenHeight / 2f,
                screenHeight / 2f,
                circlePaint
        );
    }

    /**
     * 剪裁画圆
     *
     * @param canvas
     */
    private void clipCircle(Canvas canvas) {
        Path circlePath = new Path();
        circlePath.addCircle(
                screenWidth / 2f,
                screenHeight / 2f,
                screenHeight / 2f,
                Path.Direction.CW
        );
        canvas.clipPath(circlePath);
    }

    private int measureSize(int defaultSize, int measureSpec) {
        int result = defaultSize;
        int mode = MeasureSpec.getMode(measureSpec);
        int size = MeasureSpec.getSize(measureSpec);
        switch (mode) {
            case MeasureSpec.UNSPECIFIED:
                result = defaultSize;
                break;
            case MeasureSpec.AT_MOST:
            case MeasureSpec.EXACTLY:
                result = size;
                break;
        }
        return result;
    }
}
