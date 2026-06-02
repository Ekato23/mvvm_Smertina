package com.example.mvvm_smertina.preesentations;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;
import com.example.mvvm_smertina.databinding.ActivityMainBinding;
import com.example.mvvm_smertina.preesentations.DayAdapter;
import com.example.mvvm_smertina.viewmodels.DayViewModel;
import java.util.ArrayList;

import com.example.mvvm_smertina.R;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    // Поле для хранения Data Binding activity_main.xml
    ActivityMainBinding binding;
    // Поле для хранения ViewModel
    DayViewModel viewModel;
    // Поле для хранения адаптера RecyclerView
    DayAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Инициализация Data Binding для activity_main.xml
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main);
        // Получение экземпляра ViewModel (один на всю жизнь Activity)
        viewModel = new ViewModelProvider(this).get(DayViewModel.class);
        // Установка ViewModel в Binding для привязки данных в XML
        binding.setViewModel(viewModel);
        // Установка LifecycleOwner для автоматического обновления UI
        binding.setLifecycleOwner(this);
        // Настройка RecyclerView
        setupRecyclerView();
    }

    private void setupRecyclerView() {
        // Проверяем, создан ли адаптер
        if (adapter == null) {
            // Если адаптер не создан, создаем новый
            adapter = new DayAdapter();
            // Устанавливаем адаптер в RecyclerView из binding
            binding.recyclerView.setAdapter(adapter);
        } else {
            // Если адаптер уже существует, получаем его из RecyclerView
            adapter = (DayAdapter) binding.recyclerView.getAdapter();
        }

        // Наблюдаем за изменением списка дней в ViewModel
        viewModel.days.observe(this, days -> {
            // Если список дней не null
            if (days != null) {
                // Передаем список в адаптер
                adapter.setDays(days);
            } else {
                // Если список null, передаем пустой список для очистки
                adapter.setDays(new ArrayList<>());
            }
        });
    }
}