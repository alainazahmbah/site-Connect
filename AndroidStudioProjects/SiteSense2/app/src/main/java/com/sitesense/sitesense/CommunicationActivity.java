package com.sitesense.sitesense;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognizerIntent;
import android.util.Base64;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;




import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class CommunicationActivity extends AppCompatActivity {

    // ⚠️ Paste your NEW Gemini API key here only in Android Studio
    private static final String API_KEY = "AIzaSyCYtZhp5wV35SpfYYgOHNqufurez2XREzU";
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + API_KEY;

    private static final int REQUEST_IMAGE_PICK = 100;
    private static final int REQUEST_VOICE_INPUT = 200;
    private static final int REQUEST_AUDIO_PERMISSION = 300;

    private RecyclerView recyclerViewMessages;
    private TextInputEditText etMessage;
    private ImageButton btnSend, btnAttachImage, btnVoice;
    private LinearLayout imagePreviewContainer, loadingContainer;
    private ImageView imagePreview;

    private MessageAdapter adapter;
    private List<MessageAdapter.Message> messageList;

    private Bitmap selectedImageBitmap = null;
    private OkHttpClient httpClient;
    private Handler mainHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_communication);

        initViews();
        initRecyclerView();
        initHttpClient();

        mainHandler = new Handler(Looper.getMainLooper());

        addAiMessage("Hi! I'm your AI assistant powered by Gemini. Send me text, images, or use your voice. How can I help?");
    }

    private void initViews() {
        recyclerViewMessages = findViewById(R.id.recyclerViewMessages);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        btnAttachImage = findViewById(R.id.btnAttachImage);
        btnVoice = findViewById(R.id.btnVoice);
        imagePreviewContainer = findViewById(R.id.imagePreviewContainer);
        imagePreview = findViewById(R.id.imagePreview);
        loadingContainer = findViewById(R.id.loadingContainer);

        btnSend.setOnClickListener(v -> handleSend());
        btnAttachImage.setOnClickListener(v -> openImagePicker());
        btnVoice.setOnClickListener(v -> startVoiceInput());

        findViewById(R.id.btnRemoveImage).setOnClickListener(v -> {
            selectedImageBitmap = null;
            imagePreviewContainer.setVisibility(View.GONE);
        });
    }

    private void initRecyclerView() {
        messageList = new ArrayList<>();
        adapter = new MessageAdapter(messageList);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        recyclerViewMessages.setLayoutManager(layoutManager);
        recyclerViewMessages.setAdapter(adapter);
    }

    private void initHttpClient() {
        httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    // ─── SEND HANDLER ────────────────────────────────────────────────────────────

    private void handleSend() {
        String text = etMessage.getText() != null ? etMessage.getText().toString().trim() : "";

        if (text.isEmpty() && selectedImageBitmap == null) {
            Toast.makeText(this, "Please enter a message or select an image", Toast.LENGTH_SHORT).show();
            return;
        }

        MessageAdapter.Message userMessage = new MessageAdapter.Message(text, selectedImageBitmap, MessageAdapter.TYPE_USER);
        addMessage(userMessage);

        etMessage.setText("");
        Bitmap imageToSend = selectedImageBitmap;
        selectedImageBitmap = null;
        imagePreviewContainer.setVisibility(View.GONE);

        callGeminiApi(text, imageToSend);
    }

    // ─── GEMINI API ──────────────────────────────────────────────────────────────

    private void callGeminiApi(String text, Bitmap image) {
        showLoading(true);

        try {
            JSONObject requestBody = new JSONObject();
            JSONArray contents = new JSONArray();
            JSONObject content = new JSONObject();
            JSONArray parts = new JSONArray();

            // Add image part if present
            if (image != null) {
                JSONObject imagePart = new JSONObject();
                JSONObject inlineData = new JSONObject();
                inlineData.put("mime_type", "image/jpeg");
                inlineData.put("data", bitmapToBase64(image));
                imagePart.put("inline_data", inlineData);
                parts.put(imagePart);
            }

            // Add text part
            JSONObject textPart = new JSONObject();
            textPart.put("text", text.isEmpty() ? "Describe and analyze this image in detail." : text);
            parts.put(textPart);

            content.put("parts", parts);
            contents.put(content);
            requestBody.put("contents", contents);

            Request request = new Request.Builder()
                    .url(API_URL)
                    .addHeader("Content-Type", "application/json")
                    .post(RequestBody.create(
                            requestBody.toString(),
                            MediaType.parse("application/json")
                    ))
                    .build();

            httpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    mainHandler.post(() -> {
                        showLoading(false);
                        addAiMessage("Sorry, I couldn't connect. Please check your internet connection.");
                    });
                }

                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                    String responseBody = response.body() != null ? response.body().string() : "";
                    mainHandler.post(() -> {
                        showLoading(false);
                        try {
                            JSONObject jsonResponse = new JSONObject(responseBody);
                            if (jsonResponse.has("candidates")) {
                                String aiText = jsonResponse
                                        .getJSONArray("candidates")
                                        .getJSONObject(0)
                                        .getJSONObject("content")
                                        .getJSONArray("parts")
                                        .getJSONObject(0)
                                        .getString("text");
                                addAiMessage(aiText);
                            } else if (jsonResponse.has("error")) {
                                String error = jsonResponse.getJSONObject("error").getString("message");
                                addAiMessage("Error: " + error);
                            }
                        } catch (Exception e) {
                            addAiMessage("Sorry, I had trouble reading the response.");
                        }
                    });
                }
            });

        } catch (Exception e) {
            showLoading(false);
            addAiMessage("Sorry, something went wrong. Please try again.");
        }
    }

    // ─── IMAGE PICKER ────────────────────────────────────────────────────────────

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, REQUEST_IMAGE_PICK);
    }

    // ─── VOICE INPUT ─────────────────────────────────────────────────────────────

    private void startVoiceInput() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    REQUEST_AUDIO_PERMISSION);
            return;
        }

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak now...");

        try {
            startActivityForResult(intent, REQUEST_VOICE_INPUT);
        } catch (Exception e) {
            Toast.makeText(this, "Voice input not supported on this device", Toast.LENGTH_SHORT).show();
        }
    }

    // ─── ACTIVITY RESULTS ────────────────────────────────────────────────────────

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {

            if (requestCode == REQUEST_IMAGE_PICK) {
                try {
                    Uri imageUri = data.getData();
                    InputStream inputStream = getContentResolver().openInputStream(imageUri);
                    selectedImageBitmap = BitmapFactory.decodeStream(inputStream);
                    imagePreview.setImageBitmap(selectedImageBitmap);
                    imagePreviewContainer.setVisibility(View.VISIBLE);
                } catch (Exception e) {
                    Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                }
            }

            if (requestCode == REQUEST_VOICE_INPUT) {
                ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if (results != null && !results.isEmpty()) {
                    etMessage.setText(results.get(0));
                }
            }
        }
    }

    // ─── PERMISSIONS ─────────────────────────────────────────────────────────────

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_AUDIO_PERMISSION &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startVoiceInput();
        }
    }

    // ─── HELPERS ─────────────────────────────────────────────────────────────────

    private void addMessage(MessageAdapter.Message message) {
        messageList.add(message);
        adapter.notifyItemInserted(messageList.size() - 1);
        recyclerViewMessages.scrollToPosition(messageList.size() - 1);
    }

    private void addAiMessage(String text) {
        addMessage(new MessageAdapter.Message(text, MessageAdapter.TYPE_AI));
    }

    private void showLoading(boolean show) {
        loadingContainer.setVisibility(show ? View.VISIBLE : View.GONE);
        btnSend.setEnabled(!show);
    }

    private String bitmapToBase64(Bitmap bitmap) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Bitmap scaled = scaleBitmap(bitmap, 1024);
        scaled.compress(Bitmap.CompressFormat.JPEG, 85, outputStream);
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP);
    }

    private Bitmap scaleBitmap(Bitmap bitmap, int maxSize) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        if (width <= maxSize && height <= maxSize) return bitmap;
        float scale = Math.min((float) maxSize / width, (float) maxSize / height);
        return Bitmap.createScaledBitmap(bitmap, (int) (width * scale), (int) (height * scale), true);
    }
}