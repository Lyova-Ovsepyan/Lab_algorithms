import java.util.ArrayList;
import java.util.List;

/**
 * Бинарная мин-куча
 */
public class BinaryHeap<T extends Comparable<T>> {
    private List<T> heap;

    public BinaryHeap() {
        heap = new ArrayList<>();
    }

    /**
     * Вставка элемента
     * Сложность: O(log n)
     */
    public void insert(T value) {
        heap.add(value);
        siftUp(heap.size() - 1);
    }

    /**
     * Получение минимума (не удаляя)
     * Сложность: O(1)
     */
    public T findMin() {
        if (heap.isEmpty()) {
            return null;
        }
        return heap.get(0);
    }

    /**
     * Удаление минимума
     * Сложность: O(log n)
     */
    public T deleteMin() {
        if (heap.isEmpty()) {
            return null;
        }

        T min = heap.get(0);
        T last = heap.remove(heap.size() - 1);

        if (!heap.isEmpty()) {
            heap.set(0, last);
            siftDown(0);
        }

        return min;
    }

    /**
     * Подъем элемента вверх
     */
    private void siftUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (heap.get(parent).compareTo(heap.get(index)) <= 0) {
                break;
            }
            swap(parent, index);
            index = parent;
        }
    }

    /**
     * Спуск элемента вниз
     */
    private void siftDown(int index) {
        int size = heap.size();
        while (true) {
            int smallest = index;
            int left = 2 * index + 1;
            int right = 2 * index + 2;

            if (left < size && heap.get(left).compareTo(heap.get(smallest)) < 0) {
                smallest = left;
            }
            if (right < size && heap.get(right).compareTo(heap.get(smallest)) < 0) {
                smallest = right;
            }

            if (smallest == index) {
                break;
            }

            swap(index, smallest);
            index = smallest;
        }
    }

    private void swap(int i, int j) {
        T temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }

    public int size() {
        return heap.size();
    }

    public void clear() {
        heap.clear();
    }
}