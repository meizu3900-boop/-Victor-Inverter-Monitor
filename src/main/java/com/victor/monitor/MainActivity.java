package com.victor.monitor;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.view.ViewGroup;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    EditText ipInput, portInput;
    TextView status;
    Button connectButton;
    ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 48, 32, 32);
        layout.setBackgroundColor(Color.rgb(18, 24, 35));

        TextView title = new TextView(this);
        title.setText("VICTOR MONITOR");
        title.setTextSize(25);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        ipInput = new EditText(this);
        ipInput.setSingleLine(true);
        ipInput.setText("192.168.88.88");
        ipInput.setTextColor(Color.WHITE);
        ipInput.setHintTextColor(Color.LTGRAY);
        ipInput.setHint("IP інвертора");
        layout.addView(ipInput);

        portInput = new EditText(this);
        portInput.setSingleLine(true);
        portInput.setInputType(2);
        portInput.setText("502");
        portInput.setTextColor(Color.WHITE);
        layout.addView(portInput);

        connectButton = new Button(this);
        connectButton.setText("ПЕРЕВІРИТИ З'ЄДНАННЯ");
        layout.addView(connectButton);

        status = new TextView(this);
        status.setText("Очікування підключення");
        status.setTextColor(Color.WHITE);
        status.setTextSize(18);
        status.setPadding(0, 30, 0, 0);
        layout.addView(status);

        setContentView(layout);

        connectButton.setOnClickListener(v -> checkConnection());
    }

    private void checkConnection() {
        String ip = ipInput.getText().toString().trim();
        int port;

        try {
            port = Integer.parseInt(portInput.getText().toString().trim());
        } catch (Exception e) {
            status.setText("Неправильний порт");
            return;
        }

        connectButton.setEnabled(false);
        status.setText("Підключення...");

        executor.execute(() -> {
            String result;

            try (Socket socket = new Socket()) {
                socket.connect(new java.net.InetSocketAddress(ip, port), 5000);
                result = "TCP ПІДКЛЮЧЕННЯ УСПІШНЕ";
            } catch (Exception e) {
                result = "ПОМИЛКА: " + e.getMessage();
            }

            String finalResult = result;
            runOnUiThread(() -> {
                status.setText(finalResult);
                connectButton.setEnabled(true);
            });
        });
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
