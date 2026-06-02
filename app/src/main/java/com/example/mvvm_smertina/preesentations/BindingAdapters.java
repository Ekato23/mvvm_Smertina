package com.example.mvvm_smertina.preesentations;
import androidx.recyclerview.widget.RecyclerView;
import androidx.databinding.BindingAdapter;

import com.example.mvvm_smertina.domains.models.Day;

import java.util.List;
public class BindingAdapters {

    // Аннотация для создания кастомного атрибута app:days в XML
    @BindingAdapter("app:days")

    // Статический метод, который будет вызван при использовании атрибута app:days
    public static void setDays(RecyclerView recyclerView, List<Day> days) {
        // Проверяем, что у RecyclerView установлен адаптер типа DayAdapter
        if (recyclerView.getAdapter() instanceof DayAdapter) {
            // Приводим адаптер к типу DayAdapter
            DayAdapter adapter = (DayAdapter) recyclerView.getAdapter();
            // Передаем список дней в адаптер
            adapter.setDays(days);
        }
    }
}