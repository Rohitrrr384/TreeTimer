package com.example.treetimer;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainActivity extends Activity {

    private EditText minutesInput, secondsInput;
    private Button startButton, pauseButton, resetButton;
    private TextView timerDisplay;
    private RelativeLayout mainLayout;

    private CountDownTimer timer;
    private long timeLeftInMillis = 0;
    private boolean timerRunning = false;

    private final List<ImageView> leaves = new ArrayList<>();
    private final List<ImageView> butterflies = new ArrayList<>();
    private final List<Handler> leafHandlers = new ArrayList<>();
    private final List<Runnable> leafRunnables = new ArrayList<>();
    private final Random random = new Random();

    private boolean leafAnimationEnabled = false;

    // Array of leaf drawable resource IDs - your 4 leaf images
    private static final int[] LEAF_DRAWABLES = {
            R.drawable.leaf1,
            R.drawable.leaf2,
            R.drawable.leaf3,
            R.drawable.leaf4
    };

    // Autumn colors to tint your leaf images
    private static final int[] LEAF_COLORS = {
            Color.rgb(255, 140, 0),   // Orange
            Color.rgb(255, 69, 0),    // Red-orange
            Color.rgb(184, 134, 11),  // Golden
            Color.rgb(139, 69, 19),   // Brown
            Color.rgb(255, 215, 0),   // Gold
            Color.rgb(205, 92, 92),   // Indian Red
            Color.rgb(255, 99, 71),   // Tomato
            Color.rgb(210, 180, 140), // Tan
            Color.rgb(255, 165, 0),   // Orange
            Color.rgb(178, 34, 34)    // Fire Brick
    };

    private static final int[] BUTTERFLY_COLORS = {
            Color.rgb(255, 20, 147),  // Deep pink
            Color.rgb(138, 43, 226),  // Blue violet
            Color.rgb(255, 165, 0),   // Orange
            Color.rgb(50, 205, 50)    // Lime green
    };

    private static final String[] TIME_QUOTES = new String[]{
            "Like autumn leaves, time falls gently,\nreminding us that every moment\nis a beautiful passage.",

            "Time drifts away like falling leaves,\neach second a golden memory\nscattered by the wind of change.",

            "As leaves surrender to autumn's call,\nso too must we let time flow naturally,\nfinding peace in life's gentle rhythm.",

            "The falling leaves teach us\nthat letting go is part of growth,\nand time is nature's gentle teacher.",

            "Time, like autumn's crimson leaves,\nfalls softly to remind us that\nevery ending is a new beginning.",

            "In the dance of falling leaves,\nwe see time's quiet wisdom:\nbeauty exists in every transition.",

            "Time passes like leaves on the wind,\ncarrying with it the colors\nof moments we'll always remember.",

            "Just as trees trust their leaves to fall,\nwe must trust time to carry us\nthrough seasons of change and growth."
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupClickListeners();
        startButterflyAnimation();
    }

    private void initViews() {
        minutesInput = findViewById(R.id.minutesInput);
        secondsInput = findViewById(R.id.secondsInput);
        startButton = findViewById(R.id.startButton);
        pauseButton = findViewById(R.id.pauseButton);
        resetButton = findViewById(R.id.resetButton);
        timerDisplay = findViewById(R.id.timerDisplay);
        mainLayout = findViewById(R.id.mainLayout);

        pauseButton.setEnabled(false);
        resetButton.setEnabled(false);
    }

    private void setupClickListeners() {
        startButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startTimer();
            }
        });

        pauseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pauseTimer();
            }
        });

        resetButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetTimer();
            }
        });
    }

    private void startTimer() {
        if (!timerRunning) {
            if (timeLeftInMillis == 0) {
                try {
                    int minutes = Integer.parseInt(minutesInput.getText().toString().trim());
                    int seconds = Integer.parseInt(secondsInput.getText().toString().trim());
                    timeLeftInMillis = (minutes * 60 + seconds) * 1000;
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (timeLeftInMillis == 0) {
                    Toast.makeText(this, "Please enter a time greater than 0", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            timer = new CountDownTimer(timeLeftInMillis, 1000) {
                @Override
                public void onTick(long millisUntilFinished) {
                    timeLeftInMillis = millisUntilFinished;
                    updateTimerDisplay();
                }

                @Override
                public void onFinish() {
                    timerRunning = false;
                    timeLeftInMillis = 0;
                    updateTimerDisplay();
                    updateButtons();
                    stopLeafAnimation();
                    showTimeEndQuote();
                }
            }.start();

            timerRunning = true;
            updateButtons();
            startLeafAnimation();
        }
    }

    private void pauseTimer() {
        if (timer != null) {
            timer.cancel();
        }
        timerRunning = false;
        updateButtons();
        pauseLeafAnimation();
    }

    private void resetTimer() {
        if (timer != null) {
            timer.cancel();
        }
        timerRunning = false;
        timeLeftInMillis = 0;
        updateTimerDisplay();
        updateButtons();
        stopLeafAnimation();
    }

    private void updateTimerDisplay() {
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        int seconds = (int) (timeLeftInMillis / 1000) % 60;

        String timeFormatted = String.format("%02d:%02d", minutes, seconds);
        timerDisplay.setText(timeFormatted);
    }

    private void updateButtons() {
        if (timerRunning) {
            startButton.setEnabled(false);
            pauseButton.setEnabled(true);
            resetButton.setEnabled(true);
        } else {
            startButton.setEnabled(true);
            pauseButton.setEnabled(false);
            resetButton.setEnabled(timeLeftInMillis > 0);
        }
    }

    private void showTimeEndQuote() {
        String quote = TIME_QUOTES[random.nextInt(TIME_QUOTES.length)];

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Time's Gentle Reminder")
                .setMessage(quote)
                .setPositiveButton("Beautiful", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        createCelebrationLeaves();
                    }
                })
                .setCancelable(true);

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void createCelebrationLeaves() {
        // Create celebration leaves across the full screen using your drawable files
        for (int i = 0; i < 20; i++) {
            createFallingLeaf(random.nextInt(1000) + (i * 50), false);
        }
    }

    private void startLeafAnimation() {
        leafAnimationEnabled = true;
        // Create more leaves for better coverage across the screen using your drawables
        for (int i = 0; i < 12; i++) {
            createFallingLeaf(random.nextInt(2000) + (i * 200), true);
        }
    }

    private void pauseLeafAnimation() {
        leafAnimationEnabled = false;
        // Cancel all pending leaf creation tasks
        for (int i = 0; i < leafHandlers.size(); i++) {
            leafHandlers.get(i).removeCallbacks(leafRunnables.get(i));
        }
        leafHandlers.clear();
        leafRunnables.clear();
    }

    private void stopLeafAnimation() {
        leafAnimationEnabled = false;
        // Cancel all pending leaf creation tasks
        for (int i = 0; i < leafHandlers.size(); i++) {
            leafHandlers.get(i).removeCallbacks(leafRunnables.get(i));
        }
        leafHandlers.clear();
        leafRunnables.clear();

        // Remove all existing leaves
        for (ImageView leaf : new ArrayList<>(leaves)) {
            leaf.clearAnimation();
            mainLayout.removeView(leaf);
        }
        leaves.clear();
    }

    private void createFallingLeaf(int delay, final boolean continuousMode) {
        final ImageView leaf = new ImageView(this);

        // USING YOUR DRAWABLE FILES - Select random leaf from leaf1, leaf2, leaf3, leaf4
        int leafDrawableIndex = random.nextInt(LEAF_DRAWABLES.length);
        leaf.setImageResource(LEAF_DRAWABLES[leafDrawableIndex]);

        // Apply random autumn color tint to your leaf image
        int leafColor = LEAF_COLORS[random.nextInt(LEAF_COLORS.length)];
        leaf.setColorFilter(leafColor, PorterDuff.Mode.MULTIPLY);

        // Set leaf size - adjust these values based on your image sizes
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(60, 75);

        // Add transparency and rotation for realistic look
        leaf.setAlpha(0.85f + random.nextFloat() * 0.15f); // 85-100% opacity
        leaf.setRotation(random.nextFloat() * 360f); // Random initial rotation

        int screenWidth = getResources().getDisplayMetrics().widthPixels;

        // Position leaves across full screen width, starting above screen
        params.leftMargin = random.nextInt(screenWidth - 60);
        params.topMargin = -100 - random.nextInt(150);

        leaf.setLayoutParams(params);
        mainLayout.addView(leaf);
        leaves.add(leaf);

        Handler handler = new Handler();
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                if (leafAnimationEnabled || !continuousMode) {
                    animateLeafFall(leaf, continuousMode);
                } else {
                    mainLayout.removeView(leaf);
                    leaves.remove(leaf);
                }
            }
        };

        if (continuousMode) {
            leafHandlers.add(handler);
            leafRunnables.add(runnable);
        }

        handler.postDelayed(runnable, delay);
    }

    private void animateLeafFall(final ImageView leaf, final boolean continuousMode) {
        int screenHeight = getResources().getDisplayMetrics().heightPixels;

        float currentY = leaf.getY();
        float fallDistance = screenHeight - currentY + 250;

        // MUCH SLOWER falling motion (15-25 seconds for very gentle effect)
        ObjectAnimator fallAnimator = ObjectAnimator.ofFloat(leaf, "translationY", fallDistance);
        fallAnimator.setDuration(random.nextInt(10000) + 15000); // Very slow: 15-25 seconds
        fallAnimator.setInterpolator(new LinearInterpolator());

        // Gentle, subtle swaying motion - smaller range for peaceful effect
        float swayAmplitude = 30f + random.nextFloat() * 40f; // Reduced sway (30-70px)

        ObjectAnimator swayAnimator = ObjectAnimator.ofFloat(leaf, "translationX",
                0f,
                -swayAmplitude + random.nextFloat() * 10f,
                swayAmplitude - random.nextFloat() * 10f,
                -swayAmplitude * 0.6f + random.nextFloat() * 8f,
                swayAmplitude * 0.7f - random.nextFloat() * 8f,
                -swayAmplitude * 0.4f + random.nextFloat() * 5f,
                swayAmplitude * 0.5f
        );
        swayAnimator.setDuration(fallAnimator.getDuration());
        swayAnimator.setInterpolator(new AccelerateDecelerateInterpolator());

        // Slower, more gentle spinning (1-2 rotations total)
        float totalRotation = 360f + random.nextFloat() * 360f; // 1-2 rotations only
        ObjectAnimator rotateAnimator = ObjectAnimator.ofFloat(leaf, "rotation",
                leaf.getRotation(), leaf.getRotation() + totalRotation);
        rotateAnimator.setDuration(fallAnimator.getDuration());
        rotateAnimator.setInterpolator(new LinearInterpolator());

        // Very subtle wobbling effect - more gentle
        ObjectAnimator scaleXAnimator = ObjectAnimator.ofFloat(leaf, "scaleX",
                1f, 0.95f, 1.05f, 0.98f, 1.02f, 1f);
        ObjectAnimator scaleYAnimator = ObjectAnimator.ofFloat(leaf, "scaleY",
                1f, 1.02f, 0.98f, 1.05f, 0.95f, 1f);

        scaleXAnimator.setDuration(random.nextInt(4000) + 3000); // Slower wobble
        scaleYAnimator.setDuration(random.nextInt(4000) + 3000);
        scaleXAnimator.setRepeatCount(ValueAnimator.INFINITE);
        scaleYAnimator.setRepeatCount(ValueAnimator.INFINITE);
        scaleXAnimator.setRepeatMode(ValueAnimator.REVERSE);
        scaleYAnimator.setRepeatMode(ValueAnimator.REVERSE);

        // Very gradual fade - maintains visibility longer
        float endAlpha = 0.6f + random.nextFloat() * 0.3f; // End with 60-90% opacity
        ObjectAnimator alphaAnimator = ObjectAnimator.ofFloat(leaf, "alpha",
                leaf.getAlpha(), endAlpha);
        alphaAnimator.setDuration(fallAnimator.getDuration());

        fallAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                mainLayout.removeView(leaf);
                leaves.remove(leaf);
                if (continuousMode && leafAnimationEnabled) {
                    // Much longer delay between new leaves for peaceful effect
                    createFallingLeaf(random.nextInt(4000) + 3000, true);
                }
            }
        });

        // Start all animations
        fallAnimator.start();
        swayAnimator.start();
        rotateAnimator.start();
        scaleXAnimator.start();
        scaleYAnimator.start();
        alphaAnimator.start();
    }

    private void startButterflyAnimation() {
        for (int i = 0; i < 4; i++) {
            createFlyingButterfly(random.nextInt(3000) + 500);
        }
    }

    private void createFlyingButterfly(int delay) {
        final ImageView butterfly = new ImageView(this);

        butterfly.setImageResource(R.drawable.butterfly);
        butterfly.setColorFilter(BUTTERFLY_COLORS[random.nextInt(BUTTERFLY_COLORS.length)]);

        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(40, 30);

        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int screenHeight = getResources().getDisplayMetrics().heightPixels;

        int startSide = random.nextInt(4);
        switch (startSide) {
            case 0:
                params.leftMargin = -50;
                params.topMargin = random.nextInt(screenHeight - 100);
                break;
            case 1:
                params.leftMargin = random.nextInt(screenWidth - 100);
                params.topMargin = -50;
                break;
            case 2:
                params.leftMargin = screenWidth + 50;
                params.topMargin = random.nextInt(screenHeight - 100);
                break;
            case 3:
                params.leftMargin = random.nextInt(screenWidth - 100);
                params.topMargin = screenHeight + 50;
                break;
        }

        butterfly.setLayoutParams(params);
        mainLayout.addView(butterfly);
        butterflies.add(butterfly);

        butterfly.postDelayed(new Runnable() {
            @Override
            public void run() {
                animateButterflyFlight(butterfly);
            }
        }, delay);
    }

    private void animateButterflyFlight(final ImageView butterfly) {
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int screenHeight = getResources().getDisplayMetrics().heightPixels;

        float startX = butterfly.getX();
        float startY = butterfly.getY();

        int waypoints = random.nextInt(3) + 3;

        animateButterflyToWaypoint(butterfly, 0, waypoints, startX, startY, screenWidth, screenHeight);
    }

    private void animateButterflyToWaypoint(final ImageView butterfly, final int currentWaypoint,
                                            final int totalWaypoints, final float currentX, final float currentY, final int screenWidth, final int screenHeight) {

        if (currentWaypoint >= totalWaypoints) {
            mainLayout.removeView(butterfly);
            butterflies.remove(butterfly);
            createFlyingButterfly(random.nextInt(3000) + 1000);
            return;
        }

        final float nextX = random.nextInt(screenWidth - 100) + 50;
        final float nextY = random.nextInt(screenHeight - 200) + 100;

        float distance = (float) Math.sqrt(Math.pow(nextX - currentX, 2) + Math.pow(nextY - currentY, 2));
        int duration = (int) (distance * 3) + random.nextInt(1000) + 1000;

        ObjectAnimator moveX = ObjectAnimator.ofFloat(butterfly, "x", nextX);
        ObjectAnimator moveY = ObjectAnimator.ofFloat(butterfly, "y", nextY);

        moveX.setDuration(duration);
        moveY.setDuration(duration);
        moveX.setInterpolator(new AccelerateDecelerateInterpolator());
        moveY.setInterpolator(new AccelerateDecelerateInterpolator());

        ObjectAnimator wingFlap = ObjectAnimator.ofFloat(butterfly, "rotation", 0f, 15f, -15f, 0f);
        wingFlap.setDuration(200);
        wingFlap.setRepeatCount(duration / 200);
        wingFlap.setRepeatMode(ValueAnimator.RESTART);

        ObjectAnimator flutter = ObjectAnimator.ofFloat(butterfly, "translationY",
                butterfly.getTranslationY(), butterfly.getTranslationY() - 20, butterfly.getTranslationY() + 20);
        flutter.setDuration(300);
        flutter.setRepeatCount(duration / 300);
        flutter.setRepeatMode(ValueAnimator.REVERSE);

        ObjectAnimator scale = ObjectAnimator.ofFloat(butterfly, "scaleX", 1f, 1.2f, 0.8f, 1f);
        scale.setDuration(400);
        scale.setRepeatCount(duration / 400);
        scale.setRepeatMode(ValueAnimator.REVERSE);

        moveX.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                animateButterflyToWaypoint(butterfly, currentWaypoint + 1, totalWaypoints,
                        nextX, nextY, screenWidth, screenHeight);
            }
        });

        moveX.start();
        moveY.start();
        wingFlap.start();
        flutter.start();
        scale.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
        }

        stopLeafAnimation();

        for (ImageView butterfly : butterflies) {
            butterfly.clearAnimation();
        }
    }
}