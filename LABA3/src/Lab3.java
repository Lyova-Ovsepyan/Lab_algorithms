import java.util.Random;
import java.time.LocalDate;
import java.time.Period;

/**
 * Тесты для двусвязного списка
 */
public class Lab3 {

    // СТРУКТУРА PERSON ДЛЯ ТЕСТА 3

    /**
     * Класс для хранения информации о человеке
     */
    static class Person {
        String surname;      // фамилия
        String name;         // имя
        String patronymic;   // отчество
        LocalDate birthDate; // дата рождения

        // Массивы возможных значений для генерации
        static final String[] SURNAMES = {"Иванов", "Петров", "Сидоров", "Смирнов", "Козлов"};
        static final String[] NAMES = {"Александр", "Дмитрий", "Максим", "Сергей", "Андрей"};
        static final String[] PATRONYMICS = {"Александрович", "Дмитриевич", "Максимович", "Сергеевич", "Андреевич"};

        public Person(String surname, String name, String patronymic, LocalDate birthDate) {
            this.surname = surname;
            this.name = name;
            this.patronymic = patronymic;
            this.birthDate = birthDate;
        }

        /**
         * Получение возраста на текущую дату
         */
        public int getAge() {
            return Period.between(birthDate, LocalDate.now()).getYears();
        }

        @Override
        public String toString() {
            return String.format("%s %s %s (%d лет)", surname, name, patronymic, getAge());
        }

        /**
         * Генерация случайного человека (дата от 01.01.1980 до 01.01.2020)
         */
        public static Person generateRandom(Random random) {
            // Выбираем случайные фамилию, имя, отчество
            String surname = SURNAMES[random.nextInt(SURNAMES.length)];
            String name = NAMES[random.nextInt(NAMES.length)];
            String patronymic = PATRONYMICS[random.nextInt(PATRONYMICS.length)];

            // Генерируем случайную дату
            int year = 1980 + random.nextInt(41);  // 1980..2020 включительно
            int month = 1 + random.nextInt(12);     // 1..12
            int day = 1 + random.nextInt(28);       // 1..28 (безопасно для всех месяцев)
            LocalDate birthDate = LocalDate.of(year, month, day);

            return new Person(surname, name, patronymic, birthDate);
        }
    }

    // РЕЗУЛЬТАТ СОРТИРОВКИ

    /**
     * Класс для хранения результатов сортировки
     */
    static class SortResult {
        double time;    // время в миллисекундах
        long swaps;     // количество обменов элементов
        int passes;     // количество проходов по массиву

        public SortResult(double time, long swaps, int passes) {
            this.time = time;
            this.swaps = swaps;
            this.passes = passes;
        }
    }

    // СОРТИРОВКА ПУЗЫРЬКОМ ДЛЯ СПИСКА

    /**
     * Сортировка пузырьком для DoublyLinkedList<Double>
     */
    static SortResult bubbleSortList(DoublyLinkedList<Double> list) {
        long startTime = System.nanoTime();  // запоминаем время начала

        int n = list.size();
        long swaps = 0;
        int passes = 0;

        // Внешний цикл - количество проходов
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;  // флаг: были ли обмены в этом проходе
            passes++;

            // Внутренний цикл - сравнение соседних элементов
            for (int j = 0; j < n - i - 1; j++) {
                if (list.get(j) > list.get(j + 1)) {  // если порядок нарушен
                    // Меняем элементы местами
                    Double temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                    swaps++;
                    swapped = true;
                }
            }

            // Если не было обменов - список уже отсортирован
            if (!swapped) break;
        }

        long endTime = System.nanoTime();  // запоминаем время окончания
        double timeMs = (endTime - startTime) / 1_000_000.0;  // переводим в миллисекунды

        return new SortResult(timeMs, swaps, passes);
    }

    // СОРТИРОВКА ПУЗЫРЬКОМ ДЛЯ МАССИВА (из Лабы 1)

    /**
     * Сортировка пузырьком для массива Double[]
     */
    static SortResult bubbleSortArray(Double[] arr) {
        long startTime = System.nanoTime();

        int n = arr.length;
        long swaps = 0;
        int passes = 0;

        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            passes++;

            for (int j = 0; j < n - i - 1; j++) {
                if (arr[j] > arr[j + 1]) {
                    // Меняем элементы местами
                    Double temp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = temp;
                    swaps++;
                    swapped = true;
                }
            }

            if (!swapped) break;
        }

        long endTime = System.nanoTime();
        double timeMs = (endTime - startTime) / 1_000_000.0;

        return new SortResult(timeMs, swaps, passes);
    }

    // ГЛАВНЫЙ МЕТОД — ВСЕ ТЕСТЫ

    public static void main(String[] args) {
        Random random = new Random(42);  // Фиксированный seed для воспроизводимости (чтобы тесты были одинаковыми)

        // ТЕСТ 1: 1000 целых чисел
        System.out.println("Тест 1 Заполнение 1000 целыми числами [-1000, 1000]");
        System.out.println("----------------------------------------------------------------------");

        // Создаём список и заполняем случайными числами
        DoublyLinkedList<Integer> list1 = new DoublyLinkedList<>();
        for (int i = 0; i < 1000; i++) {
            list1.addLast(random.nextInt(2001) - 1000);  // число от -1000 до 1000
        }

        // Вычисляем сумму, минимум, максимум
        long sum = 0;
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;
        for (int value : list1) {
            sum += value;
            if (value < min) min = value;
            if (value > max) max = value;
        }
        double average = (double) sum / list1.size();

        // Выводим результаты
        System.out.printf("  Количество элементов: %d%n", list1.size());
        System.out.printf("  Сумма: %d%n", sum);
        System.out.printf("  Среднее значение: %.2f%n", average);
        System.out.printf("  Минимальное: %d%n", min);
        System.out.printf("  Максимальное: %d%n", max);
        System.out.printf("  Проверка isEmpty(): %b%n", list1.isEmpty());

        // ТЕСТ 2: 10 строк (вставка/изъятие)
        System.out.println("Тест 2 Проверка вставки и изъятия (10 строк)");
        System.out.println("----------------------------------------------------------------------");

        DoublyLinkedList<String> list2 = new DoublyLinkedList<>();

        String[] words = {"Java", "Python", "C++", "JavaScript", "Rust",
                "Go", "Kotlin", "Swift", "C#", "PHP"};

        // Заполняем список
        for (String word : words) {
            list2.addLast(word);
        }
        System.out.println("  После addLast: " + list2);

        // Пробуем разные операции вставки и удаления
        list2.addFirst("First");
        System.out.println("  После addFirst: " + list2);

        list2.add(3, "Middle");
        System.out.println("  После add(3, 'Middle'): " + list2);

        String removed = list2.remove(2);
        System.out.println("  Удалён элемент [2]: '" + removed + "'");
        System.out.println("  После remove(2): " + list2);

        list2.removeFirst();
        list2.removeLast();
        System.out.println("  После removeFirst/Last: " + list2);
        System.out.printf("  Итоговый размер: %d (ожидалось: %d)%n", list2.size(), 9);

        // ТЕСТ 3: 100 персон + фильтрация по возрасту
        System.out.println("Тест 3 Заполнение 100 Person + фильтрация по возрасту");
        System.out.println("----------------------------------------------------------------------");

        DoublyLinkedList<Person> people = new DoublyLinkedList<>();
        for (int i = 0; i < 100; i++) {
            people.addLast(Person.generateRandom(random));
        }
        System.out.printf("  Сгенерировано персон: %d%n", people.size());

        // Разделяем людей на группы по возрасту
        DoublyLinkedList<Person> under20 = new DoublyLinkedList<>();   // младше 20
        DoublyLinkedList<Person> over30 = new DoublyLinkedList<>();    // старше 30

        for (Person person : people) {
            int age = person.getAge();
            if (age < 20) {
                under20.addLast(person);
            } else if (age > 30) {
                over30.addLast(person);
            }
        }

        // Считаем оставшихся (от 20 до 30 лет)
        int notMatching = 0;
        for (Person person : people) {
            int age = person.getAge();
            if (age >= 20 && age <= 30) {
                notMatching++;
            }
        }

        // Выводим статистику
        System.out.printf("  Младше 20 лет: %d человек%n", under20.size());
        System.out.printf("  Старше 30 лет: %d человек%n", over30.size());
        System.out.printf("  От 20 до 30 лет: %d человек%n", notMatching);
        System.out.printf("  Проверка: %d + %d + %d = %d (OK: %b)%n",
                under20.size(), over30.size(), notMatching, people.size(),
                under20.size() + over30.size() + notMatching == people.size());

        // Показываем несколько примеров
        System.out.println("  Примеры (младше 20):");
        int count = 0;
        for (Person person : under20) {
            if (count++ >= 3) break;
            System.out.println("    " + person);
        }

        // ТЕСТ 4.1: Перемешивание элементов
        System.out.println("Тест 4.1 Перемешивание элементов");
        System.out.println("----------------------------------------------------------------------");

        // Создаём список чисел от 1 до 20
        DoublyLinkedList<Integer> shuffled = new DoublyLinkedList<>();
        for (int i = 1; i <= 20; i++) {
            shuffled.addLast(i);
        }
        System.out.println("  До перемешивания: " + shuffled);

        // Перемешиваем
        shuffled.shuffle(random);
        System.out.println("  После перемешивания: " + shuffled);

        // Проверяем, что сумма не изменилась
        int checkSum = 0;
        for (int value : shuffled) {
            checkSum += value;
        }
        int expectedSum = 20 * 21 / 2;  // сумма чисел от 1 до 20
        System.out.printf("  Сумма элементов: %d (ожидалось: %d) — OK: %b%n",
                checkSum, expectedSum, checkSum == expectedSum);

        // ТЕСТ 4.2: Сравнение сортировок (список vs массив)
        System.out.println("Тест 4.2 Сравнение сортировки: Список vs Массив");
        System.out.println("-------------------------------------------------------------------------------------------------------------");
        int[] sizes = {500, 1000, 2000};  // размеры для тестирования

        // Заголовок таблицы
        System.out.println("Размер  | Список (мс) | Массив (мс) | Список (обмены) | Массив (обмены) | Список (проходы) | Массив (проходы)");
        System.out.println("--------|-------------|-------------|-----------------|-----------------|------------------|------------------");

        // Тестируем для каждого размера
        for (int size : sizes) {
            // Создаём список и массив с одинаковыми данными
            DoublyLinkedList<Double> list = new DoublyLinkedList<>();
            Double[] array = new Double[size];

            for (int i = 0; i < size; i++) {
                double value = random.nextDouble() * 2.0 - 1.0;  // число от -1 до 1
                list.addLast(value);
                array[i] = value;
            }

            // Сортируем оба и сравниваем результаты
            SortResult listResult = bubbleSortList(list);
            SortResult arrayResult = bubbleSortArray(array);

            // Выводим строку таблицы
            System.out.printf("%6d  | %11.2f | %11.2f | %15d | %15d | %16d | %16d%n",
                    size, listResult.time, arrayResult.time,
                    listResult.swaps, arrayResult.swaps,
                    listResult.passes, arrayResult.passes);
        }
    }
}