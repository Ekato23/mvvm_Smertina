package com.example.mvvm_smertina.preesentations;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mvvm_smertina.R;
import com.example.mvvm_smertina.databinding.ItemDayBinding;
import com.example.mvvm_smertina.domains.models.Day;
import java.util.ArrayList;
import java.util.List;
public class DayAdapter extends RecyclerView.Adapter<DayAdapter.DayViewHolder> {
    // Публичный список дней, инициализированный пустым ArrayList
    public List<Day> days = new ArrayList<>();

    // Метод создания нового ViewHolder'a
    @NonNull
    @Override
    public DayAdapter.DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Инфлейтим layout c Data Binding
        ItemDayBinding binding = DataBindingUtil.inflate(
                LayoutInflater.from(parent.getContext()), // Получаем LayoutInflater из контекста
                R.layout.item_day, // ID layout файла
                parent, // Родительская ViewGroup
                false // Не присоединять сразу
        );
        // Создаем и возвращаем новый ViewHolder с binding
        return new DayViewHolder(binding);
    }

    // Метод привязки данных к View на определенной позиции
    @Override
    public void onBindViewHolder(@NonNull DayAdapter.DayViewHolder holder, int position) {
        // Получаем объект Day из списка по позиции
        Day day = days.get(position);
        // Вызываем метод bind у ViewHolder'a для привязки данных
        holder.bind(day);
    }

    // Метод возвращает количество элементов в списке
    @Override
    public int getItemCount() {
        // Возвращаем размер списка дней
        return days.size();
    }

    // Метод для обновления списка дней в адаптере
    public void setDays(List<Day> days) {
        // Если переданный список равен null
        if (days == null) {
            // Создаем новый пустой список
            this.days = new ArrayList<>();
        } else {
            // Иначе используем переданный список
            this.days = days;
        }
        // Уведомляем RecyclerView, что данные изменились
        notifyDataSetChanged();
    }

    static class DayViewHolder extends RecyclerView.ViewHolder {
        // Поле для хранения Binding (final - неизменяемое)
        final ItemDayBinding binding;

        // Конструктор ViewHolder'a
        public DayViewHolder(ItemDayBinding binding) {
            // Вызываем конструктор родителя с корневым View
            super(binding.getRoot());
            // Сохраняем binding в поле
            this.binding = binding;
        }

        // Метод для привязки данных Day к View через Binding
        void bind(Day day) {
            // Устанавливаем объект Day в переменную day в layout
            binding.setDay(day);
            // Принудительно выполняем все привязки данных
            binding.executePendingBindings();
        }
    }
}
