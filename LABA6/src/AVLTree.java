/**
 * AVL дерево (самобалансирующееся бинарное дерево поиска)
 * @param <T> тип данных (должен быть сравнимым)
 */
public class AVLTree<T extends Comparable<T>> {

    private static class Node<E> {
        E data;
        Node<E> left, right;
        int height;

        Node(E data) {
            this.data = data;
            this.height = 1;
        }
    }

    private Node<T> root;
    private int size;

    /**
     * Вставка элемента с балансировкой (АВЛ-дерево)
     */
    public void insert(T data) {
        root = insertRec(root, data);  // рекурсивно вставляем, обновляем корень
        size++;                         // увеличиваем счётчик элементов
    }

    /**
     * Рекурсивная вставка с балансировкой
     * @param node текущий узел (поддерево)
     * @param data вставляемые данные
     * @return новый корень поддерева (может измениться после поворотов)
     */
    private Node<T> insertRec(Node<T> node, T data) {
        // 1. Обычная вставка, как в бинарном дереве поиска
        if (node == null) {
            return new Node<>(data);  // нашли место для вставки
        }

        // Сравниваем: идём в левое или правое поддерево
        if (data.compareTo(node.data) < 0) {
            node.left = insertRec(node.left, data);   // вставляем в левое поддерево
        } else if (data.compareTo(node.data) > 0) {
            node.right = insertRec(node.right, data); // вставляем в правое поддерево
        } else {
            return node; // Дубликаты не вставляем (такой элемент уже есть)
        }

        // 2. Обновляем высоту текущего узла
        // Высота = 1 + максимальная высота детей
        node.height = 1 + Math.max(height(node.left), height(node.right));

        // 3. Проверяем баланс (разница высот левого и правого поддеревьев)
        int balance = getBalance(node);  // положительное = левое выше, отрицательное = правое выше

        // 4. Выполняем повороты, если дерево разбалансировано

        // Левый-левый случай: левое поддерево выше, и новый элемент в левом левом
        if (balance > 1 && data.compareTo(node.left.data) < 0) {
            return rotateRight(node);   // поворачиваем направо
        }

        // Правый-правый случай: правое поддерево выше, и новый элемент в правом правом
        if (balance < -1 && data.compareTo(node.right.data) > 0) {
            return rotateLeft(node);    // поворачиваем налево
        }

        // Левый-правый случай: левое выше, но новый элемент в левом правом
        if (balance > 1 && data.compareTo(node.left.data) > 0) {
            node.left = rotateLeft(node.left);  // сначала поворачиваем левого ребёнка налево
            return rotateRight(node);           // затем поворачиваем узел направо
        }

        // Правый-левый случай: правое выше, но новый элемент в правом левом
        if (balance < -1 && data.compareTo(node.right.data) < 0) {
            node.right = rotateRight(node.right); // сначала поворачиваем правого ребёнка направо
            return rotateLeft(node);              // затем поворачиваем узел налево
        }

        return node;  // дерево сбалансировано, возвращаем узел без изменений
    }

    /**
     * Поиск элемента
     */
    public boolean search(T data) {
        return searchRec(root, data);
    }

    private boolean searchRec(Node<T> node, T data) {
        if (node == null) {
            return false;
        }

        if (data.compareTo(node.data) == 0) {
            return true;
        }

        return data.compareTo(node.data) < 0
                ? searchRec(node.left, data)
                : searchRec(node.right, data);
    }

    /**
     * Удаление элемента с балансировкой
     */
    public void delete(T data) {
        root = deleteRec(root, data);
        size--;
    }

    private Node<T> deleteRec(Node<T> node, T data) {
        if (node == null) {
            return null;
        }

        if (data.compareTo(node.data) < 0) {
            node.left = deleteRec(node.left, data);
        } else if (data.compareTo(node.data) > 0) {
            node.right = deleteRec(node.right, data);
        } else {
            // Узел найден
            if (node.left == null || node.right == null) {
                Node<T> temp = (node.left != null) ? node.left : node.right;
                if (temp == null) {
                    node = null;
                } else {
                    node.data = temp.data;
                    node.left = temp.left;
                    node.right = temp.right;
                }
            } else {
                // Два потомка
                Node<T> temp = minValueNode(node.right);
                node.data = temp.data;
                node.right = deleteRec(node.right, temp.data);
            }
        }

        if (node == null) {
            return null;
        }

        // Обновляем высоту
        node.height = 1 + Math.max(height(node.left), height(node.right));

        // Получаем баланс фактор
        int balance = getBalance(node);

        // LL
        if (balance > 1 && getBalance(node.left) >= 0) {
            return rotateRight(node);
        }

        // LR
        if (balance > 1 && getBalance(node.left) < 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }

        // RR
        if (balance < -1 && getBalance(node.right) <= 0) {
            return rotateLeft(node);
        }

        // RL
        if (balance < -1 && getBalance(node.right) > 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }

        return node;
    }

    private Node<T> minValueNode(Node<T> node) {
        Node<T> current = node;
        while (current.left != null) {
            current = current.left;
        }
        return current;
    }

    // Вспомогательные методы для AVL

    private int height(Node<T> node) {
        return node == null ? 0 : node.height;
    }

    private int getBalance(Node<T> node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    private Node<T> rotateRight(Node<T> y) {
        Node<T> x = y.left;
        Node<T> T2 = x.right;

        x.right = y;
        y.left = T2;

        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;

        return x;
    }

    private Node<T> rotateLeft(Node<T> x) {
        Node<T> y = x.right;
        Node<T> T2 = y.left;

        y.left = x;
        x.right = T2;

        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;

        return y;
    }

    public int size() {
        return size;
    }

    public void clear() {
        root = null;
        size = 0;
    }
}