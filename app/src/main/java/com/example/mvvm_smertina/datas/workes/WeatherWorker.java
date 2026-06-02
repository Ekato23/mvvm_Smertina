package com.example.mvvm_smertina.datas.workes;
import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.mvvm_smertina.datas.apis.WeatherApi;
import com.example.mvvm_smertina.datas.callbacks.MyResponseCallback;
import com.example.mvvm_smertina.datas.databases.WeatherContext;
import com.example.mvvm_smertina.domains.models.Day;
import com.example.mvvm_smertina.domains.models.WeatherResponse;
import com.example.mvvm_smertina.preesentations.utils.DataNotifier;
import com.google.gson.GsonBuilder;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
public class WeatherWorker extends Worker {
    // Тег для логирования (идентификация в LogCat)
    String TAG = "WeatherWorker";
    // Счетчик для синхронизации (ждем завершения запроса)
    CountDownLatch _latch = new CountDownLatch(1);

    public WeatherWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    // Главный метод Worker'a (выполняется в фоновом потоке)
    @NonNull
    @Override
    public Result doWork() {
        // Логируем начало выполнения запроса
        Log.d(TAG, "Выполнение запроса получения погоды");
        try {
            // Создаем экземпляр WeatherApi с координатами (58,56) и колбэком
            WeatherApi weatherApi = new WeatherApi(58, 56, ResponseWeather);
            // Запускаем асинхронный запрос к API
            weatherApi.execute();
            // Ожидаем получение погоды в течение 30 секунд
            boolean completed = _latch.await(30, TimeUnit.SECONDS);
            // Если запрос не выполнен (таймаут)
            if (!completed) {
                // Сообщаем о неудаче
                Log.e(TAG, "Request failed");
                return Result.failure();
            } else {
                // Уведомляем подписчиков об обновлении данных
                DataNotifier.getInstance().notifyUpdate();
                // Сообщаем об успешном выполнении
                return Result.success();
            }
        } catch (InterruptedException e) {
            // Если случилась внутренняя ошибка, сообщаем о неудаче
            return Result.failure();
        }
    }

    // Колбэк для обработки ответа от WeatherApi. Выполняется при получении данных от API.
    MyResponseCallback ResponseWeather = new MyResponseCallback() {
        @Override
        public void onCompile(String result) {
            // Создаем пустой список для объектов Day
            List<Day> daysList = new ArrayList<>();
            // Парсим JSON строку в объект WeatherResponse
            WeatherResponse weatherResponse = new GsonBuilder().create().fromJson(
                    result,
                    WeatherResponse.class
            );
            // Перебираем все прогнозы из ответа (по дням)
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
            // Вызываем сохранение полученной погоды в БД
            WeatherContext.Save(daysList);
            // Завершаем ожидание Worker'a (освобождаем блокировку)
            _latch.countDown();
        }

        @Override
        public void onError(String error) {
            // Логируем ошибку
            Log.e(TAG, "Weather API Error: " + error);
            // Завершаем ожидание Worker'a (освобождаем блокировку)
            _latch.countDown();
        }
    };

    public Integer avgTemp(List<WeatherResponse.Forecast.Hour> hours) {
        // Переменная для суммы температур (тип Float для точности)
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
    // Находит самое часто встречающееся погодное условие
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
