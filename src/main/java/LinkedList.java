public class LinkedList {
    private Node head;
    private Node tail;

    public void append(State state) {
        Node newNode = new Node(state);
        if (head == null) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            newNode.prev = tail;
            tail = newNode;
        }
    }


    public void prepend(State state) {
        Node newNode = new Node(state);
        if (head == null) {
            head = tail = newNode;
        } else {
            newNode.next = head;
            head.prev = newNode;
            head = newNode;
        }
    }

    public Node head() {
        return head;
    }

    public Node tail() {
        return tail;
    }
}

class Node {
    State state;
    Node next;
    Node prev;

    Node(State state) {
        this.state = state;
    }
}