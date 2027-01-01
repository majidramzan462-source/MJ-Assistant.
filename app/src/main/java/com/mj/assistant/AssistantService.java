
package com.mj.assistant;

import android.app.Service;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.speech.SpeechRecognizer;
import android.speech.RecognizerIntent;
import android.speech.RecognitionListener;
import android.speech.tts.TextToSpeech;

import java.util.ArrayList;
import java.util.Locale;

public class AssistantService extends Service {

    private static final String CHANNEL = "MJ_VOICE_CHANNEL";
    private static final int NOTIFICATION_ID = 5001;

    private static final String ACTION_LISTEN =
            "com.mj.assistant.ACTION_LISTEN";

    private SpeechRecognizer recognizer;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private String pendingSpeech = "";

    @Override
    public void onCreate() {
        super.onCreate();

        createChannel();

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.US);
                ttsReady = true;

                if (!pendingSpeech.isEmpty()) {
                    speak(pendingSpeech);
                    pendingSpeech = "";
                }
            }
        });

        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(new RecognitionListener() {

                @Override
                public void onReadyForSpeech(android.os.Bundle params) {}

                @Override
                public void onBeginningOfSpeech() {}

                @Override
                public void onRmsChanged(float rmsdB) {}

                @Override
                public void onBufferReceived(byte[] buffer) {}

                @Override
                public void onEndOfSpeech() {}

                @Override
                public void onError(int error) {
                    speak("Sorry, I could not understand. Please try again.");
                }

                @Override
                public void onResults(android.os.Bundle results) {
                    ArrayList<String> words =
                            results.getStringArrayList(
                                    SpeechRecognizer.RESULTS_RECOGNITION);

                    if (words != null && !words.isEmpty()) {
                        String question = words.get(0);
                        String answer = respond(question);
                        speak(answer);
                    }
                }

                @Override
                public void onPartialResults(android.os.Bundle results) {}

                @Override
                public void onEvent(int eventType,
                                    android.os.Bundle params) {}
            });
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        startForeground(NOTIFICATION_ID, createNotification());

        if (intent != null &&
                ACTION_LISTEN.equals(intent.getAction())) {
            startListening();
        }

        return START_STICKY;
    }

    private Notification createNotification() {

        Intent listenIntent =
                new Intent(this, AssistantService.class);

        listenIntent.setAction(ACTION_LISTEN);

        int pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            pendingFlags |= PendingIntent.FLAG_IMMUTABLE;
        }

        PendingIntent listenPending =
                PendingIntent.getService(
                        this,
                        10,
                        listenIntent,
                        pendingFlags
                );

        Intent openIntent =
                new Intent(this, MainActivity.class);

        PendingIntent openPending =
                PendingIntent.getActivity(
                        this,
                        11,
                        openIntent,
                        pendingFlags
                );

        Notification.Builder builder;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder = new Notification.Builder(this, CHANNEL);
        } else {
            builder = new Notification.Builder(this);
        }

        builder.setSmallIcon(android.R.drawable.ic_btn_speak_now)
                .setContentTitle("MJ Assistant 5.0")
                .setContentText("Background voice mode is active")
                .setContentIntent(openPending)
                .setOngoing(true)
                .addAction(
                        android.R.drawable.ic_btn_speak_now,
                        "TALK TO MJ",
                        listenPending
                );

        return builder.build();
    }

    private void startListening() {

        if (recognizer == null) {
            speak("Speech recognition is unavailable.");
            return;
        }

        Intent voiceIntent =
                new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);

        voiceIntent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );

        voiceIntent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                Locale.getDefault()
        );

        voiceIntent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Speak to MJ Assistant"
        );

        try {
            recognizer.startListening(voiceIntent);
        } catch (Exception e) {
            speak("I could not start listening. Please try again.");
        }
    }

    private void speak(String message) {

        if (ttsReady && tts != null) {
            tts.speak(
                    message,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "MJ_BACKGROUND_REPLY"
            );
        } else {
            pendingSpeech = message;
        }
    }

    private String respond(String question) {

        String q = question.toLowerCase(Locale.ROOT).trim();

        if (q.matches("hi|hello|hey|salam|aoa")) {
            return "Hello! MJ Assistant 5.0 is ready.";
        }

        if (q.contains("your name")) {
            return "I am MJ Assistant version 5.0.";
        }

        if (q.contains("how are you")) {
            return "I am running properly. How can I help you?";
        }

        if (q.contains("time")) {
            return "The time is " +
                    new java.text.SimpleDateFormat(
                            "hh:mm a", Locale.getDefault()
                    ).format(new java.util.Date());
        }

        if (q.contains("date")) {
            return "Today is " +
                    new java.text.SimpleDateFormat(
                            "EEEE, dd MMMM yyyy",
                            Locale.getDefault()
                    ).format(new java.util.Date());
        }

        if (q.contains("joke")) {
            return "Why did the computer go to the doctor? It had a virus!";
        }

        if (q.contains("gravity")) {
            return "Gravity is the attraction between objects that have mass.";
        }

        if (q.contains("photosynthesis")) {
            return "Photosynthesis is how green plants use light to make food.";
        }

        if (q.contains("percentage")) {
            return "Percentage means a value expressed out of one hundred.";
        }

        if (q.contains("geometry")) {
            return "Geometry is the branch of mathematics that studies shapes, sizes and space.";
        }

        if (q.contains("biology")) {
            return "Biology is the scientific study of living organisms.";
        }

        if (q.startsWith("open ")) {
            String appName = q.substring(5).trim();

            android.content.pm.PackageManager pm =
                    getPackageManager();

            Intent apps = new Intent(Intent.ACTION_MAIN);
            apps.addCategory(Intent.CATEGORY_LAUNCHER);

            for (android.content.pm.ResolveInfo info :
                    pm.queryIntentActivities(apps, 0)) {

                String label =
                        info.loadLabel(pm).toString().toLowerCase();

                if (label.contains(appName)) {

                    Intent launch = pm.getLaunchIntentForPackage(
                            info.activityInfo.packageName
                    );

                    if (launch != null) {
                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(launch);
                        return "Opening " + label;
                    }
                }
            }

            return "I could not find that installed application.";
        }

        if (q.startsWith("search ")) {
            String search = q.substring(7);

            Intent browser = new Intent(
                    Intent.ACTION_VIEW,
                    android.net.Uri.parse(
                            "https://www.google.com/search?q=" +
                                    android.net.Uri.encode(search)
                    )
            );

            browser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            try {
                startActivity(browser);
                return "Searching the internet for " + search;
            } catch (Exception e) {
                return "I could not open the browser.";
            }
        }

        String knowledge = MainActivity.Knowledge.answer(q);

        if (knowledge != null) {
            return knowledge;
        }

        return "I do not know that answer yet. You can ask me another question.";
    }

    private void createChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL,
                            "MJ Assistant Voice",
                            NotificationManager.IMPORTANCE_LOW
                    );

            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    @Override
    public void onDestroy() {

        if (recognizer != null) {
            recognizer.destroy();
        }

        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
