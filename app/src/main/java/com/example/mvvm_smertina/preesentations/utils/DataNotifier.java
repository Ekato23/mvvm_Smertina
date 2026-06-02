package com.example.mvvm_smertina.preesentations.utils;
import java.util.ArrayList;
import java.util.List;
public class DataNotifier {
    // Статическая переменная для хранения единственного экземпляра
    static DataNotifier _instance;
    // Список слушателей
    List<Runnable> _listeners = new ArrayList<>();

    // Статический метод для получения единственного экземпляра
    public static DataNotifier getInstance() {
        // Проверка: если экземпляр ещё не создан
        if (_instance == null) {
            // Создание нового экземпляра
            _instance = new DataNotifier();
        }
        // Возврат существующего или только что созданного экземпляра
        return _instance;
    }

    // Метод для подписки слушателя на уведомления
    public void subscribe(Runnable listener) {
        // Добавление переданного слушателя в список
        _listeners.add(listener);
    }

    // Метод для уведомления всех подписчиков об изменении данных
    public void notifyUpdate() {
        // Цикл перебора всех слушателей в списке
        for (Runnable listener : _listeners) {
            // Выполнение кода каждого подписчика (запуск его метода)
            listener.run();
        }
    }
}
