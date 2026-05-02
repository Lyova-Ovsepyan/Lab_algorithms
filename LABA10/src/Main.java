import java.io.*;
import java.util.*;

public class Main {

    static class TestRecord {
        final double minTemp;
        final double avgTimeMs;
        final double avgError;
        final int avgIterations;
        final double bestX;
        final double bestF;

        TestRecord(double minTemp, double avgTimeMs, double avgError,
                   int avgIterations, double bestX, double bestF) {
            this.minTemp = minTemp;
            this.avgTimeMs = avgTimeMs;
            this.avgError = avgError;
            this.avgIterations = avgIterations;
            this.bestX = bestX;
            this.bestF = bestF;
        }
    }

    public static void main(String[] args) {
        System.out.println("=" .repeat(60));
        System.out.println("ЛАБОРАТОРНАЯ РАБОТА №10 - МЕТОД ОТЖИГА");
        System.out.println("=" .repeat(60));
        System.out.println();
        System.out.println("Целевая функция: F(x) = x² + 10 - 10·cos(2πx)");
        System.out.println("Глобальный минимум: x = 0, F(0) = 0");
        System.out.println();

        // Параметры эксперимента
        double initialTemp = 1000.0;
        double startX = 5.0;
        int attemptsPerTemp = 30;

        // Разные значения минимальной температуры
        double[] minTemps = {10.0, 5.0, 1.0, 0.5, 0.1, 0.05, 0.01, 0.005, 0.001};

        List<TestRecord> results = new ArrayList<>();

        System.out.println("Параметры эксперимента:");
        System.out.printf("  Начальная температура: %.1f\n", initialTemp);
        System.out.printf("  Начальная точка: %.1f\n", startX);
        System.out.printf("  Попыток на каждую minTemp: %d\n", attemptsPerTemp);
        System.out.println();
        System.out.println("-".repeat(80));
        System.out.printf("%-12s | %-12s | %-12s | %-12s | %s\n",
                "MinTemp", "Время(мс)", "Ошибка", "Итерации", "Лучший x");
        System.out.println("-".repeat(80));

        for (double minTemp : minTemps) {
            SimulatedAnnealing.Result result = SimulatedAnnealing.optimizeMultiple(
                    startX, initialTemp, minTemp, attemptsPerTemp, 42L
            );

            TestRecord record = new TestRecord(
                    minTemp, result.getTimeMs(), result.getError(),
                    result.iterations, result.bestX, result.bestF
            );
            results.add(record);

            System.out.printf(Locale.US, "%-12.4f | %-12.3f | %-12.2e | %-12d | %.6f\n",
                    minTemp, record.avgTimeMs, record.avgError, record.avgIterations, record.bestX);
        }

        System.out.println("-".repeat(80));
        System.out.println();

        // Сохраняем результаты в CSV
        saveToCSV(results);

        // Вывод сводной таблицы
        printSummaryTable(results);

        System.out.println("\nРезультаты сохранены в laba10_results.csv");
        System.out.println("Запустите plot_graphs.py для построения графиков");
    }

    static void saveToCSV(List<TestRecord> results) {
        try (PrintWriter w = new PrintWriter(new FileWriter("laba10_results.csv"))) {
            w.println("MinTemp,Time_ms,Error,Iterations,BestX,BestF");
            for (TestRecord r : results) {
                w.printf(Locale.US, "%.6f,%.3f,%.6e,%d,%.8f,%.8f\n",
                        r.minTemp, r.avgTimeMs, r.avgError, r.avgIterations, r.bestX, r.bestF);
            }
        } catch (IOException e) {
            System.out.println("Ошибка записи CSV: " + e.getMessage());
        }
    }

    static void printSummaryTable(List<TestRecord> results) {
        System.out.println("\n" + "=" .repeat(60));
        System.out.println("СВОДНАЯ ТАБЛИЦА РЕЗУЛЬТАТОВ");
        System.out.println("=" .repeat(60));
        System.out.printf("%-12s | %-12s | %-12s | %-12s\n",
                "MinTemp", "Время(мс)", "Ошибка", "Итерации");
        System.out.println("-".repeat(55));

        for (TestRecord r : results) {
            System.out.printf(Locale.US, "%-12.4f | %-12.3f | %-12.2e | %-12d\n",
                    r.minTemp, r.avgTimeMs, r.avgError, r.avgIterations);
        }
        System.out.println("=" .repeat(60));
    }
}