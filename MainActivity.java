package com.isvirtualvoice.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {
    private static final int PICK_AUDIO = 1001;
    private MediaPlayer player;
    private TextView fileLabel;
    private TextView statusLabel;
    private Uri selectedAudio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildScreen();
        updateShizukuStatus();
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(24), dp(38), dp(24), dp(24));
        root.setBackgroundColor(Color.rgb(14, 12, 25));

        TextView title = new TextView(this);
        title.setText("IS VIRTUAL VOICE");
        title.setTextColor(Color.WHITE);
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, 1);
        root.addView(title, matchWrap());

        TextView subtitle = new TextView(this);
        subtitle.setText("Audio Player • Version 1.0");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(14);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subParams = matchWrap();
        subParams.topMargin = dp(8);
        subParams.bottomMargin = dp(34);
        root.addView(subtitle, subParams);

        fileLabel = new TextView(this);
        fileLabel.setText("কোনো অডিও ফাইল নির্বাচন করা হয়নি");
        fileLabel.setTextColor(Color.WHITE);
        fileLabel.setTextSize(16);
        fileLabel.setGravity(Gravity.CENTER);
        fileLabel.setPadding(dp(12), dp(18), dp(12), dp(18));
        fileLabel.setBackgroundColor(Color.rgb(36, 30, 57));
        root.addView(fileLabel, matchWrap());

        Button importButton = makeButton("অডিও ফাইল নির্বাচন করুন");
        importButton.setOnClickListener(v -> chooseAudio());
        addButton(root, importButton);

        Button playButton = makeButton("PLAY");
        playButton.setOnClickListener(v -> playAudio());
        addButton(root, playButton);

        Button pauseButton = makeButton("PAUSE");
        pauseButton.setOnClickListener(v -> pauseAudio());
        addButton(root, pauseButton);

        Button stopButton = makeButton("STOP");
        stopButton.setOnClickListener(v -> stopAudio());
        addButton(root, stopButton);

        statusLabel = new TextView(this);
        statusLabel.setTextColor(Color.rgb(190, 170, 255));
        statusLabel.setTextSize(14);
        statusLabel.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusParams = matchWrap();
        statusParams.topMargin = dp(28);
        root.addView(statusLabel, statusParams);

        TextView note = new TextView(this);
        note.setText("নোট: এই অ্যাপের অডিও অন্য অ্যাপের মাইক্রোফোনে পাঠায় না।");
        note.setTextColor(Color.GRAY);
        note.setTextSize(12);
        note.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams noteParams = matchWrap();
        noteParams.topMargin = dp(18);
        root.addView(note, noteParams);

        setContentView(root);
    }

    private void chooseAudio() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("audio/*");
        startActivityForResult(intent, PICK_AUDIO);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_AUDIO && resultCode == RESULT_OK && data != null) {
            selectedAudio = data.getData();
            if (selectedAudio != null) {
                getContentResolver().takePersistableUriPermission(
                    selectedAudio, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                String name = selectedAudio.getLastPathSegment();
                fileLabel.setText(name == null ? "অডিও ফাইল নির্বাচিত হয়েছে" : name);
                releasePlayer();
                Toast.makeText(this, "অডিও ফাইল নির্বাচন হয়েছে", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void playAudio() {
        if (selectedAudio == null) {
            Toast.makeText(this, "আগে একটি অডিও ফাইল নির্বাচন করুন", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            if (player == null) {
                player = new MediaPlayer();
                player.setDataSource(this, selectedAudio);
                player.setOnPreparedListener(mp -> mp.start());
                player.setOnErrorListener((mp, what, extra) -> {
                    Toast.makeText(this, "অডিও চালানো যায়নি", Toast.LENGTH_SHORT).show();
                    releasePlayer();
                    return true;
                });
                player.prepareAsync();
            } else if (!player.isPlaying()) {
                player.start();
            }
        } catch (Exception e) {
            Toast.makeText(this, "অডিও চালাতে সমস্যা হয়েছে", Toast.LENGTH_SHORT).show();
            releasePlayer();
        }
    }

    private void pauseAudio() {
        if (player != null && player.isPlaying()) player.pause();
    }

    private void stopAudio() {
        if (player != null) {
            try { player.stop(); } catch (IllegalStateException ignored) { }
            releasePlayer();
        }
    }

    private void releasePlayer() {
        if (player != null) {
            try { player.release(); } catch (Exception ignored) { }
            player = null;
        }
    }

    private void updateShizukuStatus() {
        boolean running;
        try { running = Shizuku.pingBinder(); }
        catch (Exception e) { running = false; }
        statusLabel.setText(running ? "Shizuku service: Connected" : "Shizuku service: Not connected");
    }

    private Button makeButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(Color.WHITE);
        button.setAllCaps(false);
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(104, 65, 190)));
        return button;
    }

    private void addButton(LinearLayout root, Button button) {
        LinearLayout.LayoutParams params = matchWrap();
        params.topMargin = dp(12);
        root.addView(button, params);
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onDestroy() {
        releasePlayer();
        super.onDestroy();
    }
}
