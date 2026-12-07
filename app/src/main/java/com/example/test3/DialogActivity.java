package com.example.test3;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class DialogActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dialog);
        SystemBarInsets.apply(this);

        //打开登录弹窗按钮
        Button btnOpenDialog = findViewById(R.id.btn_open_dialog);
        btnOpenDialog.setOnClickListener(v -> {
            //加载弹窗布局 dialog_login.xml
            View dialogView = LayoutInflater.from(DialogActivity.this).inflate(R.layout.dialog_login,null);
            AlertDialog.Builder builder = new AlertDialog.Builder(DialogActivity.this);
            builder.setView(dialogView);
            AlertDialog loginDialog = builder.create();

            //弹窗内两个按钮
            EditText etUser = dialogView.findViewById(R.id.et_username);
            EditText etPwd = dialogView.findViewById(R.id.et_password);
            Button btnSignIn = dialogView.findViewById(R.id.btn_signin);
            Button btnCancel = dialogView.findViewById(R.id.btn_cancel);

            btnSignIn.setOnClickListener(view -> {
                String name = etUser.getText().toString();
                String pwd = etPwd.getText().toString();
                Toast.makeText(DialogActivity.this,"账号："+name+" 密码："+pwd,Toast.LENGTH_SHORT).show();
                loginDialog.dismiss();
            });
            btnCancel.setOnClickListener(view -> loginDialog.dismiss());
            loginDialog.show();
        });

        //前往实验一按钮
        Button btnGoExp1 = findViewById(R.id.btn_go_exp1);
        btnGoExp1.setOnClickListener(v -> {
            Intent intent = new Intent(DialogActivity.this, MainActivity.class);
            startActivity(intent);
        });
        Button btnGoExp3 = findViewById(R.id.btn_go_exp3);
        btnGoExp3.setOnClickListener(v -> {
            Intent intent = new Intent(DialogActivity.this, MenuActivity.class);
            startActivity(intent);
        });
        Button btnGoExp4 = findViewById(R.id.btn_go_exp4);
        btnGoExp4.setOnClickListener(v -> {
            Intent intent = new Intent(DialogActivity.this, ListActivity.class);
            startActivity(intent);
        });
        Button btnGoExp5 = findViewById(R.id.btn_go_exp5);
        btnGoExp5.setOnClickListener(v -> {
            Intent intent = new Intent(DialogActivity.this, RecyclerActivity.class);
            startActivity(intent);
        });



    }
}
