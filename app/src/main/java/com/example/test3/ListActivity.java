package com.example.test3;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class ListActivity extends AppCompatActivity {
    private ListView listView;
    private SelectableAdapter adapter;
    private ArrayList<String> dataList;
    private Set<Integer> selectedPos;
    private ActionMode actionMode;

    private static final int SELECTED_COLOR = Color.parseColor("#FF66CCFF");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);
        SystemBarInsets.apply(this);
        listView = findViewById(R.id.listView);
        selectedPos = new HashSet<>();

        dataList = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            dataList.add("列表数据 " + i);
        }

        adapter = new SelectableAdapter(this, dataList);
        listView.setAdapter(adapter);

        // 长按触发ActionMode
        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                if (actionMode == null) {
                    actionMode = startActionMode(callback);
                }
                selectItem(position);
                return true;
            }
        });

        // 单击选中/取消选中（仅在上下文菜单打开时）
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (actionMode != null) {
                    selectItem(position);
                }
            }
        });
    }

    // 选中条目（切换状态并刷新高亮）
    private void selectItem(int pos) {
        if (!selectedPos.remove(pos)) {
            selectedPos.add(pos);
        }
        if (actionMode != null) {
            actionMode.setTitle(selectedPos.isEmpty() ? "选择条目" : selectedPos.size() + " selected");
        }
        adapter.notifyDataSetChanged();
    }

    // ActionMode回调
    private ActionMode.Callback callback = new ActionMode.Callback() {
        @Override
        public boolean onCreateActionMode(ActionMode mode, Menu menu) {
            MenuInflater inflater = mode.getMenuInflater();
            inflater.inflate(R.menu.action_menu, menu);
            mode.setTitle("选择条目");
            return true;
        }

        @Override
        public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
            return false;
        }

        @Override
        public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
            if (item.getItemId() == R.id.action_delete) {
                // 从大到小删除，防止下标错乱
                ArrayList<Integer> sortPos = new ArrayList<>(selectedPos);
                sortPos.sort((a, b) -> b - a);
                for (int p : sortPos) {
                    if (p >= 0 && p < dataList.size()) {
                        dataList.remove(p);
                    }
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
            adapter.notifyDataSetChanged();
        }
    };

    // 支持选中高亮的适配器
    private class SelectableAdapter extends ArrayAdapter<String> {
        SelectableAdapter(Context context, ArrayList<String> data) {
            super(context, R.layout.item_list, R.id.tv_item, data);
        }

        @NonNull
        @Override
        public View getView(int position, View convertView, @NonNull ViewGroup parent) {
            View view = super.getView(position, convertView, parent);
            view.setBackgroundColor(selectedPos.contains(position) ? SELECTED_COLOR : Color.TRANSPARENT);
            return view;
        }
    }
}
