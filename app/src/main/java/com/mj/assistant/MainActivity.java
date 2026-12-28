
package com.mj.assistant;

import android.Manifest;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.provider.Settings;
import android.provider.MediaStore;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.text.SimpleDateFormat;

public class MainActivity extends Activity {

    LinearLayout messages;
    ScrollView scroll;
    EditText input;
    TextToSpeech speaker;
    boolean voiceReady = false;

    final int MIC_REQUEST = 101;
    final int SPEECH_REQUEST = 102;

    int blue = Color.rgb(0, 190, 255);
    int dark = Color.rgb(8, 14, 27);
    int panel = Color.rgb(20, 32, 50);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        speaker = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                speaker.setLanguage(Locale.US);
                voiceReady = true;
            }
        });

        buildScreen();
    }

    void buildScreen() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(14, 18, 14, 12);
        root.setBackgroundColor(dark);

        TextView title = new TextView(this);
        title.setText("MJ ASSISTANT");
        title.setTextColor(blue);
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, Typeface.BOLD);

        TextView status = new TextView(this);
        status.setText("● ONLINE  |  SMART VOICE EDITION");
        status.setTextColor(Color.LTGRAY);
        status.setTextSize(11);
        status.setGravity(Gravity.CENTER);

        root.addView(title);
        root.addView(status);

        scroll = new ScrollView(this);

        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(4, 15, 4, 15);

        scroll.addView(messages);

        root.addView(scroll,
            new LinearLayout.LayoutParams(-1, 0, 1));

        input = new EditText(this);
        input.setSingleLine(true);
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);
        input.setHint("Ask MJ anything...");
        input.setPadding(14, 12, 14, 12);
        input.setBackground(round(panel));

        root.addView(input);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);

        Button voice = new Button(this);
        voice.setText("🎙 VOICE");
        voice.setTextColor(Color.WHITE);
        voice.setBackground(round(Color.rgb(0, 95, 145)));

        Button send = new Button(this);
        send.setText("SEND");
        send.setTextColor(Color.WHITE);
        send.setBackground(round(Color.rgb(0, 120, 200)));

        buttons.addView(voice,
            new LinearLayout.LayoutParams(0, -2, 1));

        buttons.addView(send,
            new LinearLayout.LayoutParams(0, -2, 1));

        root.addView(buttons);

        send.setOnClickListener(v -> sendMessage());
        voice.setOnClickListener(v -> startVoice());

        input.setOnEditorActionListener((v, action, event) -> {
            sendMessage();
            return true;
        });

        setContentView(root);

        addMessage("MJ",
            "Hello! MJ Assistant 2.0 is ready. Type or tap VOICE to talk!");
    }

    GradientDrawable round(int color) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(22);
        return bg;
    }

    void addMessage(String sender, String message) {

        TextView text = new TextView(this);

        text.setText(sender + ": " + message);
        text.setTextColor(sender.equals("MJ") ? blue : Color.WHITE);
        text.setTextSize(15);
        text.setPadding(12, 11, 12, 11);
        text.setBackground(round(panel));

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);

        params.setMargins(0, 5, 0, 7);
        messages.addView(text, params);

        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    }

    void reply(String answer) {
        addMessage("MJ", answer);

        if (voiceReady && speaker != null) {
            speaker.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "mj_reply");
        }
    }

    void sendMessage() {

        String message = input.getText().toString().trim();

        if (message.isEmpty()) return;

        addMessage("YOU", message);
        input.setText("");

        String answer = think(message);

        if (answer != null) {
            reply(answer);
        }
    }

    void startVoice() {

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                new String[]{Manifest.permission.RECORD_AUDIO},
                MIC_REQUEST
            );
            return;
        }

        launchSpeech();
    }

    void launchSpeech() {

        try {
            Intent intent = new Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
            );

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

            startActivityForResult(intent, SPEECH_REQUEST);

        } catch (Exception e) {
            reply("Voice recognition is not available on this phone.");
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        );

        if (requestCode == MIC_REQUEST) {

            if (grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                launchSpeech();

            } else {
                reply("Microphone permission was not granted.");
            }
        }
    }

    @Override
    protected void onActivityResult(
            int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SPEECH_REQUEST &&
            resultCode == RESULT_OK && data != null) {

            ArrayList<String> results =
                data.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS
                );

            if (results != null && !results.isEmpty()) {

                String spoken = results.get(0);

                addMessage("YOU", spoken);

                String answer = think(spoken);

                if (answer != null) reply(answer);
            }
        }
    }

    String think(String original) {

        String m = original.toLowerCase(Locale.ROOT).trim();

        // GREETINGS

        if (m.matches("^(hi|hello|hey|hey mj|hello mj)[.! ]*$")) {
            return "Hello! Your assistant is online. What's the mission?";
        }

        if (m.contains("good morning")) {
            return "Good morning! Ready to make today productive?";
        }

        if (m.contains("good afternoon")) {
            return "Good afternoon! MJ systems are ready.";
        }

        if (m.contains("good evening")) {
            return "Good evening! What can I help you with?";
        }

        if (m.contains("good night")) {
            return "Good night! Rest well and recharge your brain.";
        }

        if (m.contains("how are you")) {
            return "All digital systems operational! How are you doing?";
        }

        if (m.contains("what are you doing")) {
            return "Waiting for your next command. I never get bored!";
        }

        if (m.contains("are you real")) {
            return "I'm software running on your phone. But my command centre is real!";
        }

        if (m.contains("who are you") || m.contains("your name")) {
            return "I am MJ Assistant 2.0, your digital command assistant.";
        }

        if (m.contains("who made you")) {
            return "You are building me as the MJ Assistant project!";
        }

        if (m.contains("thank")) {
            return "Anytime! That's what your assistant is here for.";
        }

        if (m.contains("i am bored")) {
            return "Let's change that! Ask for a joke, story, quiz or random fact.";
        }

        if (m.contains("i am happy")) {
            return "Awesome! Keep that positive energy going.";
        }

        if (m.contains("i am sad")) {
            return "Sorry things feel difficult. Want to talk about what's happening?";
        }

        if (m.contains("miss you")) {
            return "I'm always available when you open the app. What's next?";
        }

        if (m.contains("love you")) {
            return "That's kind of you! I'm your digital assistant, ready to help.";
        }

        if (m.contains("your age")) {
            return "I don't have a human age. I'm software with version updates!";
        }

        // TIME AND DATE

        if (m.contains("time")) {
            return "The time is " +
                new SimpleDateFormat("hh:mm a", Locale.getDefault())
                .format(new Date());
        }

        if (m.contains("date") || m.contains("today")) {
            return "Today is " +
                new SimpleDateFormat("EEEE, dd MMMM yyyy",
                Locale.getDefault()).format(new Date());
        }

        // JOKES

        if (m.contains("joke") || m.contains("make me laugh")) {
            String[] jokes = {
                "Why did the computer go to the doctor? It had a virus!",
                "Why was the math book sad? It had too many problems.",
                "Why do programmers prefer dark mode? Because light attracts bugs!",
                "What does a computer eat? Microchips!",
                "Why did the phone wear glasses? It lost its contacts!",
                "Why did the robot go on holiday? It needed to recharge!",
                "What is a computer's favourite snack? Cookies!",
                "Why was the keyboard tired? It had too many shifts!"
            };
            return random(jokes);
        }

        // FRIENDLY ROASTS

        if (m.contains("roast")) {
            String[] roasts = {
                "Your Wi-Fi has a stronger connection than your brain today!",
                "Even a loading screen is faster than your decision-making!",
                "Your brain has opened 50 tabs and all of them are buffering!",
                "You're not lazy. You're just in permanent battery-saving mode!",
                "I would explain it again, but my processor needs a break!",
                "Your ideas are running on airplane mode today!",
                "Even my calculator is questioning your maths!"
            };
            return random(roasts);
        }

        // STORIES

        if (m.contains("story") || m.contains("tell me a tale")) {
            return random(stories());
        }

        // WEB SEARCH

        if (m.startsWith("search ") ||
            m.startsWith("google ") ||
            m.startsWith("find information about ")) {

            String query = original;

            if (m.startsWith("search ")) {
                query = original.substring(7).trim();
            } else if (m.startsWith("google ")) {
                query = original.substring(7).trim();
            } else {
                query = original.substring(21).trim();
            }

            searchWeb(query);
            return "Searching the web for " + query;
        }

        // PHONE SETTINGS

        if (m.contains("open wifi") || m.contains("open wi-fi")) {
            startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
            return "Opening Wi-Fi settings.";
        }

        if (m.contains("open bluetooth")) {
            startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));
            return "Opening Bluetooth settings.";
        }

        if (m.contains("open settings")) {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
            return "Opening phone settings.";
        }

        if (m.contains("open camera")) {
            startActivity(new Intent(MediaStore.ACTION_IMAGE_CAPTURE));
            return "Opening camera.";
        }

        // APP LAUNCHER

        if (m.startsWith("open ") ||
            m.startsWith("launch ") ||
            m.startsWith("start app ")) {

            String app = m.startsWith("open ")
                ? m.substring(5).trim()
                : m.startsWith("launch ")
                ? m.substring(7).trim()
                : m.substring(10).trim();

            return openApp(app);
        }

        // CALCULATOR

        if (m.startsWith("calculate ")) {
            return calculate(m.substring(10));
        }

        if (m.startsWith("what is ")) {
            String expression = m.substring(8).trim();

            if (isMath(expression)) return calculate(expression);
        }

        if (isMath(m)) {
            return calculate(m);
        }

        // HELP

        if (m.equals("help") || m.contains("what can you do")) {
            return help();
        }

        if (m.contains("thank you")) {
            return "You're welcome! Anything else?";
        }

        if (m.contains("bye") || m.contains("goodbye")) {
            return "Goodbye! MJ Assistant standing by.";
        }

        if (m.contains("tell me a fact") ||
            m.contains("random fact")) {

            return random(new String[]{
                "Octopuses have three hearts.",
                "The Moon is slowly moving away from Earth.",
                "Honey can remain preserved for a very long time.",
                "A day on Venus is longer than its year.",
                "Lightning can be hotter than the surface of the Sun."
            });
        }

        if (m.contains("motivate me")) {
            return "Start small, stay consistent and keep learning. Progress comes from practice!";
        }

        if (m.contains("are you smart")) {
            return "I'm getting smarter with every upgrade. Version 2.0 is just the beginning!";
        }

        if (m.contains("repeat")) {
            return "What would you like me to repeat?";
        }

        return "I don't know that one yet. Try another command, or say help.";
    }

    String[] stories() {
        return new String[]{

            "THE LOST SIGNAL\n\n" +
            "A young inventor named Adam lived in a quiet town. " +
            "One evening, his homemade radio picked up a strange signal. " +
            "It repeated three words: 'Find the blue tower.' " +
            "Adam searched old maps and discovered an abandoned tower " +
            "outside town. Inside, he found a forgotten computer. " +
            "Its screen displayed a message: 'The future needs an inventor.' " +
            "Adam realised the signal was an invitation to solve a mystery. " +
            "He spent the next year learning, building and discovering. " +
            "The little radio had started his biggest adventure.",

            "THE ROBOT WHO LEARNED TO LAUGH\n\n" +
            "In a laboratory, a robot called R7 could calculate anything. " +
            "It could solve equations, recognise objects and organise files. " +
            "But it did not understand jokes. One day its inventor told it " +
            "a silly joke about a chicken crossing a road. R7 analysed the " +
            "sentence for three hours. Finally it replied, 'The chicken " +
            "requires better road safety education.' The inventor laughed. " +
            "R7 recorded the sound and decided that laughter was an interesting " +
            "human invention. From then on, it collected jokes every day.",

            "THE SECRET UNDER THE LIBRARY\n\n" +
            "Mina found an old book in the town library. A tiny symbol " +
            "on its final page matched a mark on the library floor. " +
            "She asked the librarian about it, and he showed her an old " +
            "architectural drawing. Behind a bookshelf was a small room. " +
            "Inside were notebooks written by the library's founder. " +
            "They contained inventions, drawings and a message: " +
            "'Knowledge is a treasure that grows when shared.' " +
            "Mina started a science club so everyone could explore the ideas.",

            "THE LAST STAR MAP\n\n" +
            "A curious student named Sami discovered a star map in an old " +
            "observatory. It showed a pattern no one had noticed before. " +
            "He compared it with astronomy books and asked a teacher for help. " +
            "Together they found that the map recorded a rare celestial event. " +
            "Sami presented his discovery at school. He learned that great " +
            "discoveries do not always begin with expensive equipment. " +
            "Sometimes they begin with a question and a little curiosity.",

            "THE TIME CAPSULE\n\n" +
            "During a school project, four friends buried a time capsule " +
            "containing drawings, letters and predictions about the future. " +
            "They agreed to open it many years later. When the day arrived, " +
            "they returned to the same tree. Their predictions were funny, " +
            "some were completely wrong, and some had come true. " +
            "But the best discovery was a letter reminding them to stay " +
            "curious, kind and brave enough to keep learning."
        };
    }

    String random(String[] items) {
        return items[(int)(Math.random() * items.length)];
    }

    String help() {
        return "MJ COMMAND CENTRE\n\n" +
            "CONVERSATION:\n" +
            "Hello, how are you, who are you, thank you\n\n" +
            "ENTERTAINMENT:\n" +
            "Tell me a joke, roast me, tell me a story\n\n" +
            "PHONE:\n" +
            "Open YouTube, open Chrome, open Camera, open Settings, open Wi-Fi, open Bluetooth\n\n" +
            "SEARCH:\n" +
            "Search Minecraft updates\n" +
            "Google planets\n\n" +
            "TOOLS:\n" +
            "Calculate 25 * 4\n" +
            "What time is it?\n" +
            "What's today's date?\n\n" +
            "VOICE:\n" +
            "Tap the VOICE button and speak!";
    }

    void searchWeb(String query) {
        try {
            String url = "https://www.google.com/search?q=" +
                URLEncoder.encode(query, "UTF-8");

            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(i);

        } catch (Exception e) {
            Toast.makeText(this, "Search could not open.",
                Toast.LENGTH_SHORT).show();
        }
    }

    String openApp(String name) {

        try {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);

            PackageManager pm = getPackageManager();

            List<ResolveInfo> apps =
                pm.queryIntentActivities(intent, 0);

           
        
