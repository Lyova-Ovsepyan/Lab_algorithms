import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Реализация двусвязного списка
 * @param <T> тип хранимых данных
 */
public class DoublyLinkedList<T> implements Iterable<T> {

    // Внутренний класс узла (элемента списка)
    private static class Node<E> {
        E data;           // данные, хранящиеся в узле
        Node<E> prev;     // ссылка на предыдущий узел
        Node<E> next;     // ссылка на следующий узел

        // Конструктор: создаёт новый узел с указанными данными
        Node(E data) {
            this.data = data;
        }
    }

    private Node<T> head;  // первый элемент списка
    private Node<T> tail;  // последний элемент списка
    private int size;      // количество элементов в списке

    public DoublyLinkedList() {
        head = null;
        tail = null;
        size = 0;
    }

    // ОСНОВНЫЕ ОПЕРАЦИИ

    /**
     * Добавление элемента в начало списка
     */
    public void addFirst(T element) {
        // Создаём новый узел с переданными данными
        Node<T> newNode = new Node<>(element);

        // Если список пуст, новый узел становится и головой, и хвостом
        if (head == null) {
            head = tail = newNode;
        } else {
            // Привязываем новый узел перед текущей головой
            newNode.next = head;     // новый узел указывает на бывшую голову как на следующий
            head.prev = newNode;     // бывшая голова указывает на новый узел как на предыдущий
            head = newNode;          // новый узел становится головой списка
        }

        // Увеличиваем счётчик элементов
        size++;
    }

    /**
     * Добавление элемента в конец списка
     */
    public void addLast(T element) {
        // Создаём новый узел
        Node<T> newNode = new Node<>(element);

        // Если список пуст, новый узел становится и головой, и хвостом
        if (tail == null) {
            head = tail = newNode;
        } else {
            // Привязываем новый узел после текущего хвоста
            newNode.prev = tail;     // новый узел указывает на бывший хвост как на предыдущий
            tail.next = newNode;     // бывший хвост указывает на новый узел как на следующий
            tail = newNode;          // новый узел становится хвостом списка
        }
        size++;
    }

    /**
     * Добавление элемента в произвольную позицию
     */
    public void add(int index, T element) {
        // Проверяем допустимость индекса
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }

        // Особые случаи: добавление в начало или конец
        if (index == 0) {
            addFirst(element);
            return;
        }
        if (index == size) {
            addLast(element);
            return;
        }

        // Добавление в середину
        Node<T> current = getNode(index);           // узел, перед которым вставляем
        Node<T> newNode = new Node<>(element);      // новый узел

        // Встраиваем новый узел между current.prev и current
        newNode.prev = current.prev;    // новый узел ссылается на предыдущий
        newNode.next = current;         // новый узел ссылается на следующий
        current.prev.next = newNode;    // предыдущий узел ссылается на новый
        current.prev = newNode;         // следующий узел ссылается на новый как на предыдущий

        size++;
    }

    /**
     * Удаление элемента по индексу
     */
    public T remove(int index) {
        // Проверяем, что индекс не выходит за границы списка
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }

        // Находим удаляемый узел и сохраняем его данные
        Node<T> current = getNode(index);
        T removedData = current.data;

        // Три случая: удаление головы, хвоста или узла из середины
        if (current == head) {
            // Удаляем первый элемент
            head = current.next;           // новая голова - следующий узел
            if (head != null) {
                head.prev = null;          // убираем ссылку на удалённый узел
            } else {
                tail = null;                // список стал пустым
            }
        } else if (current == tail) {
            // Удаляем последний элемент
            tail = current.prev;           // новый хвост - предыдущий узел
            if (tail != null) {
                tail.next = null;          // убираем ссылку на удалённый узел
            } else {
                head = null;                // список стал пустым
            }
        } else {
            // Удаляем элемент из середины
            // Соседние узлы теперь ссылаются друг на друга, минуя удаляемый
            current.prev.next = current.next;  // предыдущий узел ссылается на следующий
            current.next.prev = current.prev;  // следующий узел ссылается на предыдущий
        }

        // Уменьшаем счётчик и возвращаем удалённые данные
        size--;
        return removedData;
    }

    /**
     * Удаление первого элемента
     */
    public T removeFirst() {
        return remove(0);
    }

    /**
     * Удаление последнего элемента
     */
    public T removeLast() {
        return remove(size - 1);
    }

    // ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ

    /**
     * Получение элемента по индексу
     */
    public T get(int index) {
        return getNode(index).data;
    }

    /**
     * Установка элемента по индексу
     */
    public void set(int index, T element) {
        getNode(index).data = element;
    }

    /**
     * Проверка на пустоту
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Количество элементов
     */
    public int size() {
        return size;
    }

    /**
     * Очистка списка
     */
    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }


    /**
     * Получение узла по индексу (оптимизировано - идём от головы или хвоста)
     */
    private Node<T> getNode(int index) {
        // Проверяем, что индекс не выходит за границы списка
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }

        Node<T> current;

        // Оптимизация: идём с ближайшего конца
        if (index < size / 2) {
            // Индекс ближе к началу - идём от головы
            current = head;
            for (int i = 0; i < index; i++) {
                current = current.next;  // переходим к следующему узлу
            }
        } else {
            // Индекс ближе к концу - идём от хвоста
            current = tail;
            for (int i = size - 1; i > index; i--) {
                current = current.prev;  // переходим к предыдущему узлу
            }
        }

        return current;
    }

    // ИТЕРАТОР

    @Override
    public Iterator<T> iterator() {
        return new ListIterator();
    }

    /**
     * Внутренний класс для обхода списка
     */
    private class ListIterator implements Iterator<T> {
        private Node<T> current = head;  // текущий узел при обходе

        @Override
        public boolean hasNext() {
            return current != null;  // есть следующий, пока не дошли до конца
        }

        @Override
        public T next() {
            if (!hasNext()) {
                throw new NoSuchElementException();  // нет следующего элемента
            }
            T data = current.data;      // сохраняем данные текущего узла
            current = current.next;      // переходим к следующему узлу
            return data;                 // возвращаем данные
        }
    }

    // ДОПОЛНИТЕЛЬНЫЕ МЕТОДЫ ДЛЯ ТЕСТОВ

    /**
     * Перемешивание элементов (для тестирования)
     */
    public void shuffle(java.util.Random random) {
        if (size <= 1) return;  // ничего не делаем, если элементов мало

        // Простой алгоритм перемешивания
        for (int i = size - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);  // случайный индекс от 0 до i
            T temp = get(i);                 // сохраняем элемент i
            T valJ = get(j);                  // сохраняем элемент j
            set(i, valJ);                     // ставим j на место i
            set(j, temp);                     // ставим i на место j
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(get(i));
            if (i < size - 1) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }
}