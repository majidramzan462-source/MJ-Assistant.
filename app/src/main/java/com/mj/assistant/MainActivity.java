
package com.mj.assistant;

import android.Manifest;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.widget.*;

import java.util.*;
import java.text.DateFormat;

public class MainActivity extends Activity {

    private TextToSpeech tts;
    private boolean ttsReady = false;
    private EditText input;
    private TextView chat;
    private ScrollView scroll;

    private static final int VOICE_REQUEST = 100;
    private static final int MIC_PERMISSION = 101;

    private final ArrayList<String> conversation = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true;
                tts.setLanguage(Locale.US);
            }
        });

        buildInterface();
    }

    private void buildInterface() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16, 24, 16, 14);
        root.setBackgroundColor(Color.rgb(8, 13, 28));

        TextView heading = new TextView(this);
        heading.setText("MJ ASSISTANT");
        heading.setTextColor(Color.CYAN);
        heading.setTextSize(27);
        heading.setGravity(Gravity.CENTER);
        heading.setTypeface(null, Typeface.BOLD);
        root.addView(heading);

        TextView status = new TextView(this);
        status.setText("VERSION 3.0  |  HYBRID EDITION");
        status.setTextColor(Color.LTGRAY);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 6, 0, 18);
        root.addView(status);

        scroll = new ScrollView(this);
        chat = new TextView(this);
        chat.setTextColor(Color.WHITE);
        chat.setTextSize(16);
        chat.setPadding(12, 12, 12, 12);
        chat.setText(
            "MJ Assistant 3.0\n\n" +
            "Hello! I'm ready for your commands.\n" +
            "Type HELP to explore my features.\n\n"
        );

        scroll.addView(chat);
        root.addView(scroll,
            new LinearLayout.LayoutParams(
                -1, 0, 1
            )
        );

        input = new EditText(this);
        input.setSingleLine(true);
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);
        input.setHint("Ask MJ anything...");
        input.setPadding(12, 12, 12, 12);
        root.addView(input);

        Button send = createButton("SEND");
        Button voice = createButton("🎙 VOICE");
        Button help = createButton("HELP");

        root.addView(send);
        root.addView(voice);
        root.addView(help);

        send.setOnClickListener(v -> {
            String message = input.getText().toString().trim();
            if (!message.isEmpty()) {
                input.setText("");
                respond(message);
            }
        });

        voice.setOnClickListener(v -> startVoice());

        help.setOnClickListener(v ->
            respond("help")
        );

        setContentView(root);
    }

    private Button createButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(Color.WHITE);
        button.setBackgroundColor(Color.rgb(15, 95, 155));
        return button;
    }

    private void addMessage(String sender, String message) {
        chat.append("\n" + sender + ": " + message + "\n");
        scroll.post(() -> scroll.fullScroll(ScrollView.FOCUS_DOWN));
    }

    private void reply(String message) {
        addMessage("MJ", message);

        if (ttsReady && tts != null) {
            tts.speak(
                message,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "mj_reply"
            );
        }
    }

    private void respond(String original) {
        addMessage("YOU", original);

        String m = original.toLowerCase(Locale.ROOT).trim();

        // GREETINGS

        if (matches(m, "hi", "hello", "hey", "salam",
                "assalamualaikum", "aoa")) {

            if (m.contains("salam") || m.equals("aoa")) {
                reply("Wa Alaikum Assalam! Welcome back. What's the mission?");
            } else {
                reply("Hey! MJ Assistant is online. What's happening?");
            }
            return;
        }

        if (m.contains("how are you") ||
                m.contains("kya haal hai")) {
            reply("I'm running smoothly! Tum sunao, kya haal hai?");
            return;
        }

        if (m.contains("good morning")) {
            reply("Good morning! Let's make today productive!");
            return;
        }

        if (m.contains("good night")) {
            reply("Good night! Rest well and keep learning!");
            return;
        }

        if (m.contains("thank you") ||
                m.equals("thanks") || m.equals("shukriya")) {
            reply("You're welcome! Koi baat nahi!");
            return;
        }

        if (m.equals("bye") || m.contains("goodbye")) {
            reply("Goodbye! MJ Assistant standing by.");
            return;
        }

        // IDENTITY

        if (m.contains("your name")) {
            reply("My name is MJ Assistant, your futuristic digital assistant.");
            return;
        }

        if (m.contains("who created you")) {
            reply("I was created by Abdul Majid. MJ Assistant reporting!");
            return;
        }

        if (m.contains("what can you do") || m.equals("help")) {
            showHelp();
            return;
        }

        // TIME AND DATE

        if (m.contains("time")) {
            reply("The current phone time is " +
                DateFormat.getTimeInstance().format(new Date()));
            return;
        }

        if (m.contains("date") || m.contains("today's date")) {
            reply("Today's date is " +
                DateFormat.getDateInstance().format(new Date()));
            return;
        }

        // JOKES

        if (m.contains("joke") || m.contains("mazak")) {
            tellJoke();
            return;
        }

        // ROASTS

        if (m.contains("roast")) {
            tellRoast();
            return;
        }

        // STORIES

        if (m.contains("story") || m.contains("kahani")) {
            tellStory();
            return;
        }

        // MATH

        if (m.startsWith("calculate ")) {
            calculate(original.substring(10).trim());
            return;
        }

        if (m.startsWith("solve ")) {
            calculate(original.substring(6).trim());
            return;
        }

        if (m.startsWith("what is ")) {
            String expression = original.substring(8).trim();
            if (looksLikeMath(expression)) {
                calculate(expression);
                return;
            }
        }

        // INSTAGRAM SEARCH

        if (m.startsWith("open instagram and search ")) {
            String query = original.substring(
                "open instagram and search ".length()
            ).trim();

            searchInstagram(query);
            return;
        }

        if (m.startsWith("search instagram for ")) {
            String query = original.substring(
                "search instagram for ".length()
            ).trim();

            searchInstagram(query);
            return;
        }

        if (m.startsWith("search ") && m.contains(" on instagram")) {
            String query = original.substring(7)
                .replaceAll("(?i)\\s+on instagram", "").trim();

            searchInstagram(query);
            return;
        }

        // YOUTUBE SEARCH

        if (m.startsWith("search youtube for ")) {
            String query = original.substring(
                "search youtube for ".length()
            ).trim();

            searchYouTube(query);
            return;
        }

        // GENERAL WEB SEARCH

        if (m.startsWith("search ")) {
            searchWeb(original.substring(7).trim());
            return;
        }

        if (m.startsWith("find information about ")) {
            searchWeb(original.substring(23).trim());
            return;
        }

        // APP LAUNCHING

        if (m.startsWith("open ")) {
            openApp(original.substring(5).trim());
            return;
        }

        // OFFLINE KNOWLEDGE

        String knowledge = Knowledge.answer(m);

        if (knowledge != null) {
            reply(knowledge);
            return;
        }

        // URDU CONVERSATION

        if (m.contains("mujhe samajh nahi aaya")) {
            reply("Koi baat nahi! Main dobara asaan alfaaz mein samjha sakta hoon.");
            return;
        }

        if (m.contains("tum kya kar rahe ho")) {
            reply("Main tumhare next command ka intezar kar raha hoon!");
            return;
        }

        if (m.contains("mujhe science sikhao")) {
            reply("Science ki branches hain Biology, Physics aur Chemistry. Kis topic se shuru karein?");
            return;
        }

        // FALLBACK

        reply(
            "I don't have an offline answer for that yet. " +
            "Say SEARCH followed by your question to look it up online."
        );
    }

    private boolean matches(String text, String... words) {
        for (String word : words) {
            if (text.equals(word)) return true;
        }
        return false;
    }

    private void showHelp() {
        reply(
            "Here are some commands. " +
            "Say hello, tell me a joke, tell me a story, roast me, " +
            "calculate 25 plus 10, open YouTube, open Instagram, " +
            "search Minecraft, search Instagram for Minecraft, " +
            "or ask me about science, countries and mathematics."
        );
    }

    // JOKE SYSTEM

    private void tellJoke() {
        String[] jokes = {
            "Why did the computer go to the doctor? It had a virus!",
            "Why was the phone wearing glasses? It lost its contacts!",
            "Why did the robot go on holiday? It needed to recharge!",
            "What is a computer's favourite snack? Microchips!",
            "Why was the maths book sad? It had too many problems!",
            "Why did the student eat his homework? The teacher said it was a piece of cake!"
        };

        reply(jokes[new Random().nextInt(jokes.length)]);
    }

    // ROAST SYSTEM

    private void tellRoast() {
        String[] roasts = {
            "Your Wi-Fi has a stronger connection than your brain right now!",
            "You're not lazy. You're on energy-saving mode!",
            "Even Google needs a moment to understand you!",
            "Your homework has started missing you!",
            "Your phone battery works harder than you!",
            "Your loading screen has more patience than your teacher!"
        };

        reply(roasts[new Random().nextInt(roasts.length)]);
    }

    // STORY SYSTEM

    private void tellStory() {
        String[] stories = {
            "Once there was a young inventor who wanted to build a robot. His first attempt failed. His second attempt failed too. But he kept learning. Eventually he built a machine that could help people. He learned that every great invention begins with curiosity and patience.",

            "A small village had a problem. Its water supply was unreliable. A student decided to study science and find a solution. He researched water conservation, learned about filtration and worked with his community. Together they improved their water system. One person's curiosity helped an entire village.",

            "There was a young explorer who wanted to discover the stars. Every night he studied the sky and wrote down what he observed. He learned about planets, galaxies and gravity. His journey taught him that knowledge has no finish line. Every answer creates another interesting question."
        };

        reply(stories[new Random().nextInt(stories.length)]);
    }

    // CALCULATOR

    private boolean looksLikeMath(String expression) {
        return expression.matches("[0-9.()+*/%\\- ]+");
    }

    private void calculate(String expression) {
        try {
            double result = new Calculator(expression).parse();

            if (Double.isNaN(result) || Double.isInfinite(result)) {
                reply("That calculation has no valid result.");
            } else {
                reply("The answer is " + result);
            }

        } catch (Exception e) {
            reply("I couldn't calculate that. Example: calculate 25 + 75");
        }
    }

    // INSTAGRAM SEARCH

    private void searchInstagram(String query) {
        if (query.isEmpty()) {
            reply("What should I search for on Instagram?");
            return;
        }

        try {
            Uri uri = Uri.parse(
                "https://www.instagram.com/explore/search/keyword/?q=" +
                Uri.encode(query)
            );

            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(intent);
            reply("Opening Instagram search for " + query);

        } catch (Exception e) {
            reply("I couldn't open Instagram search.");
        }
    }

    // YOUTUBE SEARCH

    private void searchYouTube(String query) {
        try {
            Uri uri = Uri.parse(
                "https://www.youtube.com/results?search_query=" +
                Uri.encode(query)
            );

            startActivity(new Intent(Intent.ACTION_VIEW, uri));
            reply("Searching YouTube for " + query);

        } catch (Exception e) {
            reply("I couldn't open YouTube search.");
        }
    }

    // GOOGLE SEARCH

    private void searchWeb(String query) {
        if (query.isEmpty()) {
            reply("What should I search for?");
            return;
        }

        try {
            Uri uri = Uri.parse(
                "https://www.google.com/search?q=" +
                Uri.encode(query)
            );

            startActivity(new Intent(Intent.ACTION_VIEW, uri));
            reply("Searching the web for " + query);

        } catch (Exception e) {
            reply("I couldn't open web search.");
        }
    }

    // APP LAUNCHER

    private void openApp(String name) {
        String target = name.toLowerCase(Locale.ROOT);

        if (target.contains("instagram")) target = "instagram";
        if (target.contains("youtube")) target = "youtube";
        if (target.contains("chrome")) target = "chrome";
        if (target.contains("camera")) target = "camera";
        if (target.contains("settings")) target = "settings";
        if (target.contains("whatsapp")) target = "whatsapp";

        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        PackageManager pm = getPackageManager();

        List<ResolveInfo> apps =
            pm.queryIntentActivities(intent, 0);

        for (ResolveInfo app : apps) {
            String label = app.loadLabel(pm).toString()
                .toLowerCase(Locale.ROOT);

            if (label.contains(target)) {
                Intent launch = pm.getLaunchIntentForPackage(
                    app.activityInfo.packageName
                );

                if (launch != null) {
                    startActivity(launch);
                    reply("Opening " + label);
                    return;
                }
            }
        }

        reply("I couldn't find " + name + " on your phone.");
    }

    // VOICE INPUT

    private void startVoice() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                new String[]{Manifest.permission.RECORD_AUDIO},
                MIC_PERMISSION
            );
            return;
        }

        launchRecognition();
    }

    private void launchRecognition() {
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

            startActivityForResult(intent, VOICE_REQUEST);

        } catch (Exception e) {
            reply("Voice recognition is unavailable.");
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

        if (requestCode == MIC_PERMISSION &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            launchRecognition();

        } else if (requestCode == MIC_PERMISSION) {
            reply("Microphone permission was not granted.");
        }
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == VOICE_REQUEST &&
                resultCode == RESULT_OK &&
                data != null) {

            ArrayList<String> results =
                data.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS
                );

            if (results != null && !results.isEmpty()) {
                respond(results.get(0));
            }
        }
    }

    // CALCULATOR ENGINE

    static class Calculator {

        private final String expression;
        private int position = -1;
        private int current;

        Calculator(String expression) {
            this.expression = expression.replace(" ", "");
        }

        private void next() {
            position++;
            current = position < expression.length()
                ? expression.charAt(position) : -1;
        }

        private boolean eat(int character) {
            while (current == ' ') next();

            if (current == character) {
                next();
                return true;
            }

            return false;
        }

        double parse() {
            next();
            double result = expression();

            if (position < expression.length()) {
                throw new RuntimeException("Invalid expression");
            }

            return result;
        }

        private double expression() {
            double result = term();

            while (true) {
                if (eat('+')) {
                    result += term();
                } else if (eat('-')) {
                    result -= term();
                } else {
                    return result;
                }
            }
        }

        private double term() {
            double result = factor();

            while (true) {
                if (eat('*')) {
                    result *= factor();
                } else if (eat('/')) {
                    double divisor = factor();
                    if (divisor == 0) {
                        throw new ArithmeticException("Division by zero");
                    }
                    result /= divisor;
                } else if (eat('%')) {
                    double divi
