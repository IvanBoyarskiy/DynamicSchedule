package com.kime.dynamicschedule;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private RecyclerView list;
    private ArrayList<TasksItem> tasksItemList;
    private TextView day_week;
    private AdapterTasks adapterTasks;
    private Memory memory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        overridePendingTransition(0, 0);

        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                View dialogView = getLayoutInflater().inflate(R.layout.back_btn_finish, null);

                AlertDialog dialog = new AlertDialog.Builder(MainActivity.this)
                        .setView(dialogView)
                        .setCancelable(true)
                        .create();

                dialog.setCanceledOnTouchOutside(true);
                dialog.setOnCancelListener(d -> {});

                Button yes_btn = dialogView.findViewById(R.id.btn_yes);
                Button no_btn = dialogView.findViewById(R.id.btn_no);

                yes_btn.setOnClickListener(v -> {
                    dialog.dismiss();
                    finish();
                });

                no_btn.setOnClickListener(v -> dialog.dismiss());

                dialog.show();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);

        ClockClass clockClass = new ClockClass();
        memory = new Memory(getSharedPreferences(clockClass.getToday().toLowerCase(), MODE_PRIVATE));




        tasksItemList = memory.getAll();

        list = findViewById(R.id.list);
        day_week = findViewById(R.id.week_day);

        day_week.setText(clockClass.getToday().toUpperCase());
        adapterTasks = new AdapterTasks(tasksItemList, new AdapterTasks.OnItemClickListener() {
            @Override
            public void onLongItemClick(int position) {
                View dialogView = getLayoutInflater().inflate(R.layout.view_item_main, null);

                AlertDialog dialog = new AlertDialog.Builder(MainActivity.this)
                        .setView(dialogView)
                        .setCancelable(true)
                        .create();

                dialog.setCanceledOnTouchOutside(true);
                dialog.setOnCancelListener(d -> {});

                TextView task = dialogView.findViewById(R.id.name);
                TextView time = dialogView.findViewById(R.id.time);
                TextView desc = dialogView.findViewById(R.id.desc);
                Button btn = dialogView.findViewById(R.id.btn);
                Button btn_delete = dialogView.findViewById(R.id.btn_delete);

                var item = tasksItemList.get(position);
                task.setText(item.getName());
                time.setText(item.getTime());
                desc.setText(item.getDesc());

                btn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showEditLayout(item);
                        dialog.dismiss();
                    }
                });

                btn_delete.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        memory.deleteTask(item.getName());
                        tasksItemList = memory.getAll();
                        adapterTasks.updateData(tasksItemList);
                        dialog.dismiss();
                    }
                });

                dialog.show();
            }
        });
        list.setAdapter(adapterTasks);
        list.setLayoutManager(new LinearLayoutManager(this));
    }
    private void showEditLayout(TasksItem item){
        View dialogView = getLayoutInflater().inflate(R.layout.view_new_item, null);

        AlertDialog dialog = new AlertDialog.Builder(MainActivity.this)
                .setView(dialogView)
                .setCancelable(true)
                .create();

        dialog.setCanceledOnTouchOutside(true);
        dialog.setOnCancelListener(d -> {});

        EditText task = dialogView.findViewById(R.id.name);
        task.setText(item.getName());
        task.setFocusable(false);
        EditText time = dialogView.findViewById(R.id.time);
        time.setText(item.getTime());
        EditText desc = dialogView.findViewById(R.id.desc);
        desc.setText(item.getDesc());
        Button btn = dialogView.findViewById(R.id.btn);

        btn.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("NewApi")
            @Override
            public void onClick(View v) {
                if (task.getText().isEmpty() || time.getText().isEmpty() || desc.getText().isEmpty()){
                    Toast.makeText(MainActivity.this, "Пожалуйста, заполните поля", Toast.LENGTH_SHORT).show();
                } else {
                    memory.addNew(new TasksItem(task.getText().toString(), time.getText().toString(), desc.getText().toString(), memory.getPlace()));
                    tasksItemList = memory.getAll();
                    adapterTasks.updateData(tasksItemList);
                    dialog.dismiss();
                }
            }
        });

        dialog.show();
    }

    public void toAllDays(View view){
        startActivity(new Intent(this, AllDaysActivity.class));
        finish();
    }
}