import java.util.*;
import java.io.*;
import java.util.Locale;

/**
 * Сравнение Treap и AVL
 */
public class Lab7 {

    static class TestResult {
        int series;
        int elements;

        double treapInsertTime;
        double treapSearchTime;
        double treapDeleteTime;
        int treapMaxDepth;
        Map<Integer, Integer> treapDepthDist;

        double avlInsertTime;
        double avlSearchTime;
        double avlDeleteTime;
        int avlMaxDepth;
        Map<Integer, Integer> avlDepthDist;

        TestResult(int series, int elements) {
            this.series = series;
            this.elements = elements;
            this.treapDepthDist = new HashMap<>();
            this.avlDepthDist = new HashMap<>();
        }
    }

    public static void main(String[] args) {

        List<TestResult> allResults = new ArrayList<>();
        int repetitions = 50;
        int searchOps = 1000;
        int insertOps = 1000;
        int deleteOps = 1000;

        for (int i = 10; i <= 18; i++) {
            int N = (int) Math.pow(2, i);
            System.out.println("СЕРИЯ " + (i - 9) + ": N = 2^" + i + " = " + N + " элементов");
            System.out.println("Повторений: " + repetitions);

            TestResult result = testSeries(i, N, repetitions, searchOps, insertOps, deleteOps);
            allResults.add(result);

            System.out.printf("Treap: вставка(1000)=%.2f мс, поиск(1000)=%.3f мкс, удаление(1000)=%.3f мкс, глубина=%d%n",
                    result.treapInsertTime, result.treapSearchTime, result.treapDeleteTime, result.treapMaxDepth);
            System.out.printf("AVL:   вставка(1000)=%.2f мс, поиск(1000)=%.3f мкс, удаление(1000)=%.3f мкс, глубина=%d%n",
                    result.avlInsertTime, result.avlSearchTime, result.avlDeleteTime, result.avlMaxDepth);
            System.out.println();
        }

        printSummaryTable(allResults);
        saveToCSV(allResults);
        saveDepthDistribution(allResults);
    }

    static TestResult testSeries(int series, int N, int repetitions,
                                 int searchOps, int insertOps, int deleteOps) {

        double totalTreapInsert = 0, totalTreapSearch = 0, totalTreapDelete = 0;
        double totalAVLInsert = 0, totalAVLSearch = 0, totalAVLDelete = 0;

        int maxTreapDepth = 0, maxAVLDepth = 0;

        Map<Integer, Integer> totalTreapDist = new HashMap<>();
        Map<Integer, Integer> totalAVLDist = new HashMap<>();

        Random dataRandom = new Random(42 + series);

        for (int rep = 0; rep < repetitions; rep++) {
            // Генерируем N случайных значений для начального заполнения
            Integer[] dataArray = generateRandomData(N, dataRandom);

            // Генерируем отдельные массивы для 1000 операций вставки, удаления, поиска
            Integer[] insertData = generateRandomData(insertOps, new Random(100 + series * 100 + rep));
            Integer[] searchData = generateRandomData(searchOps, new Random(200 + series * 100 + rep));
            Integer[] deleteData = generateRandomData(deleteOps, new Random(300 + series * 100 + rep));

            Treap<Integer> treap = new Treap<>(42 + series + rep);
            AVLTree<Integer> avl = new AVLTree<>();

            // ===== 1. ЗАПОЛНЯЕМ деревья N элементами (время НЕ замеряем) =====
            for (Integer val : dataArray) {
                treap.insert(val);
                avl.insert(val);
            }

            // ===== 2. ЗАМЕРЯЕМ МАКСИМАЛЬНУЮ ГЛУБИНУ =====
            int treapDepth = treap.getMaxDepth();
            int avlDepth = avl.getMaxDepth();

            if (treapDepth > maxTreapDepth) maxTreapDepth = treapDepth;
            if (avlDepth > maxAVLDepth) maxAVLDepth = avlDepth;

            // ===== 3. ЗАМЕРЯЕМ 1000 ОПЕРАЦИЙ ПОИСКА =====
            long startTime = System.nanoTime();
            for (Integer val : searchData) {
                treap.search(val);
            }
            totalTreapSearch += (System.nanoTime() - startTime);

            startTime = System.nanoTime();
            for (Integer val : searchData) {
                avl.search(val);
            }
            totalAVLSearch += (System.nanoTime() - startTime);

            // ===== 4. ЗАМЕРЯЕМ 1000 ОПЕРАЦИЙ ВСТАВКИ (НОВЫЕ элементы) =====
            startTime = System.nanoTime();
            for (Integer val : insertData) {
                treap.insert(val);
            }
            totalTreapInsert += (System.nanoTime() - startTime);

            startTime = System.nanoTime();
            for (Integer val : insertData) {
                avl.insert(val);
            }
            totalAVLInsert += (System.nanoTime() - startTime);

            // ===== 5. ЗАМЕРЯЕМ 1000 ОПЕРАЦИЙ УДАЛЕНИЯ =====
            startTime = System.nanoTime();
            for (Integer val : deleteData) {
                treap.delete(val);
            }
            totalTreapDelete += (System.nanoTime() - startTime);

            startTime = System.nanoTime();
            for (Integer val : deleteData) {
                avl.delete(val);
            }
            totalAVLDelete += (System.nanoTime() - startTime);

            // Сохраняем распределение глубин для последнего повторения
            if (rep == repetitions - 1) {
                totalTreapDist = treap.getDepthDistribution();
                totalAVLDist = avl.getDepthDistribution();
            }
        }

        TestResult result = new TestResult(series, N);

        // Время в миллисекундах для 1000 операций (усреднённое)
        result.treapInsertTime = (totalTreapInsert / repetitions) / 1_000_000.0;
        result.treapSearchTime = (totalTreapSearch / repetitions) / 1000.0;  // мкс
        result.treapDeleteTime = (totalTreapDelete / repetitions) / 1000.0;  // мкс
        result.treapMaxDepth = maxTreapDepth;
        result.treapDepthDist = totalTreapDist;

        result.avlInsertTime = (totalAVLInsert / repetitions) / 1_000_000.0;
        result.avlSearchTime = (totalAVLSearch / repetitions) / 1000.0;
        result.avlDeleteTime = (totalAVLDelete / repetitions) / 1000.0;
        result.avlMaxDepth = maxAVLDepth;
        result.avlDepthDist = totalAVLDist;

        return result;
    }

    static Integer[] generateRandomData(int N, Random random) {
        Integer[] data = new Integer[N];
        for (int i = 0; i < N; i++) {
            data[i] = random.nextInt(Integer.MAX_VALUE);
        }
        return data;
    }

    static void printSummaryTable(List<TestResult> results) {
        System.out.println("\nСВОДНАЯ ТАБЛИЦА РЕЗУЛЬТАТОВ");
        System.out.printf("%-6s | %8s | %12s | %12s | %12s | %12s | %12s | %6s | %6s%n",
                "Серия", "N=2^i", "Treap вст(мс)", "AVL вст(мс)", "Treap поиск(мкс)", "AVL поиск(мкс)", "Treap уд(мкс)", "T глуб", "A глуб");
        System.out.println("-------|----------|--------------|--------------|---------------|---------------|--------------|--------|--------");

        for (TestResult r : results) {
            System.out.printf("%6d | %8d | %12.2f | %12.2f | %13.3f | %13.3f | %12.3f | %6d | %6d%n",
                    r.series - 9, r.elements,
                    r.treapInsertTime, r.avlInsertTime,
                    r.treapSearchTime, r.avlSearchTime,
                    r.treapDeleteTime,
                    r.treapMaxDepth, r.avlMaxDepth);
        }
    }

    static void saveToCSV(List<TestResult> results) {
        try (PrintWriter w = new PrintWriter(new FileWriter("laba7_results.csv"))) {
            w.println("Series,Elements,Treap_Insert_ms,AVL_Insert_ms,Treap_Search_us,AVL_Search_us,Treap_Delete_us,AVL_Delete_us,Treap_MaxDepth,AVL_MaxDepth");
            for (TestResult r : results) {
                w.printf(Locale.US, "%d,%d,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%d,%d%n",
                        r.series, r.elements,
                        r.treapInsertTime, r.avlInsertTime,
                        r.treapSearchTime, r.avlSearchTime,
                        r.treapDeleteTime, r.avlDeleteTime,
                        r.treapMaxDepth, r.avlMaxDepth);
            }
        } catch (IOException e) {
            System.out.println("Ошибка CSV: " + e.getMessage());
        }
    }

    static void saveDepthDistribution(List<TestResult> results) {
        try (PrintWriter w = new PrintWriter(new FileWriter("laba7_depths.csv"))) {
            w.println("Series,Elements,Depth,Treap_Count,AVL_Count");

            TestResult last = results.get(results.size() - 1);

            Set<Integer> allDepths = new TreeSet<>();
            allDepths.addAll(last.treapDepthDist.keySet());
            allDepths.addAll(last.avlDepthDist.keySet());

            for (int depth : allDepths) {
                int treapCount = last.treapDepthDist.getOrDefault(depth, 0);
                int avlCount = last.avlDepthDist.getOrDefault(depth, 0);
                w.printf("%d,%d,%d,%d,%d%n",
                        last.series, last.elements, depth, treapCount, avlCount);
            }
        } catch (IOException e) {
            System.out.println("Ошибка CSV: " + e.getMessage());
        }
    }
}