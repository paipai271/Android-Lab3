package com.example.test3;

import android.os.Bundle;
import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import androidx.appcompat.app.AppCompatActivity;

public class ListActivity extends AppCompatActivity {
    private ListView listView;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> dataList;
    private Set<Integer> selectedPos;
    private ActionMode actionMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);
        listView = findViewById(R.id.listView);
        selectedPos = new HashSet<>();

        // 初始化数据
        dataList = new ArrayList<>();
        for(int i=1;i<=8;i++){
            dataList.add("列表数据 "+i);
        }

        adapter = new ArrayAdapter<>(this,R.layout.item_list,R.id.tv_item,dataList);
        listView.setAdapter(adapter);

        // 长按触发ActionMode
        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                if(actionMode == null){
                    actionMode = startActionMode(callback);
                }
                selectItem(position);
                return true;
            }
        });

        // 单击选中/取消选中
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if(actionMode != null){
                    selectItem(position);
                }
            }
        });
    }

    // 选中条目
    private void selectItem(int pos){
        if(selectedPos.contains(pos)){
            selectedPos.remove(pos);
        }else{
            selectedPos.add(pos);
        }
        // 更新标题显示选中数量
        if(actionMode != null){
            actionMode.setTitle("已选中："+selectedPos.size());
        }
        adapter.notifyDataSetChanged();
    }

    // ActionMode回调
    private ActionMode.Callback callback = new ActionMode.Callback() {
        @Override
        public boolean onCreateActionMode(ActionMode mode, Menu menu) {
            MenuInflater inflater = mode.getMenuInflater();
            inflater.inflate(R.menu.action_menu,menu);
            return true;
        }

        @Override
        public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
            return false;
        }

        @Override
        public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
            if(item.getItemId() == R.id.action_delete){
                // 从大到小删除，防止下标错乱
                ArrayList<Integer> sortPos = new ArrayList<>(selectedPos);
                sortPos.sort((a,b)->b-a);
                for(int p : sortPos){
                    dataList.remove(p);
                }
                selectedPos.clear();
                adapter.notifyDataSetChanged();
                mode.finish();
                return true;
            }
            return false;
        }

        @Override
        public void onDestroyActionMode(ActionMode mode) {
            actionMode = null;
            selectedPos.clear();
        }
    };
}
