// just an array with inverse indexing via hashmap
import java.util.ArrayList;
import java.util.HashMap;

public class BijectiveArray<T> {
    public ArrayList<T> array; // public for easy iteration
    public HashMap<T,Integer> indices;
    public int size;

    public BijectiveArray() {
        array = new ArrayList<T>();
        indices = new HashMap<T,Integer>();
        size = 0;
    }

    public boolean add(T new_elt) {
        if (indices.get(new_elt) != null) {
            return false;
        }   
        array.add(new_elt);
        indices.put(new_elt, size++);
        return true;
    }

    public boolean contains(T target) {
        return indices.containsKey(target);
    }

    public int indexOf(T target) {
        return indices.get(target);
    }

    public T get(int index) {
        return array.get(index);
    }
}