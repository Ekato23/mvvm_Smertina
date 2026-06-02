package com.example.mvvm_smertina.viewmodels;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.mvvm_smertina.datas.apis.WeatherApi;
import com.example.mvvm_smertina.datas.callbacks.MyResponseCallback;
import com.example.mvvm_smertina.domains.models.Day;
import com.example.mvvm_smertina.domains.models.WeatherResponse;
import com.google.gson.GsonBuilder;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
public class DayViewModel extends ViewModel {
    // Приватное изменяемое поле для списка дней
    MutableLiveData<List<Day>> _days = new MutableLiveData<>();
    // Публичное неизменяемое поле для наблюдения за списком дней
    public LiveData<List<Day>> days = _days;
    // Приватное поле для хранения текущей температуры
    MutableLiveData<String> _nowTemp = new MutableLiveData<>();
    // Публичное поле для наблюдения за текущей температурой
    public LiveData<String> nowTemp = _nowTemp;
    // Приватное поле для хранения текущего погодного условия
    MutableLiveData<String> _condition = new MutableLiveData<>();
    // Публичное поле для наблюдения за погодным условием
    public LiveData<String> condition = _condition;

    // Конструктор ViewModel, вызывается при создании
    public DayViewModel() {
        // Создаем экземпляр WeatherApi с координатами (58,56) и колбэком
        WeatherApi weatherApi = new WeatherApi(58, 56, ResponseWeather);
        // Запускаем асинхронный запрос к API
        weatherApi.execute();
    }

    // Колбэк для обработки ответа от WeatherApi
    MyResponseCallback ResponseWeather = new MyResponseCallback() {
        // Метод вызывается при успешном получении данных
        @Override
        public void onCompile(String result) {
            // Создаем пустой список для объектов Day
            List<Day> daysList = new ArrayList<>();
            // Парсим JSON строку в объект WeatherResponse
            WeatherResponse weatherResponse = new GsonBuilder().create().fromJson(
                    result,
                    WeatherResponse.class
            );
            // Перебираем все прогнозы из ответа
            for (WeatherResponse.Forecast forecast : weatherResponse.forecasts) {
                // Пропускаем прогнозы без почасовых данных
                if (forecast.hours.isEmpty()) continue;
                // Вычисляем среднюю температуру за день
                Integer avgTemp = avgTemp(forecast.hours);
                // Получаем название дня недели из даты
                String nameDay = getDayOfWeek(forecast.date);
                // Определяем преобладающее погодное условие за день
                String condition = getDayCondition(forecast.hours);
                // Создаем новый объект Day
                Day day = new Day(nameDay, avgTemp, condition);
                // Добавляем день в список
                daysList.add(day);
            }
            // Обновляем LiveData списком дней (UI обновляется автоматически)
            _days.setValue(daysList);
            // Обновляем LiveData текущей температурой с символом градуса
            _nowTemp.setValue(weatherResponse.fact.temp + "°");
            // Обновляем LiveData текущим погодным условием
            _condition.setValue(weatherResponse.fact.condition);
        }

        // Метод вызывается при ошибке запроса
        @Override
        public void onError(String error) {
            // Логируем ошибку
            android.util.Log.e("DayViewModel", "Weather API Error: " + error);
        }
    };

    public Integer avgTemp(List<WeatherResponse.Forecast.Hour> hours) {
        // Переменная для суммы температур (тип Float)
        Float sumTemp = 0f;
        // Суммируем температуру каждого часа
        for (WeatherResponse.Forecast.Hour hour : hours) {
            sumTemp += hour.temp;
        }
        // Вычисляем среднее арифметическое
        Float avgTemp = sumTemp / hours.size();
        // Округляем до ближайшего целого и возвращаем
        return Math.round(avgTemp);
    }

    // Метод преобразования даты в название дня недели
    public String getDayOfWeek(String dateString) {
        // Парсим строку даты в объект LocalDate
        LocalDate date = LocalDate.parse(dateString);
        // Возвращаем полное название дня недели на английском
        return date.getDayOfWeek().getDisplayName(TextStyle.FULL, new Locale("en"));
    }

    // Метод определения преобладающей погоды за день
    public String getDayCondition(List<WeatherResponse.Forecast.Hour> hours) {
        // Создаем карту для подсчета частоты каждого условия
        Map<String, Integer> conditionCount = new HashMap<>();
        // Перебираем все часы и считаем повторяющиеся условия
        for (WeatherResponse.Forecast.Hour hour : hours) {
            // Проверяем, что условие не null и не пустое
            if (hour.condition != null && !hour.condition.isEmpty()) {
                // Увеличиваем счетчик для данного условия на 1
                conditionCount.put(hour.condition, conditionCount.getOrDefault(hour.condition, 0) + 1);
            }
        }
        // Переменная для самого частого условия
        String mostFrequentCondition = null;
        // Переменная для максимального количества повторений
        int maxCount = 0;
        // Перебираем все записи в карте
        for (Map.Entry<String, Integer> entry : conditionCount.entrySet()) {
            // Если текущее условие встречается чаще
            if (entry.getValue() > maxCount) {
                // Запоминаем новое максимальное значение
                maxCount = entry.getValue();
                // Запоминаем самое частое условие
                mostFrequentCondition = entry.getKey();
            }
        }
        // Возвращаем самую частую погоду за день
        return mostFrequentCondition;
    }
}
