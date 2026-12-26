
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
    ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 40, 30, 30);
        layout.setBackgroundColor(Color.rgb(18, 22, 30));

        TextView title = new TextView(this);
        title.setText("VICTOR MONITOR");
        title.setTextSize(28);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Моніторинг інвертора через Wi-Fi");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 10, 0, 35);
        layout.addView(subtitle);

        ipInput = new EditText(this);
        ipInput.setSingleLine(true);
        ipInput.setText("192.168.88.88");
        ipInput.setTextColor(Color.WHITE);
        ipInput.setHintTextColor(Color.GRAY);
        ipInput.setHint("IP адреса");
        layout.addView(ipInput);

        portInput = new EditText(this);
        portInput.setSingleLine(true);
        portInput.setText("502");
        portInput.setTextColor(Color.WHITE);
        portInput.setHintTextColor(Color.GRAY);
        portInput.setHint("Порт");
        portInput.setInputType(2);
        layout.addView(portInput);

        Button connect = new Button(this);
        connect.setText("ПЕРЕВІРИТИ З'ЄДНАННЯ");
        layout.addView(connect);

        status = new TextView(this);
        status.setText("Статус: очікування підключення");
        status.setTextColor(Color.YELLOW);
        status.setTextSize(17);
        status.setPadding(0, 30, 0, 0);
        layout.addView(status);

        TextView info = new TextView(this);
        info.setText(
            "\nІнвертор: Victor\n" +
            "Протокол: Modbus TCP\n" +
            "Порт: 502\n\n" +
            "Очікування даних інвертора..."
        );
        info.setTextColor(Color.WHITE);
        info.setTextSize(16);
        layout.addView(info);

        setContentView(layout);

        connect.setOnClickListener(v -> testConnection());
    }

    private void testConnection() {
        String ip = ipInput.getText().toString().trim();
        String portText = portInput.getText().toString().trim();

        status.setText("Перевіряємо з'єднання...");
        status.setTextColor(Color.YELLOW);

        executor.execute(() -> {
            try {
                int port = Integer.parseInt(portText);

                Socket socket = new Socket();
                socket.connect(
                    new java.net.InetSocketAddress(ip, port),
                    5000
                );
                socket.close();

                runOnUiThread(() -> {
                    status.setText("TCP ПІДКЛЮЧЕННЯ УСПІШНЕ!");
                    status.setTextColor(Color.GREEN);
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    status.setText("ПОМИЛКА: " + e.getMessage());
                    status.setTextColor(Color.RED);
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
