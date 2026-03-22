package com.example.executor;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    TextView tvText;
    Button btnLoad;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Ánh xạ view với ID đã sửa đổi hợp lệ
        tvText = findViewById(R.id.tv_text);
        btnLoad = findViewById(R.id.btn_load);

        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        btnLoad.setOnClickListener(v -> {

            tvText.setText("Đang tải dữ liệu...");

            // Chạy task mạng trên luồng phụ (Background Thread)
            executor.execute(() -> {
                String finalResult = ""; // Biến lưu kết quả cuối cùng để hiển thị

                try {
                    // 1. Đổi URL theo đúng yêu cầu bài Lab (posts thay vì users)
                    URL url = new URL("https://jsonplaceholder.typicode.com/posts");

                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setConnectTimeout(5000);
                    conn.setReadTimeout(5000);

                    int responseCode = conn.getResponseCode();

                    if(responseCode == HttpURLConnection.HTTP_OK){

                        // Đọc dữ liệu từ luồng
                        BufferedReader reader = new BufferedReader(
                                new InputStreamReader(conn.getInputStream())
                        );

                        String line;
                        StringBuilder result = new StringBuilder();

                        while((line = reader.readLine()) != null){
                            result.append(line);
                        }
                        reader.close();

                        // --- BẮT ĐẦU XỬ LÝ JSON THEO YÊU CẦU LAB 12 ---
                        try {
                            // Chuyển chuỗi trả về thành mảng JSONArray (vì API trả về mảng [])
                            JSONArray jsonArray = new JSONArray(result.toString());

                            // Lấy bài viết đầu tiên (vị trí số 0)
                            JSONObject firstPost = jsonArray.getJSONObject(0);

                            // Trích xuất giá trị của trường "title"
                            String title = firstPost.getString("title");

                            finalResult = "Tiêu đề bài viết đầu tiên:\n\n" + title.toUpperCase();

                        } catch (Exception e) {
                            finalResult = "Lỗi khi đọc JSON: " + e.getMessage();
                        }
                        // --- KẾT THÚC XỬ LÝ JSON ---

                    } else {
                        finalResult = "Lỗi kết nối: MÃ " + responseCode;
                    }

                    conn.disconnect();

                } catch (Exception e) {
                    finalResult = "Đã xảy ra lỗi: " + e.getMessage();
                    e.printStackTrace();
                }

                // Chuyển kết quả về luồng chính (UI Thread) để hiển thị lên TextView
                final String textToDisplay = finalResult;
                handler.post(() -> {
                    tvText.setText(textToDisplay);
                    Toast.makeText(MainActivity.this, "Hoàn tất!", Toast.LENGTH_SHORT).show();
                });
            });
        });
    }
}