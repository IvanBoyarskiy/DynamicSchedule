package com.kime.dynamicschedule;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ClockClass {
    private ArrayList<String> days;
    private String today;

    public ClockClass(){
        this.days = new ArrayList<>(List.of("Ошибка получения",
                "Воскресенье",
                "Понедельник",
                "Вторник",
                "Среда",
                "Четверг",
                "Пятница",
                "Суббота"));
        today = days.get(Calendar.getInstance().get(Calendar.DAY_OF_WEEK));
    }

    public String getToday() {
        return today;
    }
    public String getDay(int i){
        return days.get(i).toLowerCase();
    }
}
