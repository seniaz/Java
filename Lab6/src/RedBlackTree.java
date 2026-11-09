import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.Consumer;

/**
 * Червоно-чорне дерево пошуку.
 * Властивості:
 * 1) кожен вузол червоний або чорний;
 * 2) корінь чорний;
 * 3) листки (NIL) чорні;
 * 4) у червоного вузла обидва нащадки чорні;
 * 5) усі шляхи від вузла до листків NIL містять однакову кількість чорних вузлів.
 * Замість null використовується спільний чорний вузол-сторож NIL.
 */
public class RedBlackTree<T extends Comparable<T>> {

    private enum Color { RED, BLACK }

    private final class Node {
        T value;
        Color color;
        Node left, right, parent;

        Node(T value, Color color) {
            this.value = value;
            this.color = color;
            this.left = NIL;
            this.right = NIL;
            this.parent = NIL;
        }
    }

    private final Node NIL;
    private Node root;
    private int size;

    public RedBlackTree() {
        NIL = new Node(null, Color.BLACK);
        NIL.left = NIL.right = NIL.parent = NIL;
        root = NIL;
    }

    public int size() { return size; }

    public boolean isEmpty() { return root == NIL; }

    public void clear() {
        root = NIL;
        size = 0;
    }

    public boolean contains(T value) {
        return find(value) != NIL;
    }

    // ===================== Додавання =====================

    /** @return false, якщо таке значення вже є в дереві */
    public boolean insert(T value) {
        Node parent = NIL;
        Node cur = root;
        while (cur != NIL) {
            parent = cur;
            int cmp = value.compareTo(cur.value);
            if (cmp == 0) return false;
            cur = cmp < 0 ? cur.left : cur.right;
        }
        Node node = new Node(value, Color.RED);
        node.parent = parent;
        if (parent == NIL) {
            root = node;
        } else if (value.compareTo(parent.value) < 0) {
            parent.left = node;
        } else {
            parent.right = node;
        }
        size++;
        insertFixup(node);
        return true;
    }

    private void insertFixup(Node z) {
        while (z.parent.color == Color.RED) {
            Node grand = z.parent.parent;
            if (z.parent == grand.left) {
                Node uncle = grand.right;
                if (uncle.color == Color.RED) {            // випадок 1: дядько червоний
                    z.parent.color = Color.BLACK;
                    uncle.color = Color.BLACK;
                    grand.color = Color.RED;
                    z = grand;
                } else {
                    if (z == z.parent.right) {             // випадок 2: «трикутник»
                        z = z.parent;
                        rotateLeft(z);
                    }
                    z.parent.color = Color.BLACK;          // випадок 3: «лінія»
                    grand.color = Color.RED;
                    rotateRight(grand);
                }
            } else {                                       // дзеркальні випадки
                Node uncle = grand.left;
                if (uncle.color == Color.RED) {
                    z.parent.color = Color.BLACK;
                    uncle.color = Color.BLACK;
                    grand.color = Color.RED;
                    z = grand;
                } else {
                    if (z == z.parent.left) {
                        z = z.parent;
                        rotateRight(z);
                    }
                    z.parent.color = Color.BLACK;
                    grand.color = Color.RED;
                    rotateLeft(grand);
                }
            }
        }
        root.color = Color.BLACK;
    }

    // ===================== Видалення =====================

    /** @return false, якщо значення не знайдено */
    public boolean delete(T value) {
        Node z = find(value);
        if (z == NIL) return false;

        Node y = z;
        Color yOriginalColor = y.color;
        Node x;
        if (z.left == NIL) {
            x = z.right;
            transplant(z, z.right);
        } else if (z.right == NIL) {
            x = z.left;
            transplant(z, z.left);
        } else {
            y = minimum(z.right);                          // наступник
            yOriginalColor = y.color;
            x = y.right;
            if (y.parent == z) {
                x.parent = y;
            } else {
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.color = z.color;
        }
        size--;
        if (yOriginalColor == Color.BLACK) {
            deleteFixup(x);
        }
        NIL.parent = NIL;
        return true;
    }

    private void deleteFixup(Node x) {
        while (x != root && x.color == Color.BLACK) {
            if (x == x.parent.left) {
                Node w = x.parent.right;                   // брат
                if (w.color == Color.RED) {                // випадок 1
                    w.color = Color.BLACK;
                    x.parent.color = Color.RED;
                    rotateLeft(x.parent);
                    w = x.parent.right;
                }
                if (w.left.color == Color.BLACK && w.right.color == Color.BLACK) {
                    w.color = Color.RED;                   // випадок 2
                    x = x.parent;
                } else {
                    if (w.right.color == Color.BLACK) {    // випадок 3
                        w.left.color = Color.BLACK;
                        w.color = Color.RED;
                        rotateRight(w);
                        w = x.parent.right;
                    }
                    w.color = x.parent.color;              // випадок 4
                    x.parent.color = Color.BLACK;
                    w.right.color = Color.BLACK;
                    rotateLeft(x.parent);
                    x = root;
                }
            } else {                                       // дзеркальні випадки
                Node w = x.parent.left;
                if (w.color == Color.RED) {
                    w.color = Color.BLACK;
                    x.parent.color = Color.RED;
                    rotateRight(x.parent);
                    w = x.parent.left;
                }
                if (w.right.color == Color.BLACK && w.left.color == Color.BLACK) {
                    w.color = Color.RED;
                    x = x.parent;
                } else {
                    if (w.left.color == Color.BLACK) {
                        w.right.color = Color.BLACK;
                        w.color = Color.RED;
                        rotateLeft(w);
                        w = x.parent.left;
                    }
                    w.color = x.parent.color;
                    x.parent.color = Color.BLACK;
                    w.left.color = Color.BLACK;
                    rotateRight(x.parent);
                    x = root;
                }
            }
        }
        x.color = Color.BLACK;
    }

    // ===================== Допоміжні операції =====================

    private void rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != NIL) y.left.parent = x;
        y.parent = x.parent;
        if (x.parent == NIL) root = y;
        else if (x == x.parent.left) x.parent.left = y;
        else x.parent.right = y;
        y.left = x;
        x.parent = y;
    }

    private void rotateRight(Node x) {
        Node y = x.left;
        x.left = y.right;
        if (y.right != NIL) y.right.parent = x;
        y.parent = x.parent;
        if (x.parent == NIL) root = y;
        else if (x == x.parent.right) x.parent.right = y;
        else x.parent.left = y;
        y.right = x;
        x.parent = y;
    }

    private void transplant(Node u, Node v) {
        if (u.parent == NIL) root = v;
        else if (u == u.parent.left) u.parent.left = v;
        else u.parent.right = v;
        v.parent = u.parent;
    }

    private Node minimum(Node n) {
        while (n.left != NIL) n = n.left;
        return n;
    }

    private Node find(T value) {
        Node cur = root;
        while (cur != NIL) {
            int cmp = value.compareTo(cur.value);
            if (cmp == 0) return cur;
            cur = cmp < 0 ? cur.left : cur.right;
        }
        return NIL;
    }

    // ===================== Обхід =====================

    public List<T> inOrder() {
        List<T> out = new ArrayList<>();
        inOrder(root, out::add);
        return out;
    }

    public List<T> preOrder() {
        List<T> out = new ArrayList<>();
        preOrder(root, out::add);
        return out;
    }

    public List<T> postOrder() {
        List<T> out = new ArrayList<>();
        postOrder(root, out::add);
        return out;
    }

    /** Обхід у ширину (по рівнях) */
    public List<T> levelOrder() {
        List<T> out = new ArrayList<>();
        if (root == NIL) return out;
        Deque<Node> queue = new ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            Node n = queue.poll();
            out.add(n.value);
            if (n.left != NIL) queue.add(n.left);
            if (n.right != NIL) queue.add(n.right);
        }
        return out;
    }

    private void inOrder(Node n, Consumer<T> action) {
        if (n == NIL) return;
        inOrder(n.left, action);
        action.accept(n.value);
        inOrder(n.right, action);
    }

    private void preOrder(Node n, Consumer<T> action) {
        if (n == NIL) return;
        action.accept(n.value);
        preOrder(n.left, action);
        preOrder(n.right, action);
    }

    private void postOrder(Node n, Consumer<T> action) {
        if (n == NIL) return;
        postOrder(n.left, action);
        postOrder(n.right, action);
        action.accept(n.value);
    }

    // ===================== Перевірка властивостей =====================

    public int height() {
        return height(root);
    }

    private int height(Node n) {
        return n == NIL ? 0 : 1 + Math.max(height(n.left), height(n.right));
    }

    /**
     * Перевіряє властивості червоно-чорного дерева.
     * @return чорна висота дерева або -1, якщо властивості порушено
     */
    public int checkProperties() {
        if (root.color != Color.BLACK) return -1;
        return blackHeight(root);
    }

    private int blackHeight(Node n) {
        if (n == NIL) return 1;
        if (n.color == Color.RED && (n.left.color == Color.RED || n.right.color == Color.RED)) {
            return -1;                                     // два червоні вузли поспіль
        }
        int left = blackHeight(n.left);
        int right = blackHeight(n.right);
        if (left == -1 || right == -1 || left != right) return -1;
        return left + (n.color == Color.BLACK ? 1 : 0);
    }

    // ===================== Відображення =====================

    /**
     * Виводить дерево «боком»: корінь ліворуч, правий нащадок вище, лівий нижче.
     * Колір вузла позначається як (R) або (B).
     */
    public String toTreeString() {
        if (root == NIL) return "(empty tree)";
        StringBuilder sb = new StringBuilder();
        print(root.right, "", true, sb);
        sb.append(label(root)).append('\n');
        print(root.left, "", false, sb);
        return sb.toString();
    }

    private void print(Node n, String prefix, boolean isRight, StringBuilder sb) {
        if (n == NIL) return;
        print(n.right, prefix + (isRight ? "        " : "│       "), true, sb);
        sb.append(prefix).append(isRight ? "┌────── " : "└────── ").append(label(n)).append('\n');
        print(n.left, prefix + (isRight ? "│       " : "        "), false, sb);
    }

    private String label(Node n) {
        return n.value + (n.color == Color.RED ? "(R)" : "(B)");
    }
}
