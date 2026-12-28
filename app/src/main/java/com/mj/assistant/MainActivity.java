
package com.mj.assistant;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity {

    LinearLayout messages;
    ScrollView scroll;
    EditText input;

    int blue = Color.rgb(0, 190, 255);
    int dark = Color.rgb(10, 16, 29);
    int panel = Color.rgb(20, 31, 49);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16, 18, 16, 12);
        root.setBackgroundColor(dark);

        TextView title = new TextView(this);
        title.setText("MJ ASSISTANT");
        title.setTextColor(blue);
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, Typeface.BOLD);

        TextView status = new TextView(this);
        status.setText("● SYSTEM ONLINE  |  VERSION 1.5");
        status.setTextColor(Color.LTGRAY);
        status.setTextSize(11);
        status.setGravity(Gravity.CENTER);

        root.addView(title);
        root.addView(status);

        scroll = new ScrollView(this);

        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(5, 15, 5, 15);

        scroll.addView(messages);

        root.addView(scroll,
            new LinearLayout.LayoutParams(
                -1, 0, 1
            )
        );

        addMessage("MJ", "Hello! MJ Assistant 1.5 is online. What can I do for you?");

        input = new EditText(this);
        input.setSingleLine(true);
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);
        input.setHint("Talk to MJ...");
        input.setPadding(14, 12, 14, 12);
        input.setBackground(round(panel));

        root.addView(input);

        Button send = new Button(this);
        send.setText("SEND");
        send.setTextColor(Color.WHITE);
        send.setBackground(round(Color.rgb(0, 110, 190)));

        root.addView(send);

        send.setOnClickListener(v -> sendMessage());

        input.setOnEditorActionListener((v, action, event) -> {
            sendMessage();
            return true;
        });

        setContentView(root);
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
        text.setTextSize(16);
        text.setPadding(12, 10, 12, 10);
        text.setBackground(round(panel));

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);

        params.setMargins(0, 5, 0, 7);
        messages.addView(text, params);

        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    }

    void sendMessage() {
        String message = input.getText().toString().trim();

        if (message.isEmpty()) return;

        addMessage("YOU", message);
        input.setText("");

        String reply = think(message);

        if (reply != null) {
            addMessage("MJ", reply);
        }
    }

    String think(String original) {

        String m = original.toLowerCase(Locale.ROOT).trim();

        if (m.equals("hello") || m.equals("hi") ||
            m.contains("hey mj")) {
            return "Hello! Systems ready. What's the mission?";
        }

        if (m.contains("your name")) {
            return "I am MJ Assistant 1.5. Your futuristic digital assistant!";
        }

        if (m.contains("who made you")) {
            return "I was created as the MJ Assistant project. Pretty cool, right?";
        }

        if (m.contains("how are you")) {
            return "All systems operational. How about you?";
        }

        if (m.contains("time")) {
            return "Current time: " +
                new SimpleDateFormat("hh:mm a", Locale.getDefault())
                .format(new Date());
        }

        if (m.contains("date") || m.contains("today")) {
            return "Today's date: " +
                new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
                .format(new Date());
        }

        if (m.contains("joke")) {
            String[] jokes = {
                "Why did the computer go to the doctor? It had a virus!",
                "Why was the math book sad? It had too many problems.",
                "I told my computer a joke. It couldn't process it!",
                "Why do programmers prefer dark mode? Because light attracts bugs!"
            };
            return random(jokes);
        }

        if (m.contains("roast")) {
            String[] roasts = {
                "Your Wi-Fi has more connection than your brain right now!",
                "Even my loading screen has more patience than you!",
                "You're not slow. You're just running in power-saving mode!"
            };
            return random(roasts);
        }

        if (m.contains("story")) {
            return "A young inventor built a robot called MJ. " +
                "One night, the robot discovered a mysterious signal. " +
                "Together, they began their greatest adventure...";
        }

        if (m.contains("open ")) {
            return openApp(m);
        }

        if (m.contains("calculate ")) {
            return calculate(m.substring(m.indexOf("calculate ") + 10));
        }

        if (m.startsWith("what is ") || m.startsWith("solve ")) {
            String expression = m.startsWith("what is ")
                ? m.substring(8) : m.substring(6);

            return calculate(expression);
        }

        if (isMath(m)) {
            return calculate(m);
        }

        if (m.contains("thank")) {
            return "You're welcome! MJ systems are always ready.";
        }

        if (m.contains("help")) {
            return "Try these commands:\n" +
                "Open YouTube\n" +
                "Open Chrome\n" +
                "Open Camera\n" +
                "Open Wi-Fi\n" +
                "Calculate 25 * 4\n" +
                "Tell me a joke\n" +
                "Roast me\n" +
                "Tell me a story\n" +
                "What time is it?";
        }

        if (m.contains("bye")) {
            return "Goodbye! MJ Assistant going on standby.";
        }

        return "I'm still learning! Try saying 'help' to see my commands.";
    }

    String random(String[] items) {
        return items[new Random().nextInt(items.length)];
    }

    boolean isMath(String m) {
        return m.matches("[0-9.() +*/%-]+") &&
            m.matches(".*[+*/%-].*");
    }

    String calculate(String expression) {
        try {
            double result = new ExpressionParser(expression).parse();

            if (Double.isNaN(result) || Double.isInfinite(result)) {
                return "Invalid calculation.";
            }

            if (result == Math.floor(result)) {
                return "Answer: " + (long) result;
            }

            return "Answer: " + result;

        } catch (Exception e) {
            return "I couldn't calculate that. Example: Calculate 25 * 4";
        }
    }

    String openApp(String m) {

        try {
            if (m.contains("youtube")) {
                Intent i = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://www.youtube.com")
                );
                startActivity(i);
                return "Opening YouTube.";
            }

            if (m.contains("chrome")) {
                return launchPackage("com.android.chrome", "Chrome");
            }

            if (m.contains("camera")) {
                Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                startActivity(i);
                return "Opening Camera.";
            }

            if (m.contains("wifi")) {
                startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
                return "Opening Wi-Fi settings.";
            }

            if (m.contains("settings")) {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
                return "Opening Settings.";
            }

            if (m.contains("calculator")) {
                String[] packages = {
                    "com.google.android.calculator",
                    "com.transsion.calculator",
                    "com.android.calculator2"
                };

                for (String p : packages) {
                    Intent i = getPackageManager()
                        .getLaunchIntentForPackage(p);

                    if (i != null) {
                        startActivity(i);
                        return "Opening Calculator.";
                    }
                }

                return "Calculator app not found on this device.";
            }

            return "I don't know that app yet. Try YouTube, Chrome, Camera, Calculator or Settings.";

        } catch (Exception e) {
            return "I couldn't open that app. Check whether it is installed.";
        }
    }

    String launchPackage(String packageName, String appName) {
        try {
            Intent i = getPackageManager()
                .getLaunchIntentForPackage(packageName);

            if (i == null) return appName + " was not found.";

            startActivity(i);
            return "Opening " + appName + ".";

        } catch (Exception e) {
            return "Couldn't open " + appName + ".";
        }
    }

    static class ExpressionParser {

        String s;
        int pos = -1;
        int ch;

        ExpressionParser(String input) {
            s = input.replace(" ", "");
        }

        void next() {
            ch = (++pos < s.length()) ? s.charAt(pos) : -1;
        }

        boolean eat(int c) {
            while (ch == ' ') next();

            if (ch == c) {
                next();
                return true;
            }

            return false;
        }

        double parse() {
            next();
            double x = expression();

            if (pos < s.length()) {
                throw new RuntimeException("Unexpected character");
            }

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
                else if (eat('%')) x %= factor();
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

                if (!eat(')')) {
                    throw new RuntimeException("Missing bracket");
                }

            } else if ((ch >= '0' && ch <= '9') || ch == '.') {

                while ((ch >= '0' && ch <= '9') || ch == '.') {
                    next();
                }

                x = Double.parseDouble(s.substring(start, pos));

            } else {
                throw new RuntimeException("Number expected");
            }

            return x;
        }
    }
}
