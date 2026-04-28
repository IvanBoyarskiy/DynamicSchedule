package com.kime.dynamicschedule;

import static android.text.TextUtils.split;
import static java.util.Collections.emptyList;

import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

public class Memory {
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;

    public Memory(SharedPreferences sharedPreferences){
        this.sharedPreferences = sharedPreferences;
        this.editor = sharedPreferences.edit();
    }

    public void addNew(TasksItem task){
        editor.putString(task.getName(), task.getTime() + "`SPLIT_SYMBOL`" + task.getDesc() + "`SPLIT_SYMBOL`" + task.getPlace());
        editor.apply();
    }
    public void deleteTask(String name){
        editor.remove(name);
        editor.apply();
        var list = getAll();
        for (int i = 0; i < list.size(); i++){
            list.get(i).setPlace(i+1);
        }
    }
    public TasksItem getTask(String name){
        var set = sharedPreferences.getString(name, null);
        String[] parts = set.split("`SPLIT_SYMBOL`");
        return new TasksItem(name, parts[0], parts[1], Integer.parseInt(parts[2]));
    }
    public ArrayList<TasksItem> getAll() {
        ArrayList<TasksItem> returned = new ArrayList<>();
        for (var key : new ArrayList<>(sharedPreferences.getAll().keySet())) {
            returned.add(getTask(key));
        }
        Collections.sort(returned, (a, b) -> Integer.compare(a.getPlace(), b.getPlace()));

        return returned;
    }

    public int getPlace() {
        return sharedPreferences.getAll().size();
    }
}
