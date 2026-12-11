package com.websus.websuscraft;

import android.app.Activity;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private GLSurfaceView glView;
    private GLES20Renderer renderer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        renderer = new GLES20Renderer();
        glView = new GLSurfaceView(this);
        glView.setEGLContextClientVersion(2);
        glView.setRenderer(renderer);
        glView.setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);

        FrameLayout root = new FrameLayout(this);
        root.addView(glView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Title at top center
        TextView txt = new TextView(this);
        txt.setText("WebsusCraft");
        txt.setTextSize(18);
        txt.setTextColor(0xFFFFFFFF);
        FrameLayout.LayoutParams titleLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        root.addView(txt, titleLp);

        // Joystick (bottom-left): custom view writes renderer.joyX/joyY
        JoystickView joy = new JoystickView(this, renderer);
        int joySize = dp(140);
        FrameLayout.LayoutParams joyLp = new FrameLayout.LayoutParams(joySize, joySize);
        joyLp.gravity = Gravity.BOTTOM | Gravity.LEFT;
        joyLp.setMargins(dp(16), 0, 0, dp(16));
        root.addView(joy, joyLp);

        // Jump button (bottom-right)
        Button jump = new Button(this);
        jump.setText("Sakrash");
        jump.setTextSize(16);
        FrameLayout.LayoutParams jumpLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        jumpLp.gravity = Gravity.BOTTOM | Gravity.RIGHT;
        jumpLp.setMargins(0, 0, dp(24), dp(40));
        jump.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getActionMasked() == MotionEvent.ACTION_DOWN) renderer.jumpHeld = true;
                else if (e.getActionMasked() == MotionEvent.ACTION_UP
                        || e.getActionMasked() == MotionEvent.ACTION_CANCEL) renderer.jumpHeld = false;
                return true;
            }
        });
        root.addView(jump, jumpLp);

        // Drag anywhere else on the GL view to look around
        glView.setOnTouchListener(new View.OnTouchListener() {
            float lastX, lastY;
            boolean down;
            @Override public boolean onTouch(View v, MotionEvent e) {
                // Player is created on the GL thread; guard until ready.
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        lastX = e.getX(); lastY = e.getY(); down = true;
                        break;
                    case MotionEvent.ACTION_MOVE:
                        if (!down || renderer.player == null) break;
                        float dx = e.getX() - lastX;
                        float dy = e.getY() - lastY;
                        if (dx != 0) renderer.player.yaw += dx * 0.005;
                        if (dy != 0) {
                            renderer.player.pitch = clampPitch(renderer.player.pitch - dy * 0.005);
                        }
                        lastX = e.getX(); lastY = e.getY();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        down = false;
                        break;
                }
                return true;
            }
        });

        setContentView(root);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private static double clampPitch(double p) {
        double max = Math.PI / 2 - 0.01;
        if (p > max) return max;
        if (p < -max) return -max;
        return p;
    }

    @Override
    protected void onPause() {
        super.onPause();
        glView.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        glView.onResume();
    }

    /** Simple analog joystick: drag the thumb, release to stop. */
    static class JoystickView extends View {
        private final GLES20Renderer r;
        private float cx, cy;
        private float thumbX, thumbY;
        private boolean active;

        JoystickView(android.content.Context ctx, GLES20Renderer r) {
            super(ctx);
            this.r = r;
            setBackground(null);
        }

        @Override
        protected void onSizeChanged(int w, int h, int ow, int oh) {
            super.onSizeChanged(w, h, ow, oh);
            cx = w / 2f; cy = h / 2f;
            thumbX = cx; thumbY = cy;
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            float maxR = Math.min(cx, cy) * 0.85f;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                case MotionEvent.ACTION_MOVE: {
                    float dx = e.getX() - cx;
                    float dy = e.getY() - cy;
                    float len = (float) Math.hypot(dx, dy);
                    if (len > maxR && len > 0) { dx *= maxR / len; dy *= maxR / len; }
                    thumbX = cx + dx; thumbY = cy + dy;
                    active = true;
                    r.joyX = maxR == 0 ? 0 : dx / maxR;
                    r.joyY = maxR == 0 ? 0 : dy / maxR;
                    invalidate();
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    active = false;
                    thumbX = cx; thumbY = cy;
                    r.joyX = 0; r.joyY = 0;
                    invalidate();
                    return true;
            }
            return super.onTouchEvent(e);
        }

        @Override
        protected void onDraw(android.graphics.Canvas c) {
            super.onDraw(c);
            float baseR = Math.min(cx, cy) * 0.9f;
            float thumbR = baseR * 0.42f;
            android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            p.setColor(0x55000000);
            c.drawCircle(cx, cy, baseR, p);
            p.setColor(active ? 0xCCFFFFFF : 0x99FFFFFF);
            c.drawCircle(thumbX, thumbY, thumbR, p);
        }
    }
}
