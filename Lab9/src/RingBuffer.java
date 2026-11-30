/**
 * Потокобезпечний кільцевий буфер на зв'язному списку, замкненому в кільце.
 * head – вузол, з якого читаємо (головний індекс), tail – вузол, у який пишемо (кінцевий індекс).
 * head == tail означає порожній буфер. Буфер повний, коли tail.next == head,
 * тому для місткості capacity створюється capacity + 1 вузол.
 */
public class RingBuffer<T> {
    private static class Node<T> {
        T value;
        Node<T> next;
    }

    private final int capacity;
    private Node<T> head;
    private Node<T> tail;
    private int size;
    private int putWaits;  // скільки разів записувач чекав на вільне місце
    private int takeWaits; // скільки разів читач чекав на дані

    public RingBuffer(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be >= 1");
        }
        this.capacity = capacity;
        Node<T> first = new Node<>();
        Node<T> current = first;
        for (int i = 0; i < capacity; i++) {
            current.next = new Node<>();
            current = current.next;
        }
        current.next = first; // замикаємо список у кільце
        head = first;
        tail = first;
    }

    public synchronized void put(T value) throws InterruptedException {
        while (tail.next == head) { // буфер повний – чекаємо
            putWaits++;
            wait();
        }
        tail.value = value;
        tail = tail.next; // при виході за край список сам переходить на перший вузол
        size++;
        notifyAll();
    }

    public synchronized T take() throws InterruptedException {
        while (head == tail) { // буфер порожній – чекаємо
            takeWaits++;
            wait();
        }
        T value = head.value;
        head.value = null;
        head = head.next;
        size--;
        notifyAll();
        return value;
    }

    public synchronized int size() {
        return size;
    }

    public int capacity() {
        return capacity;
    }

    public synchronized int getPutWaits() {
        return putWaits;
    }

    public synchronized int getTakeWaits() {
        return takeWaits;
    }
}
