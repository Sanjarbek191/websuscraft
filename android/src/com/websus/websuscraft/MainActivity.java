package com.websus.websuscraft;

import android.app.Activity;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.widget.TextView;
import android.view.WindowManager;

public class MainActivity extends Activity {

    private GLSurfaceView glView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Fullscreen, no title bar
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        // GLSurfaceView — OpenGL ES 2.0 renderer
        glView = new GLSurfaceView(this);
        glView.setRenderer(new GLES20Renderer());
        setContentView(glView);

        // Small "WebsusCraft" text at the bottom
        TextView txt = new TextView(this);
        txt.setText("WebsusCraft");
        txt.setTextSize(20);
        txt.setTextColor(0xFFFFFFFF);
        // Add at bottom, centered using FrameLayout overlay
        android.widget.FrameLayout overlay = new android.widget.FrameLayout(this);
        overlay.addView(txt,
                new android.widget.FrameLayout.LayoutParams(
                        android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
                        android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
                        android.view.Gravity.BOTTOM | android.view.Gravity.CENTER_HORIZONTAL));
        getWindow().addContentView(overlay,
                new android.view.ViewGroup.LayoutParams(
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT));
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
}