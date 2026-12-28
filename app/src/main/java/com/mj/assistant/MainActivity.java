
package com.mj.assistant;

import android.app.Activity;
import android.os.Bundle;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.net.Uri;

import java.util.*;

public class MainActivity extends Activity {

    TextToSpeech speaker;
    EditText input;
    TextView chat;
    boolean voiceReady = false;

    final int VOICE_REQUEST = 100;
    final int MIC_PERMISSION = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        speaker = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                voiceReady = true;
                speaker.setLanguage(Locale.US);
            }
        });

        buildScreen();
    }

    void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 25, 18, 15);
        root.setBackgroundColor(Color.rgb(10, 15, 30));

        TextView heading = new TextView(this);
        heading.setText("MJ ASSISTANT");
        heading.setTextSize(27);
        heading.setTextColor(Color.CYAN);
        heading.setGravity(Gravity.CENTER);
        heading.setTypeface(null, Typeface.BOLD);
        root.addView(heading);

        TextView subtitle = new TextView(this);
        subtitle.setText("YOUR FUTURISTIC AI COMPANION");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 5, 0, 20);
        root.addView(subtitle);

        ScrollView scroll = new ScrollView(this);
        chat = new TextView(this);
        chat.setTextColor(Color.WHITE);
        chat.setTextSize(16);
        chat.setPadding(12, 12, 12, 12);
        chat.setText("MJ Assistant 2.0\n\nHello! I'm ready. What can I do for you?\n\n");
        scroll.addView(chat);

        root.addView(scroll, new LinearLayout.LayoutParams(
                -1, 0, 1));

        input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Talk to MJ Assistant...");
        input.setHintTextColor(Color.GRAY);
        input.setTextColor(Color.WHITE);
        input.setPadding(12, 12, 12, 12);
        root.addView(input);

        Button send = makeButton("SEND");
        Button voice = makeButton("🎙 VOICE");

        root.addView(send);
        root.addView(voice);

        send.setOnClickListener(v -> {
            String message = input.getText().toString().trim();
            if (!message.isEmpty()) {
                input.setText("");
                respond(message);
            }
        });

        voice.setOnClickListener(v -> startVoice());

        setContentView(root);
    }

    Button makeButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setBackgroundColor(Color.rgb(20, 90, 150));
        return b;
    }

    void say(String message) {
        chat.append("\nMJ: " + message + "\n");
        if (voiceReady) {
            speaker.speak(message, TextToSpeech.QUEUE_FLUSH,
                    null, "mj_reply");
        }
    }

    void respond(String original) {
        chat.append("\nYOU: " + original + "\n");

        String m = original.toLowerCase(Locale.ROOT).trim();

        if (m.equals("hi") || m.equals("hello") ||
                m.equals("hey")) {
            say("Hello! MJ Assistant is online. What's the mission?");
        }

        else if (m.contains("your name")) {
            say("I'm MJ Assistant, your futuristic AI companion.");
        }

        else if (m.contains("who created you")) {
            say("I was created by Abdul Majid. MJ Assistant reporting!");
        }

        else if (m.contains("how are you")) {
            say("All systems running smoothly. How about you?");
        }

        else if (m.contains("time")) {
            say("The time is " +
                    java.text.DateFormat.getTimeInstance()
                    .format(new Date()));
        }

        else if (m.contains("date")) {
            say("Today's date is " +
                    java.text.DateFormat.getDateInstance()
                    .format(new Date()));
        }

        else if (m.contains("joke")) {
            String[] jokes = {
                "Why did the computer go to the doctor? It had a virus!",
                "Why was the phone wearing glasses? It lost its contacts!",
                "I told my computer a joke. It crashed laughing!",
                "Why did the robot go on holiday? It needed to recharge!"
            };
            say(jokes[new Random().nextInt(jokes.length)]);
        }

        else if (m.contains("roast")) {
            String[] roasts = {
                "Your Wi-Fi has more connection than your brain right now!",
                "You're not lazy. You're on energy-saving mode!",
                "Even Google needs a moment to understand you!",
                "Your homework is waiting. It has started missing you!"
            };
            say(roasts[new Random().nextInt(roasts.length)]);
        }

        else if (m.contains("story")) {
            say("Once there was a young inventor who dreamed of building an intelligent robot. Every day he learned something new. His first invention failed, his second had bugs, and his third finally worked. He discovered that great inventions are not built in one day. They are built through patience, practice and curiosity. And that inventor was just getting started.");
        }

        else if (m.equals("help") || m.contains("what can you do")) {
            say("I can tell jokes, tell stories, roast you playfully, calculate simple sums, tell the time, search the web and open apps. Try saying open YouTube.");
        }

        else if (m.startsWith("open ")) {
            openApp(original.substring(5).trim());
        }

        else if (m.startsWith("search ")) {
            searchWeb(original.substring(7).trim());
        }

        else if (m.startsWith("find information about ")) {
            searchWeb(original.substring(23).trim());
        }

        else if (m.startsWith("calculate ")) {
            calculate(original.substring(10).trim());
        }

        else if (m.startsWith("what is ")) {
            String expression = original.substring(8).trim();
            calculate(expression);
        }

        else if (m.contains("thank you") || m.equals("thanks")) {
            say("You're welcome! MJ Assistant at your service.");
        }

        else if (m.contains("bye")) {
            say("Goodbye! Keep learning and building!");
        }

        else {
            say("I'm still learning that command. Try saying help to see what I can do.");
        }
    }

    void startVoice() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    MIC_PERMISSION);
            return;
        }

        launchVoiceRecognition();
    }

    void launchVoiceRecognition() {
        try {
            Intent intent = new Intent(
                    RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE,
                    Locale.getDefault());
            intent.putExtra(
                    RecognizerIntent.EXTRA_PROMPT,
                    "Speak to MJ Assistant");

            startActivityForResult(intent, VOICE_REQUEST);
        } catch (Exception e) {
            say("Voice recognition is not available on this phone.");
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
            String[] permissions, int[] results) {
        super.onRequestPermissionsResult(
                requestCode, permissions, results);

        if (requestCode == MIC_PERMISSION &&
                results.length > 0 &&
                results[0] == PackageManager.PERMISSION_GRANTED) {
            launchVoiceRecognition();
        } else if (requestCode == MIC_PERMISSION) {
            say("Microphone permission was not granted.");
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
                            RecognizerIntent.EXTRA_RESULTS);

            if (results != null && !results.isEmpty()) {
                respond(results.get(0));
            }
        }
    }

    void openApp(String name) {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        PackageManager pm = getPackageManager();
        List<ResolveInfo> apps =
                pm.queryIntentActivities(intent, 0);

        for (ResolveInfo app : apps) {
            String label = app.loadLabel(pm).toString();

            if (label.equalsIgnoreCase(name) ||
                    label.toLowerCase(Locale.ROOT)
                    .contains(name.toLowerCase(Locale.ROOT))) {

                Intent launch = pm.getLaunchIntentForPackage(
                        app.activityInfo.packageName);

                if (launch != null) {
                    startActivity(launch);
                    say("Opening " + label);
                    return;
                }
            }
        }

        say("I couldn't find that app on your phone.");
    }

    void searchWeb(String query) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/search?q=" +
                    Uri.encode(query)));
            startActivity(intent);
            say("Searching the web for " + query);
        } catch (Exception e) {
            say("I couldn't open web search.");
        }
    }

    void calculate(String expression) {
        try {
            double result = new Calculator(expression).parse();
            say("The answer is " + result);
        } catch (Exception e) {
            say("I couldn't calculate that. Try something like calculate 25 + 5.");
        }
    }

    static class Calculator {
        String s;
        int pos = -1;
        int ch;

        Calculator(String expression) {
            s = expression.replace(" ", "");
        }

        void nextChar() {
            ch = (++pos < s.length()) ? s.charAt(pos) : -1;
        }

        boolean eat(int charToEat) {
            while (ch == ' ') nextChar();
            if (ch == charToEat) {
                nextChar();
                return true;
            }
            return false;
        }

        double parse() {
            nextChar();
            double x = expression();
            if (pos < s.length()) throw new RuntimeException();
            return x;
        }

        double expression() {
            double x = term();
            while (true) {
                if (eat('+')) x += term();
                else if (eat('-')) x -= term();
                else return x;
            }
        }

        double term() {
            double x = factor();
            while (true) {
                if (eat('*')) x *= factor();
                else if (eat('/')) x /= factor();
                else return x;
            }
        }

        double factor() {
            if (eat('+')) return factor();
            if (eat('-')) return -factor();

            double x;
            int start = pos;

            if (eat('(')) {
                x = expression();
                if (!eat(')')) throw new RuntimeException();
            } else {
                while ((ch >= '0' && ch <= '9') || ch == '.') {
                    nextChar();
                }
                if (start == pos) throw new RuntimeException();
                x = Double.parseDouble(s.substring(start, pos));
            }
            return x;
        }
    }

    @Override
    protected void onDestroy() {
        if (speaker != null) {
            speaker.stop();
            speaker.shutdown();
        }
        super.onDestroy();
    }
}
