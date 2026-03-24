package com.example.myapplication;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    private TextView tvQuote;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvQuote = findViewById(R.id.tvQuote);


        if (tvQuote != null) {
            fetchRandomQuote();
        }
    }

    private void fetchRandomQuote() {
        executor.execute(() -> {
            String result;
            HttpURLConnection conn = null;
            try {

                URL url = new URL("https://dummyjson.com/quotes/random");
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000); // Chờ kết nối tối đa 5s
                conn.setReadTimeout(5000);    // Chờ đọc dữ liệu tối đa 5s


                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                    reader.close();


                    JSONObject json = new JSONObject(sb.toString());
                    String quote = json.getString("quote");
                    String author = json.getString("author");
                    result = "\"" + quote + "\"\n\n— " + author + " —";
                } else {
                    result = "Lỗi máy chủ: " + responseCode;
                }

            } catch (Exception e) {
                e.printStackTrace();
                result = "Không có kết nối Internet!";
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }final String finalResult = result;
            handler.post(() -> {
                if (tvQuote != null) {
                    tvQuote.setText(finalResult);
                }
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
