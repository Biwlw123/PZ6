package com.bulavin;

public class Main {
    public static void main(String[] args) {
        System.out.println("Практическая работа №6 - Система автозаправок");
        System.out.println("Многопоточность: Производитель-Потребитель");
        System.out.println("Автор: Bulavin");
        System.out.println("=".repeat(50));

        try {
            Menu menu = new Menu();
            menu.showMainMenu();
        } catch (Exception e) {
            System.err.println("Критическая ошибка: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("Программа завершена. До свидания!");
    }
}