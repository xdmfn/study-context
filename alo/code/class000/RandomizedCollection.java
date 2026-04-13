package class000;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

class RandomizedCollection {

    private HashMap<Integer, HashSet<Integer>> map;
    private ArrayList<Integer> arr;

    public RandomizedCollection() {
       map = new HashMap<>();
       arr = new ArrayList<>();
    }
    
    public boolean insert(int val) {
        arr.add(val);
        HashSet<Integer> set = map.getOrDefault(val, new HashSet<>());
        set.add(arr.size()-1);
        map.put(val,set);
        return set.size() == 1;
    }
    
    public boolean remove(int val) {
        if(!map.containsKey(val)){
            return false;
        }
        HashSet<Integer> set = map.get(val);
        Integer valIndex = set.iterator().next();
        Integer endValue = arr.get(arr.size() - 1);
        if(val == endValue){
            set.remove(arr.size()-1);
        }else{
            HashSet<Integer> endValueSet = map.get(endValue);
            endValueSet.remove(arr.size()-1);
            endValueSet.add(valIndex);
            arr.set(valIndex,endValue);
            set.remove(valIndex);
        }
        arr.remove(arr.size()-1);
        if(set.isEmpty()){
            map.remove(val);
        }
        return true;
    }
    
    public int getRandom() {
        return arr.get((int)(Math.random()*arr.size()));
    }
}

/**
 * Your RandomizedCollection object will be instantiated and called as such:
 * RandomizedCollection obj = new RandomizedCollection();
 * boolean param_1 = obj.insert(val);
 * boolean param_2 = obj.remove(val);
 * int param_3 = obj.getRandom();
 */