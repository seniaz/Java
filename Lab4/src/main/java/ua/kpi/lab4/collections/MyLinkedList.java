package ua.kpi.lab4.collections;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Двозв'язний список. Доступ за індексом — O(n), але пошук вузла
 * йде з ближчого кінця (head або tail), тож у гіршому випадку n/2 кроків.
 * Вставка/видалення на кінцях — O(1).
 */
public class MyLinkedList<E> extends AbstractMyList<E> {

    private static final class Node<E> {
        E value;
        Node<E> prev;
        Node<E> next;

        Node(Node<E> prev, E value, Node<E> next) {
            this.prev = prev;
            this.value = value;
            this.next = next;
        }
    }

    private Node<E> head;
    private Node<E> tail;
    private int size;
    private int modCount;

    public MyLinkedList() {
    }

    public MyLinkedList(MyList<? extends E> source) {
        addAll(source);
    }

    /** Знаходить вузол за індексом, рухаючись з ближчого кінця. */
    private Node<E> node(int index) {
        if (index < (size >> 1)) {
            Node<E> x = head;
            for (int i = 0; i < index; i++) {
                x = x.next;
            }
            return x;
        }
        Node<E> x = tail;
        for (int i = size - 1; i > index; i--) {
            x = x.prev;
        }
        return x;
    }

    private void linkLast(E e) {
        Node<E> newNode = new Node<>(tail, e, null);
        if (tail == null) {
            head = newNode;
        } else {
            tail.next = newNode;
        }
        tail = newNode;
        size++;
        modCount++;
    }

    private void linkBefore(E e, Node<E> succ) {
        Node<E> pred = succ.prev;
        Node<E> newNode = new Node<>(pred, e, succ);
        succ.prev = newNode;
        if (pred == null) {
            head = newNode;
        } else {
            pred.next = newNode;
        }
        size++;
        modCount++;
    }

    private E unlink(Node<E> x) {
        E value = x.value;
        Node<E> prev = x.prev;
        Node<E> next = x.next;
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
    public void add(E e) {
        linkLast(e);
    }

    @Override
    public void add(int index, E element) {
        checkPositionIndex(index);
        if (index == size) {
            linkLast(element);
        } else {
            linkBefore(element, node(index));
        }
    }

    @Override
    public void addAll(int index, E[] c) {
        requireArray(c);
        checkPositionIndex(index);
        if (c.length == 0) {
            return;
        }
        // Знаходимо вузли, між якими вставляємо, і вплітаємо ланцюжок за один прохід.
        Node<E> succ = (index == size) ? null : node(index);
        Node<E> pred = (succ == null) ? tail : succ.prev;

        for (E o : c) {
            Node<E> newNode = new Node<>(pred, o, null);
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

    public void addFirst(E e) {
        add(0, e);
    }

    public void addLast(E e) {
        linkLast(e);
    }

    public E getFirst() {
        if (head == null) {
            throw new NoSuchElementException("Список порожній");
        }
        return head.value;
    }

    public E getLast() {
        if (tail == null) {
            throw new NoSuchElementException("Список порожній");
        }
        return tail.value;
    }

    public E removeFirst() {
        if (head == null) {
            throw new NoSuchElementException("Список порожній");
        }
        return unlink(head);
    }

    public E removeLast() {
        if (tail == null) {
            throw new NoSuchElementException("Список порожній");
        }
        return unlink(tail);
    }

    @Override
    public E get(int index) {
        checkElementIndex(index);
        return node(index).value;
    }

    @Override
    public E remove(int index) {
        checkElementIndex(index);
        return unlink(node(index));
    }

    @Override
    public void set(int index, E element) {
        checkElementIndex(index);
        node(index).value = element;
    }

    @Override
    public int size() {
        return size;
    }

    public void clear() {
        Node<E> x = head;
        while (x != null) {
            Node<E> next = x.next;
            x.value = null;
            x.prev = null;
            x.next = null;
            x = next;
        }
        head = tail = null;
        size = 0;
        modCount++;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<>() {
            private Node<E> next = head;
            private Node<E> lastReturned;
            private int expectedModCount = modCount;

            @Override
            public boolean hasNext() {
                return next != null;
            }

            @Override
            public E next() {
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
