package com.example.mvvm_smertina.datas.databases;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
public class DbContext extends SQLiteOpenHelper {
    // Объявление статической переменной для хранения экземпляра базы данных
    public static SQLiteDatabase sqliteDatabase;

    public DbContext(Context context) {
        super(context, "DbWeather", null, 1);
        // Получение экземпляра базы данных для записи и сохранение в статическую
        sqliteDatabase = this.getWritableDatabase();
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        // Выполнение SQL-запроса для создания таблицы Days
        sqLiteDatabase.execSQL(
                // SQL-запрос: создание таблицы с колонками Id, Name, Temp, Condition
                "CREATE TABLE Days (" +
                        "Id INTEGER PRIMARY KEY AUTOINCREMENT, " + // Поле Id -
                        "Name TEXT NOT NULL, " + // Поле Name -
                        "Temp INTEGER NOT NULL, " + // Поле Temp -
                        "Condition TEXT NOT NULL);" // Поле Condition -
        );
    }

    // Переопределенный метод onUpgrade (вызывается при обновлении версии БД)
    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        // Пустая реализация (при обновлении версии ничего не делаем)
    }
}
