package com.example.test3;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import android.content.Intent;


public class MainActivity extends AppCompatActivity {
    ListView listView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        listView = findViewById(R.id.listView);

        List<HashMap<String,Object>> dataList = new ArrayList<>();
        addItem(dataList,"Lion",R.drawable.lion);
        addItem(dataList,"Tiger",R.drawable.tiger);
        addItem(dataList,"Monkey",R.drawable.monkey);
        addItem(dataList,"Dog",R.drawable.dog);
        addItem(dataList,"Cat",R.drawable.cat);
        addItem(dataList,"Elephant",R.drawable.elephant);

        SimpleAdapter adapter = new SimpleAdapter(this,
                dataList,
                R.layout.item_animal,
                new String[]{"name","img"},
                new int[]{R.id.tv_name,R.id.iv_pic});
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            HashMap<String,Object> item = (HashMap) parent.getItemAtPosition(position);
            String animalName = (String) item.get("name");
            Toast.makeText(MainActivity.this, "选中："+animalName,Toast.LENGTH_SHORT).show();
            sendNotification(animalName);
        });
        findViewById(R.id.btn_go_dialog).setOnClickListener(v->{
            Intent intent = new Intent(MainActivity.this, DialogActivity.class);
            startActivity(intent);
        });
    }


    void addItem(List<HashMap<String,Object>> list,String name,int imgId){
        HashMap<String,Object> map = new HashMap<>();
        map.put("name",name);
        map.put("img",imgId);
        list.add(map);
    }

    void sendNotification(String titleText){
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        String CHANNEL_ID = "animal_channel";
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,"动物通知",NotificationManager.IMPORTANCE_DEFAULT);
            notificationManager.createNotificationChannel(channel);
        }
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this,CHANNEL_ID);
        builder.setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(titleText)
                .setContentText("你点击了动物："+titleText)
                .setAutoCancel(true);
        notificationManager.notify(1,builder.build());
    }
}
