package com.bulavin;

import java.util.ArrayList;
import java.util.List;

class GasStationManager { // Убрал public
    private final List<GasStation> gasStations;

    public GasStationManager() {
        this.gasStations = new ArrayList<>();
        initializeGasStations();
    }

    private void initializeGasStations() {
        // Создаем несколько автозаправок по умолчанию
        gasStations.add(new GasStation(1, "АЗС 'Стандарт'"));
        gasStations.add(new GasStation(2, "АЗС 'Эко-Топливо'"));
        gasStations.add(new GasStation(3, "АЗС 'Выгодная'"));
        gasStations.add(new GasStation(4, "АЗС 'Премиум'"));
    }

    public List<GasStation> getAllGasStations() {
        // Удаляем просроченные товары перед возвратом
        for (GasStation station : gasStations) {
            station.removeExpiredProducts();
        }
        return new ArrayList<>(gasStations);
    }

    public GasStation getGasStation(int id) {
        for (GasStation station : gasStations) {
            if (station.getId() == id) {
                station.removeExpiredProducts();
                return station;
            }
        }
        return null;
    }

    public void printAllGasStations() {
        System.out.println("\n=== ТЕКУЩИЙ АССОРТИМЕНТ АВТОЗАПРАВОК ===");
        List<GasStation> stations = getAllGasStations();

        if (stations.isEmpty()) {
            System.out.println("Нет доступных автозаправок.");
            return;
        }

        for (GasStation station : stations) {
            station.printInfo();
        }
    }

    public int getGasStationCount() {
        return gasStations.size();
    }
}