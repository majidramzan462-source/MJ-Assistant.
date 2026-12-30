
package com.mj.assistant;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Build;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.util.*;
import java.text.SimpleDateFormat;

public class MainActivity extends Activity {

    LinearLayout root, chatLayout;
    ScrollView scrollView;
    EditText input;
    TextToSpeech tts;
    boolean speechReady = false;

    final int VOICE_REQUEST = 101;
    final int BG_REQUEST = 102;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildInterface();

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                speechReady = true;
                tts.setLanguage(Locale.US);
            }
        });

        addMessage("MJ Assistant", "Hello! I am MJ Assistant 3.0. How can I help?");
    }

    void buildInterface() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16, 16, 16, 12);
        root.setBackgroundColor(Color.rgb(12, 16, 29));

        TextView title = new TextView(this);
        title.setText("MJ ASSISTANT");
        title.setTextColor(Color.rgb(0, 220, 255));
        title.setTextSize(27);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView version = new TextView(this);
        version.setText("VERSION 3.0 | OFFLINE + WEB");
        version.setTextColor(Color.LTGRAY);
        version.setGravity(Gravity.CENTER);
        version.setTextSize(12);
        root.addView(version);

        scrollView = new ScrollView(this);
        LinearLayout.LayoutParams scrollParams =
            new LinearLayout.LayoutParams(-1, 0, 1);

        chatLayout = new LinearLayout(this);
        chatLayout.setOrientation(LinearLayout.VERTICAL);
        chatLayout.setPadding(4, 12, 4, 12);
        scrollView.addView(chatLayout);
        root.addView(scrollView, scrollParams);

        input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Ask MJ Assistant...");
        input.setHintTextColor(Color.GRAY);
        input.setTextColor(Color.WHITE);
        input.setBackgroundColor(Color.rgb(35, 42, 58));
        root.addView(input);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);

        Button send = makeButton("SEND");
        Button voice = makeButton("VOICE");
        Button help = makeButton("HELP");

        buttons.addView(send, new LinearLayout.LayoutParams(0, -2, 1));
        buttons.addView(voice, new LinearLayout.LayoutParams(0, -2, 1));
        buttons.addView(help, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(buttons);

        Button background = makeButton("START BACKGROUND MODE");
        root.addView(background);

        Button stop = makeButton("STOP BACKGROUND MODE");
        root.addView(stop);

        send.setOnClickListener(v -> sendMessage());
        voice.setOnClickListener(v -> startVoice());
        help.setOnClickListener(v -> showHelp());

        background.setOnClickListener(v -> startBackground());
        stop.setOnClickListener(v -> stopBackground());

        setContentView(root);
    }

    Button makeButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(Color.WHITE);
        button.setBackgroundColor(Color.rgb(22, 105, 160));
        return button;
    }

    void addMessage(String sender, String message) {
        TextView text = new TextView(this);
        text.setText(sender + "\n" + message);
        text.setTextColor(Color.WHITE);
        text.setTextSize(15);
        text.setPadding(12, 10, 12, 10);
        text.setBackgroundColor(
            sender.equals("You")
                ? Color.rgb(35, 65, 90)
                : Color.rgb(32, 39, 56)
        );

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 5, 0, 5);
        chatLayout.addView(text, params);

        scrollView.post(() ->
            scrollView.fullScroll(View.FOCUS_DOWN)
        );
    }

    void sendMessage() {
        String message = input.getText().toString().trim();

        if (message.isEmpty()) return;

        addMessage("You", message);
        input.setText("");

        String answer = respond(message);
        addMessage("MJ Assistant", answer);
        speak(answer);
    }

    String respond(String message) {
        String q = message.toLowerCase(Locale.ROOT).trim();

        if (q.matches("hi|hello|hey|salam|aoa|assalamualaikum")) {
            return "Hello! MJ Assistant is ready. What are we learning today?";
        }

        if (q.contains("how are you")) {
            return "I am operating normally! How can I help?";
        }

        if (q.contains("good morning")) return "Good morning! Have a great day!";
        if (q.contains("good night")) return "Good night! Rest well.";
        if (q.contains("thank")) return "You're welcome!";
        if (q.equals("bye")) return "Goodbye! See you next time.";

        if (q.contains("your name")) return "I am MJ Assistant 3.0.";
        if (q.contains("who made you") || q.contains("your creator"))
            return "I was created as the MJ Assistant project by Abdul Majid.";

        if (q.equals("help") || q.contains("what can you do"))
            return helpText();

        if (q.contains("time")) {
            return "Current time: " +
                new SimpleDateFormat("hh:mm a", Locale.getDefault())
                    .format(new Date());
        }

        if (q.contains("date") || q.contains("today's date")) {
            return "Today's date: " +
                new SimpleDateFormat("EEEE, dd MMMM yyyy",
                    Locale.getDefault()).format(new Date());
        }

        if (q.contains("joke")) {
            String[] jokes = {
                "Why did the computer go to the doctor? It had a virus!",
                "Why was the math book sad? It had too many problems!",
                "What do computers eat? Microchips!",
                "Why did the phone wear glasses? It lost its contacts!"
            };
            return random(jokes);
        }

        if (q.contains("roast")) {
            String[] roasts = {
                "Your Wi-Fi has more connection than your brain today!",
                "You are still buffering!",
                "Even a calculator needs time to understand you!"
            };
            return random(roasts);
        }

        if (q.contains("story")) {
            return "Once there was a curious student who wanted to build an AI assistant. " +
                "Every day he learned something new. One day, his small project became " +
                "a powerful learning tool. The lesson? Big projects start with small steps.";
        }

        if (q.startsWith("calculate ") || q.startsWith("solve ")) {
            String expression = q.startsWith("calculate ")
                ? q.substring(10) : q.substring(6);

            try {
                double result = new Calculator(expression).parse();
                return "Answer: " + result;
            } catch (Exception e) {
                return "I couldn't understand that calculation. Try: calculate 25 * 4";
            }
        }

        if (q.startsWith("open ")) {
            String app = q.substring(5).trim();

            if (app.startsWith("website ")) {
                String site = app.substring(8).trim();
                if (!site.startsWith("http")) site = "https://" + site;
                openUrl(site);
                return "Opening website: " + site;
            }

            return openApp(app);
        }

        if (q.startsWith("search instagram for ")) {
            String term = q.substring(21).trim();
            openUrl("https://www.instagram.com/explore/search/keyword/?q="
                + Uri.encode(term));
            return "Opening Instagram search in your browser.";
        }

        if (q.startsWith("search youtube for ")) {
            String term = q.substring(19).trim();
            openUrl("https://www.youtube.com/results?search_query="
                + Uri.encode(term));
            return "Searching YouTube for " + term;
        }

        if (q.startsWith("search ")) {
            String term = q.substring(7).trim();
            openUrl("https://www.google.com/search?q=" + Uri.encode(term));
            return "Searching the web for " + term;
        }

        if (q.startsWith("who is ") || q.startsWith("latest ")) {
            openUrl("https://www.google.com/search?q=" + Uri.encode(message));
            return "I opened a web search for the latest information.";
        }

        String knowledge = Knowledge.answer(q);
        if (knowledge != null) return knowledge;

        if (q.startsWith("what is ")) {
            String topic = q.substring(8).trim();
            String answer = Knowledge.answer(topic);
            if (answer != null) return answer;
        }

        return "I don't have that answer in my offline knowledge yet. " +
            "Try asking a simpler question or type 'search " + message + "' " +
            "to look it up online.";
    }

    String helpText() {
        return "I can help with:\n" +
            "• Greetings and conversation\n" +
            "• Jokes, roasts and stories\n" +
            "• General knowledge and science\n" +
            "• Basic mathematics\n" +
            "• Time and date\n" +
            "• Opening installed apps\n" +
            "• Browser and YouTube searches\n" +
            "• Voice input and spoken replies\n" +
            "• Background service notification\n\n" +
            "Try: What is gravity?\n" +
            "Try: calculate 50 * 20\n" +
            "Try: search Pakistan history";
    }

    void showHelp() {
        addMessage("MJ Assistant", helpText());
    }

    void openUrl(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            addMessage("MJ Assistant", "Unable to open this link.");
        }
    }

    String openApp(String name) {
        PackageManager pm = getPackageManager();
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<android.content.pm.ResolveInfo> apps =
            pm.queryIntentActivities(intent, 0);

        for (android.content.pm.ResolveInfo app : apps) {
            String label = app.loadLabel(pm).toString().toLowerCase();

            if (label.contains(name.toLowerCase())) {
                Intent launch = pm.getLaunchIntentForPackage(
                    app.activityInfo.packageName
                );

                if (launch != null) {
                    startActivity(launch);
                    return "Opening " + app.loadLabel(pm);
                }
            }
        }

        return "I couldn't find that installed app.";
    }

    void startVoice() {
        try {
            Intent intent =
                new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);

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
            addMessage("MJ Assistant", "Voice recognition is unavailable.");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode,
                                    Intent data) {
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

    void speak(String message) {
        if (speechReady && tts != null) {
            tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "MJ_REPLY");
        }
    }

    void startBackground() {
        try {
            Intent intent = new Intent(this, AssistantService.class);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent);
            } else {
                startService(intent);
            }

            addMessage("MJ Assistant", "Background service started.");
        } catch (Exception e) {
            addMessage("MJ Assistant", "Could not start background service.");
        }
    }

    void stopBackground() {
        stopService(new Intent(this, AssistantService.class));
        addMessage("MJ Assistant", "Background service stopped.");
    }

    String random(String[] values) {
        return values[new Random().nextInt(values.length)];
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }

    static class Knowledge {

        static HashMap<String, String> facts = new HashMap<>();

        static {
            facts.put("capital of pakistan", "The capital of Pakistan is Islamabad.");
            facts.put("capital of india", "The capital of India is New Delhi.");
            facts.put("capital of japan", "The capital of Japan is Tokyo.");
            facts.put("capital of china", "The capital of China is Beijing.");
            facts.put("capital of france", "The capital of France is Paris.");
            facts.put("capital of turkey", "The capital of Turkey is Ankara.");
            facts.put("capital of saudi arabia", "The capital of Saudi Arabia is Riyadh.");
            facts.put("capital of united kingdom", "The capital of the UK is London.");
            facts.put("capital of australia", "The capital of Australia is Canberra.");
            facts.put("capital of usa", "The capital of the USA is Washington, D.C.");

            facts.put("currency of pakistan", "The currency of Pakistan is the Pakistani Rupee.");
            facts.put("currency of india", "The currency of India is the Indian Rupee.");
            facts.put("currency of japan", "The currency of Japan is the Yen.");
            facts.put("currency of usa", "The currency of the USA is the US Dollar.");
            facts.put("currency of china", "The currency of China is the Renminbi (yuan).");

            facts.put("founder of pakistan", "Quaid-e-Azam Muhammad Ali Jinnah is regarded as the founder of Pakistan.");
            facts.put("largest ocean", "The Pacific Ocean is the largest ocean.");
            facts.put("largest planet", "Jupiter is the largest planet in our solar system.");
            facts.put("smallest planet", "Mercury is the smallest planet in our solar system.");
            facts.put("red planet", "Mars is known as the Red Planet.");
            facts.put("planets", "There are eight recognized planets in our solar system.");

            facts.put("human heart", "The human heart pumps blood throughout the body.");
            facts.put("photosynthesis", "Photosynthesis is the process by which plants use light energy to make food.");
            facts.put("gravity", "Gravity is the force of attraction between objects that have mass.");
            facts.put("mitochondria", "Mitochondria help produce usable energy inside cells.");
            facts.put("atom", "An atom is a basic unit of an element.");
            facts.put("cell", "A cell is the basic structural and functional unit of life.");
            facts.put("biology", "Biology is the scientific study of living organisms.");
            facts.put("physics", "Physics studies matter, energy, motion and forces.");
            facts.put("chemistry", "Chemistry studies substances and how they change.");
            facts.put("astronomy", "Astronomy studies objects and phenomena in space.");

            facts.put("water formula", "The chemical formula of water is H2O.");
            facts.put("speed of light", "Light travels in a vacuum at about 300,000 kilometres per second.");
            facts.put("boiling point of water", "At standard atmospheric pressure, water boils at 100°C.");
            facts.put("freezing point of water", "At standard atmospheric pressure, water freezes at 0°C.");

            facts.put("newton", "Isaac Newton was a scientist known for his laws of motion and universal gravitation.");
            facts.put("first man on moon", "Neil Armstrong was the first person to walk on the Moon.");
            facts.put("telephone inventor", "Alexander Graham Bell is commonly credited with inventing the telephone.");

            facts.put("noun", "A noun is a word that names a person, place, thing or idea.");
            facts.put("verb", "A verb expresses an action or state.");
            facts.put("adjective", "An adjective describes a noun.");
            facts.put("pronoun", "A pronoun is used instead of a noun.");
            facts.put("percentage", "Percentage means a number expressed out of 100.");
            facts.put("integer", "An integer is a whole number, its negative, or zero.");
            facts.put("fraction", "A fraction represents part of a whole.");
            facts.put("democracy", "Democracy is a system in which people participate in choosing their government.");
        }

        static String answer(String q) {
            q = q.toLowerCase(Locale.ROOT).trim();

            if (facts.containsKey(q)) return facts.get(q);

            for (String key : facts.keySet()) {
                if (q.equals("what is " + key) ||
                    q.equals("tell me about " + key) ||
                    q.equals(key + " meaning")) {
                    return facts.get(key);
                }
            }

            return null;
        }
    }

    static class Calculator {

        String expression;
        int position = -1;
        int current;

        Calculator(String expression) {
            this.expression = expression.replace(" ", "");
        }

        void next() {
            current = (++position < expression.length())
                ? expression.charAt(position) : -1;
        }

        boolean eat(int character) {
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
                throw new RuntimeException("Unexpected character");
            }

            return result;
        }

        double expression() {
            double result = term();

            while (true) {
                if (eat('+')) result += term();
                else if (eat('-')) result -= term();
                else return result;
            }
        }

        double term() {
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
                    double divisor = factor();
                    if (divisor == 0) {
                        throw new ArithmeticException("Division by zero");
                    }
                    result %= divisor;
                } else {
                    return result;
                }
            }
        }

        double factor() {
            if (eat('+')) return factor();
            if (eat('-')) return -factor();

            double result;
            int start = position;

            if (eat('(')) {
                result = expression();
                if (!eat(')')) {
                    throw new RuntimeException("Missing closing bracket");
                }
            } else if ((current >= '0' && current <= '9')
                    || current == '.') {

                while ((current >= '0' && current <= '9')
                        || current == '.') {
                    next();
                }

                result = Double.parseDouble(
                    expression.substring(start, position)
                );
            } else {
                throw new RuntimeException("Number expected");
            }

            return result;
        }
    }
}

