package com.example.redbluelight;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private View mainView;
    private Button changeBtn;
    private Button startBtn;

    private final int[] colors = { Color.WHITE, Color.RED, Color.BLUE };
    private int colorIndex = 0;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable colorRunnable;
    private boolean isRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // keep content from under system bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mainView = findViewById(R.id.main);
        changeBtn = findViewById(R.id.button);   // "Change"
        startBtn = findViewById(R.id.button2);   // "Start"

        // initial background
        mainView.setBackgroundColor(colors[colorIndex]);

        // Manual change: advance one color
        changeBtn.setOnClickListener(v -> {
            colorIndex = (colorIndex + 1) % colors.length;
            mainView.setBackgroundColor(colors[colorIndex]);
        });

        // Start/Stop automatic cycling every 1 second
        startBtn.setOnClickListener(v -> {
            if (!isRunning) {
                startCycling();
            } else {
                stopCycling();
            }
        });
    }

    private void startCycling() {
        if (isRunning) return;
        isRunning = true;
        startBtn.setText("Stop");

        colorRunnable = new Runnable() {
            @Override
            public void run() {
                // advance and apply color
                colorIndex = (colorIndex + 1) % colors.length;
                mainView.setBackgroundColor(colors[colorIndex]);
                // schedule next change in 1 second (1000 ms)
                handler.postDelayed(this, 1000);
            }
        };

        // start immediately (or use postDelayed for first delay)
        handler.post(colorRunnable);
    }

    private void stopCycling() {
        if (!isRunning) return;
        isRunning = false;
        startBtn.setText("Start");
        if (colorRunnable != null) {
            handler.removeCallbacks(colorRunnable);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // stop to avoid handler running in background
        stopCycling();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopCycling();
    }
}
