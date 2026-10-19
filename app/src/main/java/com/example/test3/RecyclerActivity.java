package com.example.test3;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class RecyclerActivity extends AppCompatActivity {

    private List<Animal> animalData;
    private AnimalRecyclerAdapter adapter;
    private int[] imgIds = {R.drawable.lion,R.drawable.tiger,R.drawable.monkey,R.drawable.dog,R.drawable.cat,R.drawable.elephant};
    private String[] names = {"Lion","Tiger","Monkey","Dog","Cat","Elephant"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recycler);

        Toast.makeText(this, "✅成功进入Recycler实验5页面", Toast.LENGTH_LONG).show();

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        Button btnAdd = findViewById(R.id.btn_add_item);

        animalData = new ArrayList<>();
        for(int i=0;i<names.length;i++){
            animalData.add(new Animal(names[i],imgIds[i]));
        }

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AnimalRecyclerAdapter(animalData);
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(position -> {
            Animal select = animalData.get(position);
            Toast.makeText(RecyclerActivity.this,"选中："+select.getName(),Toast.LENGTH_SHORT).show();
        });

        btnAdd.setOnClickListener(v -> {
            Toast.makeText(RecyclerActivity.this,"点击了新增",Toast.LENGTH_SHORT).show();
            int randomIdx = animalData.size() % names.length;
            animalData.add(new Animal(names[randomIdx],imgIds[randomIdx]));
            adapter.notifyItemInserted(animalData.size()-1);
            recyclerView.scrollToPosition(animalData.size()-1);
        });
    }
}
