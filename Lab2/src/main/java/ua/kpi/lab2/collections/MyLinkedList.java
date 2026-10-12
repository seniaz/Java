package ua.kpi.lab2.collections;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Двозв'язний список. Доступ за індексом — O(n), але пошук вузла
 * йде з ближчого кінця (head або tail), тож у гіршому випадку n/2 кроків.
 * Вставка/видалення на кінцях — O(1).
 */
public class MyLinkedList extends AbstractMyList {

    private static final class Node {
        Object value;
        Node prev;
        Node next;

        Node(Node prev, Object value, Node next) {
            this.prev = prev;
            this.value = value;
            this.next = next;
        }
    }

    private Node head;
    private Node tail;
    private int size;
    private int modCount;

    public MyLinkedList() {
    }

    public MyLinkedList(Object[] c) {
        addAll(c);
    }

    /** Знаходить вузол за індексом, рухаючись з ближчого кінця. */
    private Node node(int index) {
        if (index < (size >> 1)) {
            Node x = head;
            for (int i = 0; i < index; i++) {
                x = x.next;
            }
            return x;
        }
        Node x = tail;
        for (int i = size - 1; i > index; i--) {
            x = x.prev;
        }
        return x;
    }

    private void linkLast(Object e) {
        Node newNode = new Node(tail, e, null);
        if (tail == null) {
            head = newNode;
        } else {
            tail.next = newNode;
        }
        tail = newNode;
        size++;
        modCount++;
    }

    /** Вставляє e перед вузлом succ (succ != null). */
    private void linkBefore(Object e, Node succ) {
        Node pred = succ.prev;
        Node newNode = new Node(pred, e, succ);
        succ.prev = newNode;
        if (pred == null) {
            head = newNode;
        } else {
            pred.next = newNode;
        }
        size++;
        modCount++;
    }

    private Object unlink(Node x) {
        Object value = x.value;
        Node prev = x.prev;
        Node next = x.next;
        if (prev == null) {
            head = next;
        } else {
            prev.next = next;
            x.prev = null;
        }
        if (next == null) {
            tail = prev;
        } else {
            next.prev = prev;
            x.next = null;
        }
        x.value = null;
        size--;
        modCount++;
        return value;
    }

    @Override
    public void add(Object e) {
        linkLast(e);
    }

    @Override
    public void add(int index, Object element) {
        checkPositionIndex(index);
        if (index == size) {
            linkLast(element);
        } else {
            linkBefore(element, node(index));
        }
    }

    @Override
    public void addAll(Object[] c) {
        addAll(size, c);
    }

    @Override
    public void addAll(int index, Object[] c) {
        requireArray(c);
        checkPositionIndex(index);
        if (c.length == 0) {
            return;
        }
        // Знаходимо вузли між якими вставляємо, і вплітаємо ланцюжок за один прохід.
        Node succ = (index == size) ? null : node(index);
        Node pred = (succ == null) ? tail : succ.prev;

        for (Object o : c) {
            Node newNode = new Node(pred, o, null);
            if (pred == null) {
                head = newNode;
            } else {
                pred.next = newNode;
            }
            pred = newNode;
        }
        if (succ == null) {
            tail = pred;
        } else {
            pred.next = succ;
            succ.prev = pred;
        }
        size += c.length;
        modCount++;
    }

    @Override
    public Object get(int index) {
        checkElementIndex(index);
        return node(index).value;
    }

    @Override
    public Object remove(int index) {
        checkElementIndex(index);
        return unlink(node(index));
    }

    @Override
    public void set(int index, Object element) {
        checkElementIndex(index);
        node(index).value = element;
    }

    @Override
    public int indexOf(Object o) {
        int i = 0;
        for (Node x = head; x != null; x = x.next, i++) {
            if (eq(o, x.value)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Node x = head; x != null; x = x.next) {
            result[i++] = x.value;
        }
        return result;
    }

    // --- Додаткові операції, природні для зв'язного списку ---

    public void addFirst(Object e) {
        if (head == null) {
            linkLast(e);
        } else {
            linkBefore(e, head);
        }
    }

    public void addLast(Object e) {
        linkLast(e);
    }

    public Object getFirst() {
        if (head == null) {
            throw new NoSuchElementException();
        }
        return head.value;
    }

    public Object getLast() {
        if (tail == null) {
            throw new NoSuchElementException();
        }
        return tail.value;
    }

    public Object removeFirst() {
        if (head == null) {
            throw new NoSuchElementException();
        }
        return unlink(head);
    }

    public Object removeLast() {
        if (tail == null) {
            throw new NoSuchElementException();
        }
        return unlink(tail);
    }

    public void clear() {
        Node x = head;
        while (x != null) {                        // розриваємо зв'язки, щоб допомогти GC
            Node next = x.next;
            x.prev = null;
            x.next = null;
            x.value = null;
            x = next;
        }
        head = tail = null;
        size = 0;
        modCount++;
    }

    @Override
    public Iterator<Object> iterator() {
        return new Iterator<>() {
            private Node next = head;
            private Node lastReturned;
            private int expectedModCount = modCount;

            @Override
            public boolean hasNext() {
                return next != null;
            }

            @Override
            public Object next() {
                checkForComodification();
                if (next == null) {
                    throw new NoSuchElementException();
                }
                lastReturned = next;
                next = next.next;
                return lastReturned.value;
            }

            @Override
            public void remove() {
                if (lastReturned == null) {
                    throw new IllegalStateException();
                }
                checkForComodification();
                unlink(lastReturned);
                lastReturned = null;
                expectedModCount = modCount;
            }

            private void checkForComodification() {
                if (modCount != expectedModCount) {
                    throw new ConcurrentModificationException();
                }
            }
        };
    }
}
