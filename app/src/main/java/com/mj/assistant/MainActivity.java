
package com.mj.assistant;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.net.Uri;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MainActivity extends Activity {

    LinearLayout root, chat;
    EditText input;
    ScrollView scroll;
    TextToSpeech tts;
    boolean ttsReady = false;

    static final int VOICE_REQUEST = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        buildInterface();

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.ENGLISH);
                ttsReady = true;
            }
        });

        addMessage("MJ Assistant", "Hello! I'm MJ Assistant 5.0. Ask me something!");
    }

    void buildInterface() {

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16, 16, 16, 12);
        root.setBackgroundColor(Color.rgb(15, 18, 30));

        TextView title = new TextView(this);
        title.setText("MJ ASSISTANT");
        title.setTextSize(25);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        title.setPadding(8, 12, 8, 12);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Your personal offline-first assistant");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle);

        scroll = new ScrollView(this);

        chat = new LinearLayout(this);
        chat.setOrientation(LinearLayout.VERTICAL);
        chat.setPadding(4, 12, 4, 12);

        scroll.addView(chat);

        root.addView(scroll, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

        input = new EditText(this);
        input.setSingleLine(false);
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);
        input.setHint("Ask MJ Assistant...");
        input.setPadding(12, 12, 12, 12);
        root.addView(input);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);

        Button send = new Button(this);
        send.setText("SEND");
        buttons.addView(send, new LinearLayout.LayoutParams(0, -2, 1));

        Button voice = new Button(this);
        voice.setText("VOICE");
        buttons.addView(voice, new LinearLayout.LayoutParams(0, -2, 1));

        Button help = new Button(this);
        help.setText("HELP");
        buttons.addView(help, new LinearLayout.LayoutParams(0, -2, 1));

        root.addView(buttons);

        LinearLayout backgroundButtons = new LinearLayout(this);

        Button start = new Button(this);
        start.setText("START BACKGROUND");
        backgroundButtons.addView(start,
            new LinearLayout.LayoutParams(0, -2, 1));

        Button stop = new Button(this);
        stop.setText("STOP");
        backgroundButtons.addView(stop,
            new LinearLayout.LayoutParams(0, -2, 1));

        root.addView(backgroundButtons);

        setContentView(root);

        send.setOnClickListener(v -> sendMessage());

        voice.setOnClickListener(v -> startVoice());

        help.setOnClickListener(v -> showHelp());

        start.setOnClickListener(v -> {
            Intent service = new Intent(this, AssistantService.class);
            service.setAction("START");
            if (android.os.Build.VERSION.SDK_INT >= 26)
                startForegroundService(service);
            else
                startService(service);

            addMessage("MJ Assistant",
                "Background mode started. Use its notification to talk.");
        });

        stop.setOnClickListener(v -> {
            Intent service = new Intent(this, AssistantService.class);
            service.setAction("STOP");
            startService(service);
            addMessage("MJ Assistant", "Background mode stopped.");
        });
    }

    void sendMessage() {
        String message = input.getText().toString().trim();

        if (message.isEmpty()) return;

        input.setText("");
        addMessage("You", message);

        String answer = respond(message);

        addMessage("MJ Assistant", answer);
        speak(answer);
    }

    String respond(String message) {

        String q = message.toLowerCase(Locale.ROOT).trim();

        if (q.matches("hi|hello|hey|salam|assalamualaikum")) {
            return "Hello! How can I help you today?";
        }

        if (q.contains("your name")) {
            return "My name is MJ Assistant!";
        }

        if (q.contains("who made you") || q.contains("who created you")) {
            return "I was created as the MJ Assistant project.";
        }

        if (q.contains("how are you")) {
            return "I'm ready to help! What would you like to learn?";
        }

        if (q.contains("time")) {
            return "The time is " +
                new SimpleDateFormat("hh:mm a",
                Locale.getDefault()).format(new Date());
        }

        if (q.contains("date") || q.contains("today")) {
            return "Today's date is " +
                new SimpleDateFormat("dd MMMM yyyy",
                Locale.getDefault()).format(new Date());
        }

        if (q.contains("joke")) {
            return JokesData.random();
        }

        if (q.contains("story")) {
            return StoriesData.random();
        }

        if (q.contains("roast")) {
            return RoastsData.random();
        }

        if (q.startsWith("search ")) {
            String search = message.substring(7).trim();
            openWebSearch(search);
            return "Opening a web search for: " + search;
        }

        if (q.startsWith("google ")) {
            String search = message.substring(7).trim();
            openWebSearch(search);
            return "Searching Google for: " + search;
        }

        if (q.startsWith("youtube ")) {
            String search = message.substring(8).trim();
            openYouTube(search);
            return "Searching YouTube for: " + search;
        }

        if (q.startsWith("open ")) {
            String app = message.substring(5).trim();
            return openApp(app);
        }

        if (q.equals("help")) {
            return "Try: tell me a joke, tell me a story, roast me, what time is it, search space, YouTube Minecraft, or open Chrome.";
        }

        String knowledge = Knowledge.answer(q);

        if (knowledge != null) return knowledge;

        return "I don't know that answer yet. Try asking another question or use 'search' followed by your topic.";
    }

    void addMessage(String sender, String message) {

        TextView text = new TextView(this);

        text.setText(sender + "\n" + message);
        text.setTextSize(16);
        text.setTextColor(Color.WHITE);
        text.setPadding(14, 12, 14, 12);
        text.setBackgroundColor(
            sender.equals("You")
            ? Color.rgb(35, 75, 130)
            : Color.rgb(40, 45, 65)
        );

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);

        params.setMargins(0, 6, 0, 6);

        chat.addView(text, params);

        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    }

    void speak(String text) {
        if (ttsReady) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "MJ_REPLY");
        }
    }

    void startVoice() {

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE,
            Locale.getDefault()
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_PROMPT,
            "Speak to MJ Assistant"
        );

        try {
            startActivityForResult(intent, VOICE_REQUEST);
        } catch (Exception e) {
            addMessage("MJ Assistant",
                "Voice recognition is not available on this device.");
        }
    }

    @Override
    protected void onActivityResult(int requestCode,
        int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == VOICE_REQUEST &&
            resultCode == RESULT_OK && data != null) {

            ArrayList<String> results =
                data.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS
                );

            if (results != null && !results.isEmpty()) {
                input.setText(results.get(0));
                sendMessage();
            }
        }
    }

    String openApp(String name) {

        PackageManager pm = getPackageManager();
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<android.content.pm.ResolveInfo> apps =
            pm.queryIntentActivities(intent, 0);

        for (android.content.pm.ResolveInfo app : apps) {

            String label = app.loadLabel(pm).toString();

            if (label.toLowerCase(Locale.ROOT)
                .contains(name.toLowerCase(Locale.ROOT))) {

                Intent launch = pm.getLaunchIntentForPackage(
                    app.activityInfo.packageName
                );

                if (launch != null) {
                    startActivity(launch);
                    return "Opening " + label + ".";
                }
            }
        }

        return "I couldn't find an installed app named " + name + ".";
    }

    void openWebSearch(String query) {
        String url = "https://www.google.com/search?q=" +
            Uri.encode(query);
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    void openYouTube(String query) {
        String url = "https://www.youtube.com/results?search_query=" +
            Uri.encode(query);
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    void showHelp() {
        addMessage("MJ Assistant",
            "I can chat, tell jokes and stories, roast playfully, open apps, search the web, and answer topics from my knowledge files.");
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
