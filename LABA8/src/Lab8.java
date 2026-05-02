import java.util.*;
import java.io.*;

public class Lab8 {

    public static class TestResult {
        int series;
        int elements;

        // Binary Heap
        double binaryFindMinAvg;
        double binaryFindMinMax;
        double binaryDeleteMinAvg;
        double binaryDeleteMinMax;
        double binaryInsertAvg;
        double binaryInsertMax;

        // Binomial Heap
        double binomialFindMinAvg;
        double binomialFindMinMax;
        double binomialDeleteMinAvg;
        double binomialDeleteMinMax;
        double binomialInsertAvg;
        double binomialInsertMax;

        public TestResult(int series, int elements) {
            this.series = series;
            this.elements = elements;
        }
    }

    public static void main(String[] args) {
        List<TestResult> allResults = new ArrayList<>();
        int operations = 1000;

        System.out.println("=".repeat(60));
        System.out.println("ЛАБОРАТОРНАЯ РАБОТА №8");
        System.out.println("Сравнение Binary Heap и Binomial Heap");
        System.out.println("Овсепян Лёва, КС-36");
        System.out.println("=".repeat(60));
        System.out.println();

        // Серии тестов: N = 10^i, i от 3 до 7
        for (int i = 3; i <= 7; i++) {
            int N = (int) Math.pow(10, i);
            System.out.println(">>> СЕРИЯ " + (i - 2) + ": N = 10^" + i + " = " + N + " элементов");
            System.out.println("    Заполнение кучи...");
            System.out.flush();

            TestResult result = testHeaps(N, operations);
            allResults.add(result);

            System.out.printf("    Binary Heap:   findMin avg=%.2f нс (max=%.2f) | deleteMin avg=%.2f нс (max=%.2f) | insert avg=%.2f нс (max=%.2f)%n",
                    result.binaryFindMinAvg, result.binaryFindMinMax,
                    result.binaryDeleteMinAvg, result.binaryDeleteMinMax,
                    result.binaryInsertAvg, result.binaryInsertMax);
            System.out.printf("    Binomial Heap: findMin avg=%.2f нс (max=%.2f) | deleteMin avg=%.2f нс (max=%.2f) | insert avg=%.2f нс (max=%.2f)%n",
                    result.binomialFindMinAvg, result.binomialFindMinMax,
                    result.binomialDeleteMinAvg, result.binomialDeleteMinMax,
                    result.binomialInsertAvg, result.binomialInsertMax);
            System.out.println();
        }

        printSummaryTable(allResults);
        saveToCSV(allResults);
        generatePythonPlotScript();

        System.out.println("\n" + "=".repeat(60));
        System.out.println("ГОТОВО!");
        System.out.println("Файлы созданы: laba8_results.csv, plot_graph.py");
        System.out.println("Запустите 'python plot_graph.py' для построения графиков");
        System.out.println("=".repeat(60));
    }

    static TestResult testHeaps(int N, int operations) {
        int series = (int)(Math.log10(N)) - 2; // 10^3 -> 1, 10^7 -> 5
        TestResult result = new TestResult(series, N);
        Random random = new Random(42);

        // Генерируем случайные данные для заполнения кучи
        Integer[] data = new Integer[N];
        for (int i = 0; i < N; i++) {
            data[i] = random.nextInt(Integer.MAX_VALUE);
        }

        // Новые значения для insert тестов
        Integer[] newValues = new Integer[operations];
        for (int i = 0; i < operations; i++) {
            newValues[i] = random.nextInt(Integer.MAX_VALUE);
        }

        // ========== BINARY HEAP ==========
        BinaryHeap<Integer> binaryHeap = new BinaryHeap<>();

        // Заполнение кучи N элементами
        long fillStart = System.nanoTime();
        for (Integer val : data) {
            binaryHeap.insert(val);
        }
        long fillTime = (System.nanoTime() - fillStart) / 1000000;
        System.out.printf("    Binary Heap заполнена за %d мс%n", fillTime);

        // 1. findMin - 1000 раз
        long[] binaryFindMinTimes = new long[operations];
        for (int i = 0; i < operations; i++) {
            long start = System.nanoTime();
            binaryHeap.findMin();
            binaryFindMinTimes[i] = System.nanoTime() - start;
        }
        result.binaryFindMinAvg = averageTime(binaryFindMinTimes);
        result.binaryFindMinMax = maxSingleTime(binaryFindMinTimes);

        // 2. deleteMin - 1000 раз (восстанавливаем кучу перед тестом)
        binaryHeap = new BinaryHeap<>();
        for (Integer val : data) {
            binaryHeap.insert(val);
        }

        long[] binaryDeleteMinTimes = new long[operations];
        for (int i = 0; i < operations && binaryHeap.size() > 0; i++) {
            long start = System.nanoTime();
            binaryHeap.deleteMin();
            binaryDeleteMinTimes[i] = System.nanoTime() - start;
        }
        result.binaryDeleteMinAvg = averageTime(binaryDeleteMinTimes);
        result.binaryDeleteMinMax = maxSingleTime(binaryDeleteMinTimes);

        // 3. insert - 1000 раз
        long[] binaryInsertTimes = new long[operations];
        for (int i = 0; i < operations; i++) {
            long start = System.nanoTime();
            binaryHeap.insert(newValues[i]);
            binaryInsertTimes[i] = System.nanoTime() - start;
        }
        result.binaryInsertAvg = averageTime(binaryInsertTimes);
        result.binaryInsertMax = maxSingleTime(binaryInsertTimes);

        // ========== BINOMIAL HEAP ==========
        BinomialHeap<Integer> binomialHeap = new BinomialHeap<>();

        // Заполнение кучи N элементами
        fillStart = System.nanoTime();
        for (Integer val : data) {
            binomialHeap.insert(val);
        }
        fillTime = (System.nanoTime() - fillStart) / 1000000;
        System.out.printf("    Binomial Heap заполнена за %d мс%n", fillTime);

        // 1. findMin
        long[] binomialFindMinTimes = new long[operations];
        for (int i = 0; i < operations; i++) {
            long start = System.nanoTime();
            binomialHeap.findMin();
            binomialFindMinTimes[i] = System.nanoTime() - start;
        }
        result.binomialFindMinAvg = averageTime(binomialFindMinTimes);
        result.binomialFindMinMax = maxSingleTime(binomialFindMinTimes);

        // 2. deleteMin
        binomialHeap = new BinomialHeap<>();
        for (Integer val : data) {
            binomialHeap.insert(val);
        }

        long[] binomialDeleteMinTimes = new long[operations];
        for (int i = 0; i < operations && binomialHeap.size() > 0; i++) {
            long start = System.nanoTime();
            binomialHeap.deleteMin();
            binomialDeleteMinTimes[i] = System.nanoTime() - start;
        }
        result.binomialDeleteMinAvg = averageTime(binomialDeleteMinTimes);
        result.binomialDeleteMinMax = maxSingleTime(binomialDeleteMinTimes);

        // 3. insert
        long[] binomialInsertTimes = new long[operations];
        for (int i = 0; i < operations; i++) {
            long start = System.nanoTime();
            binomialHeap.insert(newValues[i]);
            binomialInsertTimes[i] = System.nanoTime() - start;
        }
        result.binomialInsertAvg = averageTime(binomialInsertTimes);
        result.binomialInsertMax = maxSingleTime(binomialInsertTimes);

        return result;
    }

    // Среднее время (в наносекундах)
    static double averageTime(long[] times) {
        long sum = 0;
        for (long time : times) {
            sum += time;
        }
        return (double) sum / times.length;
    }

    // Максимальное время одной операции (в наносекундах)
    static double maxSingleTime(long[] times) {
        long max = 0;
        for (long time : times) {
            if (time > max) max = time;
        }
        return max;
    }

    static void printSummaryTable(List<TestResult> results) {
        System.out.println("\n" + "=".repeat(110));
        System.out.println("СВОДНАЯ ТАБЛИЦА РЕЗУЛЬТАТОВ (время в наносекундах)");
        System.out.println("=".repeat(110));

        System.out.printf("%-8s | %-10s | %-20s | %-20s | %-20s%n",
                "Серия", "N", "Операция", "Binary Heap", "Binomial Heap");
        System.out.println("-".repeat(110));

        String[] ops = {"findMin", "deleteMin", "insert"};

        for (TestResult r : results) {
            System.out.printf("%-8d | %-10d | %-20s | %-20.2f | %-20.2f%n",
                    r.series, r.elements, ops[0],
                    r.binaryFindMinAvg, r.binomialFindMinAvg);
            System.out.printf("%-8s | %-10s | %-20s | %-20.2f | %-20.2f%n",
                    "", "", ops[1],
                    r.binaryDeleteMinAvg, r.binomialDeleteMinAvg);
            System.out.printf("%-8s | %-10s | %-20s | %-20.2f | %-20.2f%n",
                    "", "", ops[2],
                    r.binaryInsertAvg, r.binomialInsertAvg);
            System.out.println("-".repeat(110));
        }

        System.out.println("\n" + "=".repeat(110));
        System.out.println("МАКСИМАЛЬНОЕ ВРЕМЯ ОДНОЙ ОПЕРАЦИИ (нс):");
        System.out.println("=".repeat(110));

        for (TestResult r : results) {
            System.out.printf("%-8d | %-10d | %-20s | %-20.2f | %-20.2f%n",
                    r.series, r.elements, "findMin",
                    r.binaryFindMinMax, r.binomialFindMinMax);
            System.out.printf("%-8s | %-10s | %-20s | %-20.2f | %-20.2f%n",
                    "", "", "deleteMin",
                    r.binaryDeleteMinMax, r.binomialDeleteMinMax);
            System.out.printf("%-8s | %-10s | %-20s | %-20.2f | %-20.2f%n",
                    "", "", "insert",
                    r.binaryInsertMax, r.binomialInsertMax);
            System.out.println("-".repeat(110));
        }
    }

    static void saveToCSV(List<TestResult> results) {
        try (PrintWriter w = new PrintWriter(new FileWriter("laba8_results.csv"))) {
            w.println("Series,N,Binary_FindMin_Avg,Binary_DeleteMin_Avg,Binary_Insert_Avg," +
                    "Binomial_FindMin_Avg,Binomial_DeleteMin_Avg,Binomial_Insert_Avg," +
                    "Binary_FindMin_Max,Binary_DeleteMin_Max,Binary_Insert_Max," +
                    "Binomial_FindMin_Max,Binomial_DeleteMin_Max,Binomial_Insert_Max");

            for (TestResult r : results) {
                w.printf(Locale.US, "%d,%d,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f%n",
                        r.series, r.elements,
                        r.binaryFindMinAvg, r.binaryDeleteMinAvg, r.binaryInsertAvg,
                        r.binomialFindMinAvg, r.binomialDeleteMinAvg, r.binomialInsertAvg,
                        r.binaryFindMinMax, r.binaryDeleteMinMax, r.binaryInsertMax,
                        r.binomialFindMinMax, r.binomialDeleteMinMax, r.binomialInsertMax);
            }
            System.out.println("\n✓ Результаты сохранены в laba8_results.csv");
        } catch (IOException e) {
            System.out.println("Ошибка CSV: " + e.getMessage());
        }
    }

    static void generatePythonPlotScript() {
        String script =
                "#!/usr/bin/env python3\n" +
                        "# -*- coding: utf-8 -*-\n" +
                        "\"\"\"\n" +
                        "Скрипт для построения графиков сравнения Binary Heap и Binomial Heap\n" +
                        "Запуск: python plot_graph.py\n" +
                        "\"\"\"\n\n" +
                        "import pandas as pd\n" +
                        "import matplotlib.pyplot as plt\n" +
                        "import numpy as np\n\n" +
                        "# Настройка русских шрифтов\n" +
                        "plt.rcParams['font.family'] = 'DejaVu Sans'\n" +
                        "plt.rcParams['axes.unicode_minus'] = False\n\n" +
                        "# Чтение данных\n" +
                        "df = pd.read_csv('laba8_results.csv')\n" +
                        "N_values = df['N'].values\n" +
                        "series = df['Series'].values\n\n" +
                        "print(\"Данные загружены:\")\n" +
                        "print(df.to_string())\n\n" +
                        "# Создание графиков\n" +
                        "plt.style.use('seaborn-v0_8-darkgrid')\n" +
                        "fig, axes = plt.subplots(2, 3, figsize=(16, 10))\n" +
                        "fig.suptitle('Сравнение Binary Heap и Binomial Heap\\n(Овсепян Лёва, КС-36)', fontsize=14, fontweight='bold')\n\n" +
                        "operations = ['FindMin', 'DeleteMin', 'Insert']\n" +
                        "avg_cols = [\n" +
                        "    ('Binary_FindMin_Avg', 'Binomial_FindMin_Avg'),\n" +
                        "    ('Binary_DeleteMin_Avg', 'Binomial_DeleteMin_Avg'),\n" +
                        "    ('Binary_Insert_Avg', 'Binomial_Insert_Avg')\n" +
                        "]\n" +
                        "max_cols = [\n" +
                        "    ('Binary_FindMin_Max', 'Binomial_FindMin_Max'),\n" +
                        "    ('Binary_DeleteMin_Max', 'Binomial_DeleteMin_Max'),\n" +
                        "    ('Binary_Insert_Max', 'Binomial_Insert_Max')\n" +
                        "]\n\n" +
                        "colors = {'Binary': '#2E86AB', 'Binomial': '#A23B72'}\n" +
                        "markers = {'Binary': 'o', 'Binomial': 's'}\n\n" +
                        "for i, (op, avg_col, max_col) in enumerate(zip(operations, avg_cols, max_cols)):\n" +
                        "    # График среднего времени\n" +
                        "    ax1 = axes[0, i]\n" +
                        "    ax1.plot(N_values, df[avg_col[0]], marker=markers['Binary'], label='Binary Heap', \n" +
                        "             color=colors['Binary'], linewidth=2, markersize=8, markeredgecolor='white')\n" +
                        "    ax1.plot(N_values, df[avg_col[1]], marker=markers['Binomial'], label='Binomial Heap', \n" +
                        "             color=colors['Binomial'], linewidth=2, markersize=8, markeredgecolor='white')\n" +
                        "    ax1.set_xlabel('Количество элементов (N)', fontsize=11)\n" +
                        "    ax1.set_ylabel('Среднее время (нс)', fontsize=11)\n" +
                        "    ax1.set_title(f'{op} - среднее время', fontsize=12, fontweight='bold')\n" +
                        "    ax1.legend(loc='upper left', fontsize=10)\n" +
                        "    ax1.set_xscale('log')\n" +
                        "    ax1.grid(True, alpha=0.3, linestyle='--')\n" +
                        "    \n" +
                        "    # Добавляем подписи точек\n" +
                        "    for j, (x, y1, y2) in enumerate(zip(N_values, df[avg_col[0]], df[avg_col[1]])):\n" +
                        "        ax1.annotate(f'{int(y1)}', (x, y1), textcoords=\"offset points\", xytext=(0,10), ha='center', fontsize=8)\n" +
                        "        ax1.annotate(f'{int(y2)}', (x, y2), textcoords=\"offset points\", xytext=(0,-15), ha='center', fontsize=8)\n\n" +
                        "    # График максимального времени\n" +
                        "    ax2 = axes[1, i]\n" +
                        "    ax2.plot(N_values, df[max_col[0]], marker=markers['Binary'], label='Binary Heap',\n" +
                        "             color=colors['Binary'], linewidth=2, markersize=8, markeredgecolor='white')\n" +
                        "    ax2.plot(N_values, df[max_col[1]], marker=markers['Binomial'], label='Binomial Heap',\n" +
                        "             color=colors['Binomial'], linewidth=2, markersize=8, markeredgecolor='white')\n" +
                        "    ax2.set_xlabel('Количество элементов (N)', fontsize=11)\n" +
                        "    ax2.set_ylabel('Максимальное время (нс)', fontsize=11)\n" +
                        "    ax2.set_title(f'{op} - максимальное время', fontsize=12, fontweight='bold')\n" +
                        "    ax2.legend(loc='upper left', fontsize=10)\n" +
                        "    ax2.set_xscale('log')\n" +
                        "    ax2.grid(True, alpha=0.3, linestyle='--')\n\n" +
                        "plt.tight_layout()\n" +
                        "plt.savefig('heap_comparison.png', dpi=150, bbox_inches='tight', facecolor='white')\n" +
                        "plt.show()\n\n" +
                        "print(\"\\n✓ График сохранен как heap_comparison.png\")\n" +
                        "print(\"✓ Данные в laba8_results.csv\")\n";

        try (PrintWriter w = new PrintWriter(new FileWriter("plot_graph.py"))) {
            w.print(script);
            System.out.println("\n✓ Скрипт для графиков сохранен в plot_graph.py");
            System.out.println("  Запустите: python plot_graph.py");
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении скрипта: " + e.getMessage());
        }
    }
}