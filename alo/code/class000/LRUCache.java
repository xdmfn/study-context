package class000;

import java.util.HashMap;

class LRUCache {

    class DoubleNode{
        public int val;
        public int key;

        public DoubleNode last;
        public DoubleNode next;

        public DoubleNode(int key, int val) {
            this.key = key;
            this.val = val;
        }

    }

    class DoubleList{
        public DoubleNode head;
        public DoubleNode tail;

        public DoubleList() {
            this.head = null;
            this.tail = null;
        }

        public void addNode(DoubleNode node){
            if(node == null){
                return ;
            }
            if(head == null){
                head = node;
                tail = node;
            }else{
                tail.next = node;
                node.last = tail;
                tail = node;
            }
        }

        public void moveToTail(DoubleNode node){
            if(tail == node){
                return ;
            }
            if(head == node){
                head = node.next;
                head.last = null;
            }else{
                node.next.last = node.last;
                node.last.next = node.next;
            }
            tail.next = node;
            node.last = tail;
            tail = node;
            tail.next = null;
        }

        public DoubleNode removeHead(){
            if(head == null){
                return null;
            }
            DoubleNode ans = head;
            if(head == tail){
                head = null;
                tail = null;
            }else{
                head = ans.next;
                ans.next = null;
                head.last = null;
            }
            return ans;
        }
    }
    private final int cap;
    private DoubleList doubleList;
    private HashMap<Integer,DoubleNode> map;

    public LRUCache(int capacity) {
        cap = capacity;
        doubleList = new DoubleList();
        map = new HashMap<>();
    }
    
    public int get(int key) {
        if(map.containsKey(key)){
            DoubleNode node = map.get(key);
            doubleList.moveToTail(node);
            return node.val;
        }
        return -1;
    }
    
    public void put(int key, int value) {
        if(map.containsKey(key)){
            DoubleNode node = map.get(key);
            node.val = value;
            doubleList.moveToTail(node);
        }else{
            if(map.size() == cap){
                map.remove(doubleList.removeHead().key);
            }
            DoubleNode node = new DoubleNode(key,value);
            map.put(key,node);
            doubleList.addNode(node);
        }
    }
}
