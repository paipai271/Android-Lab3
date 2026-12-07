package com.example.test3;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final String CHANNEL_ID = "animal_channel";
    private static final int REQ_NOTIFICATION = 100;

    ListView listView;
    private int notifyId = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        SystemBarInsets.apply(this);
        listView = findViewById(R.id.listView);

        List<HashMap<String, Object>> dataList = new ArrayList<>();
        addItem(dataList, "Lion", R.drawable.lion);
        addItem(dataList, "Tiger", R.drawable.tiger);
        addItem(dataList, "Monkey", R.drawable.monkey);
        addItem(dataList, "Dog", R.drawable.dog);
        addItem(dataList, "Cat", R.drawable.cat);
        addItem(dataList, "Elephant", R.drawable.elephant);

        SimpleAdapter adapter = new SimpleAdapter(this,
                dataList,
                R.layout.item_animal,
                new String[]{"name", "img"},
                new int[]{R.id.tv_name, R.id.iv_pic});
        listView.setAdapter(adapter);

        requestNotificationPermission();

        listView.setOnItemClickListener((parent, view, position, id) -> {
            HashMap item = (HashMap) parent.getItemAtPosition(position);
            String animalName = (String) item.get("name");
            Toast.makeText(MainActivity.this, "选中：" + animalName, Toast.LENGTH_SHORT).show();
            sendNotification(animalName);
        });
        findViewById(R.id.btn_go_dialog).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DialogActivity.class);
            startActivity(intent);
        });
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIFICATION);
        }
    }

    void addItem(List<HashMap<String, Object>> list, String name, int imgId) {
        HashMap<String, Object> map = new HashMap<>();
        map.put("name", name);
        map.put("img", imgId);
        list.add(map);
    }

    void sendNotification(String titleText) {
        NotificationManager notificationManager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel =
                    new NotificationChannel(CHANNEL_ID, "动物通知", NotificationManager.IMPORTANCE_DEFAULT);
            notificationManager.createNotificationChannel(channel);
        }
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID);
        builder.setSmallIcon(R.drawable.ic_launcher_foreground)
                .setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher))
                .setContentTitle(titleText)
                .setContentText("你点击了动物：" + titleText)
                .setAutoCancel(true);
        try {
            notificationManager.notify(notifyId++, builder.build());
        } catch (SecurityException e) {
            Toast.makeText(this, "通知权限未开启，无法发送通知", Toast.LENGTH_SHORT).show();
        }
    }
}
