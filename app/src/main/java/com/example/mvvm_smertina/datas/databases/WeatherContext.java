package com.example.mvvm_smertina.datas.databases;
import android.content.ContentValues;
import android.database.Cursor;

import com.example.mvvm_smertina.domains.models.Day;

import java.util.ArrayList;
import java.util.List;
public class WeatherContext {
    // Объявление статического метода allDays, возвращающего ArrayList объектов Day
    public static ArrayList<Day> allDays() {
        // Создание нового пустого ArrayList для хранения дней
        ArrayList<Day> days = new ArrayList<>();
        // Выполнение запроса к таблице "Days" (выбор всех колонок, без условий)
        Cursor cursor = DbContext.sqliteDatabase.query(
                "Days", null, null, null, null, null, null);

        // Проверка: если курсор пустой (нет записей), возвращаем пустой список
        if (cursor.moveToFirst() == false) return days;
        // Начало цикла для обхода всех записей в курсоре
        do {
            // Создание нового объекта Day из данных текущей строки курсора
            Day day = new Day(
                    cursor.getString(1), // Получение строки из колонки 1 (название дня)
                    cursor.getInt(2),    // Получение целого числа из колонки 2 (температура)
                    cursor.getString(3)  // Получение строки из колонки 3 (описание погоды)
            );
            // Добавление созданного объекта Day в ArrayList
            days.add(day);
            // Продолжаем цикл, пока есть следующая запись в курсоре
        } while (cursor.moveToNext());
        // Закрытие курсора (освобождение ресурсов)
        cursor.close();
        // Возврат заполненного списка дней
        return days;
    }

    // Объявление статического метода Save для сохранения списка дней в БД
    public static void Save(List<Day> days) {
        // Удаление всех старых записей из таблицы "Days" (очистка таблицы)
        DbContext.sqliteDatabase.delete("Days", null, null);

        // Начало цикла перебора всех дней из переданного списка
        for (Day day : days) {
            // Создание объекта ContentValues для хранения данных одной строки
            ContentValues cvDay = new ContentValues();

            // Добавление значения поля Name в ContentValues
            cvDay.put("Name", day.Name);

            // Добавление значения поля Temp в ContentValues
            cvDay.put("Temp", day.Temp);

            // Добавление значения поля Condition в ContentValues
            cvDay.put("Condition", day.Condition);

            // Вставка новой строки в таблицу "Days" с данными из ContentValues
            DbContext.sqliteDatabase.insert("Days", null, cvDay);
        }
    }
}
