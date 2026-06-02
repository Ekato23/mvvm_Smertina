package com.example.mvvm_smertina.domains.models;
public class Day {
    // название дня недели
    public String Name;
    // Поле для температуры
    public Integer Temp;
    // Поле для описания погоды
    public String Condition;

    public Day(String name, int temp, String condition) {
        // Присваиваем полю Name значение параметра name
        this.Name = name;
        // Присваиваем полю Temp значение параметра temp
        this.Temp = temp;
        // Присваиваем полю Condition значение параметра condition
        this.Condition = condition;
    }

    // Публичный метод, возвращающий температуру с символом градуса
    public String getTemp() {
        // Возвращаем значение поля Temp и добавляем значок градуса
        return this.Temp + "°";
    }
}
