package com.mj.assistant;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

    TextView chat;
    EditText input;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(20, 20, 20, 20);

        TextView title = new TextView(this);
        title.setText("MJ ASSISTANT");
        title.setTextSize(25);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        ScrollView scroll = new ScrollView(this);
        chat = new TextView(this);
        chat.setText("MJ: Hello! I am MJ Assistant.\n");
        chat.setTextSize(17);
        chat.setPadding(10, 20, 10, 20);

        scroll.addView(chat);

        layout.addView(scroll,
            new LinearLayout.LayoutParams(
                -1, 0, 1
            )
        );

        input = new EditText(this);
        input.setHint("Type your message...");
        layout.addView(input);

        Button send = new Button(this);
        send.setText("SEND");
        layout.addView(send);

        send.setOnClickListener(v -> {
            String message = input.getText().toString().trim();

            if (message.isEmpty()) return;

            chat.append("\nYou: " + message);

            String reply;

            if (message.toLowerCase().contains("hello")) {
                reply = "Hello! How can I help you?";
            } else {
                reply = "I received: " + message;
            }

            chat.append("\nMJ: " + reply + "\n");
            input.setText("");
            scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
        });

        setContentView(layout);
    }
}
