package com.example.mvvm_smertina.datas.apis;
import android.os.AsyncTask;
import android.util.Log;

import com.example.mvvm_smertina.datas.callbacks.MyResponseCallback;

import org.jsoup.Connection;
import org.jsoup.Jsoup;
import java.io.IOException;
public class WeatherApi extends AsyncTask<Void, Void, String> {
    // Поле для хранения URL запроса
    String url;
    // Поле для хранения callback (интерфейса для возврата результата)
    MyResponseCallback callback;

    public WeatherApi(double lat, double lon, MyResponseCallback callback) {
        // Формируем URL для API Яндекс.Погоды
        // Подставляем широту и долготу в строку запроса
        this.url = "https://api.weather.yandex.ru/v2/forecast?lat=" + lat + "&lon=" + lon;
        // Сохраняем callback в поле класса
        this.callback = callback;
    }

    @Override
    protected String doInBackground(Void... voids) {
        try {
            // Начинаем построение HTTP запроса через Jsoup
            Connection.Response response = Jsoup.connect(url) // Подключаемся к URL
                    .ignoreContentType(true) // Игнорируем тип контента (принимаем любой ответ)
                    .ignoreHttpErrors(true) // Игнорируем HTTP ошибки (не выкидывать исключения при 404, 500)
                    .method(Connection.Method.GET) // Устанавливаем метод запроса GET
                    .header("X-Yandex-Weather-Key", "demo_yandex_weather_api_key_ca6d09349ba0") // API ключ
                    .execute(); // Выполняем запрос
            // Тернарный оператор: если статус 200 (успех), возвращаем тело ответа
            // Иначе возвращаем текст ошибки с телом ответа
            return response.statusCode() == 200 ?
                    response.body() : "Error: " + response.body();
        } catch (IOException e) {
            // Если произошла ошибка ввода-вывода (нет интернета, таймаут и т.д.)
            // Возвращаем сообщение об ошибке
            return "Error: " + e.getMessage();
        }
    }

    // Метод, выполняющийся после завершения doInBackground
    // Получает результат из doInBackground как параметр result
    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);

        // Проверяем, начинается ли результат с "Error"
        if (result.startsWith("Error")) {
            // Логируем ошибку с тегом "WeatherApi"
            Log.e("WeatherApi", result);

            // Вызываем метод onError у callback, передавая ошибку
            callback.onError(result);

        } else {
            // Логируем успешный ответ с тегом "WeatherApi"
            Log.d("WeatherApi", result);

            // Вызываем метод onCompile у callback, передавая результат
            callback.onCompile(result);
        }
    }
}
