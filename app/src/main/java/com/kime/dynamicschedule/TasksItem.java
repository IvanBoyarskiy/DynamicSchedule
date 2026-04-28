package com.kime.dynamicschedule;

public class TasksItem {
    private String time;
    private String name;
    private String desc;
    private int place;

    public TasksItem(String name, String time, String desc, int place) {
        this.time = time;
        this.name = name;
        this.desc = desc;
        this.place = place;
    }

    public String getName() {
        return name;
    }

    public String getTime() {
        return time;
    }

    public String getDesc() {
        return desc;
    }

    public int getPlace() {
        return place;
    }

    public void setPlace(int place) {
        this.place = place;
    }
}
