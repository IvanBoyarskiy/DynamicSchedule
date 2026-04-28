package com.kime.dynamicschedule;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

public class AllDaysActivity extends AppCompatActivity {

    private RecyclerView list;
    private Chip monday;
    private Chip tuesday;
    private Chip wednesday;
    private Chip thursday;
    private Chip friday;
    private Chip saturday;
    private Chip sunday;
    private ChipGroup days;
    private Memory memory;
    private ArrayList<TasksItem> tasksItemList;
    private AdapterTasks adapterTasks;
    private ClockClass clockClass;
    private String day;




    @SuppressLint({"WrongViewCast", "MissingInflatedId"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_all_days);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        overridePendingTransition(0, 0);


        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                startActivity(new Intent(AllDaysActivity.this, MainActivity.class));
                finish();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
        clockClass = new ClockClass();
        day = clockClass.getDay(2);
        memory = new Memory(getSharedPreferences(clockClass.getDay(2), MODE_PRIVATE));
        tasksItemList = memory.getAll();
        list = findViewById(R.id.list);
        adapterTasks = new AdapterTasks(tasksItemList, new AdapterTasks.OnItemClickListener() {
            @Override
            public void onLongItemClick(int position) {
                View dialogView = getLayoutInflater().inflate(R.layout.view_item_main, null);

                AlertDialog dialog = new AlertDialog.Builder(AllDaysActivity.this)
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

        monday = findViewById(R.id.monday_chip);
        monday.setChecked(true);
        tuesday = findViewById(R.id.tuesday_chip);
        wednesday = findViewById(R.id.wednesday_chip);
        thursday = findViewById(R.id.thursday_chip);
        friday = findViewById(R.id.friday_chip);
        saturday = findViewById(R.id.saturday_chip);
        sunday = findViewById(R.id.sunday_chip);
        days = findViewById(R.id.week_day_chips);

        days.setOnCheckedStateChangeListener(new ChipGroup.OnCheckedStateChangeListener() {
            @Override
            public void onCheckedChanged(@NonNull ChipGroup chipGroup, @NonNull List<Integer> idList) {
                var id = idList.get(0);
                if (id == R.id.monday_chip){
                    day = clockClass.getDay(2);
                } else if (id == R.id.tuesday_chip){
                    day = clockClass.getDay(3);
                }else if (id == R.id.wednesday_chip){
                    day = clockClass.getDay(4);
                }else if (id == R.id.thursday_chip){
                    day = clockClass.getDay(5);
                }else if (id == R.id.friday_chip){
                    day = clockClass.getDay(6);
                }else if (id == R.id.saturday_chip){
                    day = clockClass.getDay(7);
                }else if (id == R.id.sunday_chip){
                    day = clockClass.getDay(1);
                }
                memory = new Memory(getSharedPreferences(day, MODE_PRIVATE));
                tasksItemList = memory.getAll();
                adapterTasks.updateData(tasksItemList);
            }
        });



    }

    private void showEditLayout(TasksItem item){
        View dialogView = getLayoutInflater().inflate(R.layout.view_new_item, null);

        AlertDialog dialog = new AlertDialog.Builder(AllDaysActivity.this)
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
                    Toast.makeText(AllDaysActivity.this, "Пожалуйста, заполните поля", Toast.LENGTH_SHORT).show();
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

    public void NewTask(View view){
        View dialogView = getLayoutInflater().inflate(R.layout.view_new_item, null);

        AlertDialog dialog = new AlertDialog.Builder(AllDaysActivity.this)
                .setView(dialogView)
                .setCancelable(true)
                .create();

        dialog.setCanceledOnTouchOutside(true);
        dialog.setOnCancelListener(d -> {});

        EditText task = dialogView.findViewById(R.id.name);
        EditText time = dialogView.findViewById(R.id.time);
        EditText desc = dialogView.findViewById(R.id.desc);
        Button btn = dialogView.findViewById(R.id.btn);

        btn.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("NewApi")
            @Override
            public void onClick(View v) {
                if (task.getText().isEmpty() || time.getText().isEmpty() || desc.getText().isEmpty()){
                    Toast.makeText(AllDaysActivity.this, "Пожалуйста, заполните поля", Toast.LENGTH_SHORT).show();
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

}