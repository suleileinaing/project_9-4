package com.cookandroid.project9_4;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    static final int LINE = 1;
    static final int CIRCLE = 2;
    static final int RECT = 3;

    static int curShape = LINE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(new MyGraphicView(this));
        setTitle("간단 그림판");
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        super.onCreateOptionsMenu(menu);

        menu.add(0, LINE, 0, "선 추가");
        menu.add(0, CIRCLE, 1, "원 추가");
        menu.add(0, RECT, 2, "사각형 추가");

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case LINE:
                curShape = LINE;
                return true;

            case CIRCLE:
                curShape = CIRCLE;
                return true;

            case RECT:
                curShape = RECT;
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    abstract static class Shape {
        int startX, startY, stopX, stopY;

        public Shape(int startX, int startY, int stopX, int stopY) {
            this.startX = startX;
            this.startY = startY;
            this.stopX = stopX;
            this.stopY = stopY;
        }

        abstract void draw(Canvas canvas, Paint paint);
    }

    static class Line extends Shape {
        public Line(int startX, int startY, int stopX, int stopY) {
            super(startX, startY, stopX, stopY);
        }

        @Override
        void draw(Canvas canvas, Paint paint) {
            canvas.drawLine(startX, startY, stopX, stopY, paint);
        }
    }

    static class Circle extends Shape {
        public Circle(int startX, int startY, int stopX, int stopY) {
            super(startX, startY, stopX, stopY);
        }

        @Override
        void draw(Canvas canvas, Paint paint) {
            int radius = (int) Math.sqrt(
                    Math.pow(stopX - startX, 2) + Math.pow(stopY - startY, 2)
            );
            canvas.drawCircle(startX, startY, radius, paint);
        }
    }

    static class Rect extends Shape {
        public Rect(int startX, int startY, int stopX, int stopY) {
            super(startX, startY, stopX, stopY);
        }

        @Override
        void draw(Canvas canvas, Paint paint) {
            canvas.drawRect(startX, startY, stopX, stopY, paint);
        }
    }

    private static class MyGraphicView extends View {
        int startX = -1, startY = -1, stopX = -1, stopY = -1;

        ArrayList<Shape> shapeList = new ArrayList<>();

        public MyGraphicView(Context context) {
            super(context);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    startX = (int) event.getX();
                    startY = (int) event.getY();
                    break;

                case MotionEvent.ACTION_MOVE:
                    stopX = (int) event.getX();
                    stopY = (int) event.getY();
                    invalidate();
                    break;

                case MotionEvent.ACTION_UP:
                    stopX = (int) event.getX();
                    stopY = (int) event.getY();

                    Shape newShape = null;

                    switch (curShape) {
                        case LINE:
                            newShape = new Line(startX, startY, stopX, stopY);
                            break;

                        case CIRCLE:
                            newShape = new Circle(startX, startY, stopX, stopY);
                            break;

                        case RECT:
                            newShape = new Rect(startX, startY, stopX, stopY);
                            break;
                    }

                    if (newShape != null) {
                        shapeList.add(newShape);
                    }

                    startX = -1;
                    startY = -1;
                    stopX = -1;
                    stopY = -1;

                    invalidate();
                    break;
            }

            return true;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            Paint paint = new Paint();
            paint.setAntiAlias(true);
            paint.setStrokeWidth(5f);
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(Color.RED);

            for (Shape shape : shapeList) {
                shape.draw(canvas, paint);
            }

            if (startX != -1 && startY != -1 && stopX != -1 && stopY != -1) {
                switch (curShape) {
                    case LINE:
                        canvas.drawLine(startX, startY, stopX, stopY, paint);
                        break;

                    case CIRCLE:
                        int radius = (int) Math.sqrt(
                                Math.pow(stopX - startX, 2) + Math.pow(stopY - startY, 2)
                        );
                        canvas.drawCircle(startX, startY, radius, paint);
                        break;

                    case RECT:
                        canvas.drawRect(startX, startY, stopX, stopY, paint);
                        break;
                }
            }
        }
    }
}