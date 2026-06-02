package com.example.mvvm_smertina.domains.models;

import java.util.List;

public class WeatherResponse {
    public Fact fact;
    public List<Forecast> forecasts;

    public static class Fact {
        public int temp;
        public String condition;
    }

    public static class Forecast {
        public String date;
        public List<Hour> hours;

        public static class Hour {
            public int temp;
            public String condition;
        }
    }
}