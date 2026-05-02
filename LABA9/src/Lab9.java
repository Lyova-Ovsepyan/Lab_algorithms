import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.io.*;

public class Lab9 {

    /**
     * Вычисление SHA-1 хеша строки
     */
    public static String sha1(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");  // получаем алгоритм хеширования
            byte[] hash = md.digest(input.getBytes());              // вычисляем хеш в виде байтов
            return bytesToHex(hash);                                // переводим байты в строку
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);  // SHA-1 есть всегда, но обработка нужна
        }
    }

    /**
     * Преобразование байтов в hex-строку (каждый байт - 2 символа)
     * Пример: [0x1A, 0x2B] → "1a2b"
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) {
            // b & 0xFF — для корректной работы с отрицательными байтами
            // %02x — два hex-символа с ведущим нулём
            result.append(String.format("%02x", b & 0xFF));
        }
        return result.toString();
    }

    /**
     * Генерация случайной строки
     */
    public static String generateRandomString(int length, Random random) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    /**
     * Создание строки с отличиями
     */
    public static String modifyString(String original, int positionsToChange, Random random) {
        char[] chars = original.toCharArray();
        Set<Integer> changedPositions = new HashSet<>();

        while (changedPositions.size() < positionsToChange) {
            int pos = random.nextInt(chars.length);
            if (!changedPositions.contains(pos)) {
                char originalChar = chars[pos];
                char newChar;
                do {
                    newChar = (char)('A' + random.nextInt(127 - 'A'));
                } while (newChar == originalChar);

                chars[pos] = newChar;
                changedPositions.add(pos);
            }
        }

        return new String(chars);
    }

    /**
     * Поиск максимальной длины одинаковой подпоследовательности
     * (самая длинная непрерывная подстрока, которая встречается в обоих хешах)
     * @param hash1 первый хеш (строка 40 символов)
     * @param hash2 второй хеш (строка 40 символов)
     * @return длина самой длинной общей подстроки
     *
     * Пример:
     * hash1 = "a1b2c3d4"
     * hash2 = "x1b2c3y9"
     * Результат: 4 ("1b2c3"? Нет, "1b2c" или "b2c3"? Найдёт "1b2c3" - 5 символов)
     */
    public static int findMaxCommonSubsequence(String hash1, String hash2) {
        int maxLen = 0;                     // максимальная найденная длина
        int len = hash1.length();           // длина хеша (обычно 40)

        // Перебираем все возможные подстроки hash1
        for (int i = 0; i < len; i++) {              // начало подстроки
            for (int j = i + 1; j <= len; j++) {     // конец подстроки (не включая)
                String substr = hash1.substring(i, j);

                // Если эта подстрока есть в hash2
                if (hash2.contains(substr)) {
                    maxLen = Math.max(maxLen, substr.length());  // обновляем максимум
                }
            }
        }

        return maxLen;
    }

    public static void main(String[] args) {

        // ТЕСТ 1: Сравнение хешей для строк с разным количеством отличий
        System.out.println("ТЕСТ 1: Анализ чувствительности хеш-функции");
        testHashSensitivity();

        // ТЕСТ 2: Поиск коллизий
        System.out.println("\nТЕСТ 2: Поиск коллизий");
        testCollisions();

        // ТЕСТ 3: Замер производительности
        System.out.println("\nТЕСТ 3: Производительность");
        testPerformance();

    }

    /**
     * Тест 1: Чувствительность хеш-функции SHA-1
     *
     * Суть: берём строку, немного меняем (на 1,2,4,8,16 символов),
     * смотрим как сильно отличаются хеши исходной и изменённой строки
     */
    static void testHashSensitivity() {
        Random random = new Random(42);                    // фиксированный seed для повторяемости
        int[] differences = {1, 2, 4, 8, 16};             // на сколько символов будем менять строку
        int testCount = 1000;                             // сколько тестов для каждого значения

        try (PrintWriter writer = new PrintWriter(new FileWriter("test1_results.csv"))) {
            writer.println("Differences,MaxCommonSeq,AvgCommonSeq");

            for (int diff : differences) {
                List<Integer> maxSeqLengths = new ArrayList<>();

                // Прогоняем testCount случайных тестов
                for (int i = 0; i < testCount; i++) {
                    String str1 = generateRandomString(128, random);      // исходная строка
                    String str2 = modifyString(str1, diff, random);       // изменяем на diff символов

                    String hash1 = sha1(str1);   // хеш исходной
                    String hash2 = sha1(str2);   // хеш изменённой

                    // Ищем самую длинную общую подпоследовательность в хешах
                    int maxCommon = findMaxCommonSubsequence(hash1, hash2);
                    maxSeqLengths.add(maxCommon);
                }

                int maxOverall = Collections.max(maxSeqLengths);
                double avgOverall = maxSeqLengths.stream().mapToInt(Integer::intValue).average().orElse(0);

                // Выводим в консоль
                System.out.printf("Отличий: %2d | Макс. общая послед.: %2d | Средняя: %.2f%n",
                        diff, maxOverall, avgOverall);

                // Сохраняем в CSV
                writer.printf("%d,%d,%.2f%n", diff, maxOverall, avgOverall);
            }
        } catch (IOException e) {
            System.out.println("Ошибка записи: " + e.getMessage());
        }
    }

    /**
     * Тест 2: Поиск коллизий в SHA-1
     * Коллизия — когда две разные строки дают одинаковый хеш.
     * Хорошая хеш-функция должна делать коллизии крайне маловероятными.
     * Тестируем на 10², 10³, 10⁴, 10⁵, 10⁶ случайных строках
     */
    static void testCollisions() {
        int[] exponents = {2, 3, 4, 5, 6};              // степени десятки: 100, 1000, 10000, ...
        Random random = new Random(42);                 // фиксированный seed для повторяемости

        try (PrintWriter writer = new PrintWriter(new FileWriter("test2_results.csv"))) {
            writer.println("N,TotalHashes,Collisions,HasCollisions");

            for (int exp : exponents) {
                int n = (int) Math.pow(10, exp);        // количество генерируемых строк
                Set<String> hashes = new HashSet<>();   // множество для хранения уникальных хешей
                int collisions = 0;                     // счётчик коллизий

                System.out.printf("N = 10^%d = %d... ", exp, n);

                // Генерируем n случайных строк и вычисляем их хеши
                for (int i = 0; i < n; i++) {
                    String str = generateRandomString(256, random);
                    String hash = sha1(str);

                    // add() возвращает false, если элемент уже был в множестве
                    if (!hashes.add(hash)) {
                        collisions++;                   // нашли коллизию!
                    }
                }

                boolean hasCollisions = collisions > 0;
                System.out.printf("Коллизий: %d%n", collisions);

                writer.printf("%d,%d,%d,%b%n", n, n, collisions, hasCollisions);
            }
        } catch (IOException e) {
            System.out.println("Ошибка записи: " + e.getMessage());
        }
    }

    /**
     * Тест 3: Производительность SHA-1 на строках разной длины
     * Замеряем, сколько времени занимает вычисление хеша для строк
     * от 64 до 8192 символов
     */
    static void testPerformance() {
        // Длины строк для тестирования (от маленьких до больших)
        int[] lengths = {64, 128, 256, 512, 1024, 2048, 4096, 8192};
        int iterations = 1000;          // сколько раз хешируем каждую строку (для точности)
        Random random = new Random(42); // фиксированный seed

        try (PrintWriter writer = new PrintWriter(new FileWriter("test3_results.csv"))) {
            writer.println("Length,AvgTime_ms,TotalTime_ms");

            for (int len : lengths) {
                // Генерируем одну случайную строку нужной длины
                String testString = generateRandomString(len, random);

                long totalTime = 0;

                // Хешируем одну и ту же строку 1000 раз
                for (int i = 0; i < iterations; i++) {
                    long start = System.nanoTime();   // засекаем время (наносекунды)
                    sha1(testString);                 // вычисляем хеш
                    long end = System.nanoTime();
                    totalTime += (end - start);       // суммируем время
                }

                // Переводим в миллисекунды и усредняем
                double avgTimeMs = (totalTime / iterations) / 1_000_000.0;
                double totalTimeMs = totalTime / 1_000_000.0;

                System.out.printf("Длина: %5d | Среднее время: %.4f мс | Общее время: %.2f мс%n",
                        len, avgTimeMs, totalTimeMs);

                writer.printf("%d,%.4f,%.2f%n", len, avgTimeMs, totalTimeMs);
            }
        } catch (IOException e) {
            System.out.println("Ошибка записи: " + e.getMessage());
        }
    }
}