import java.util.ArrayList;
import java.util.Stack;

public class Tensor { // now it's a sparse array/tree!
    int dimension;
    int sideLength;
    Tensor[] array;
    float value; // only populated for 0-dimensional tensors
    private class TensorException extends Exception {
        public TensorException(String msg) {
            super(msg);
        }
    }

    private class TensorSubtreeException extends Exception {
        public TensorSubtreeException(String msg) {
            super(msg);
        }
    }

    public Tensor(int dimension, int sideLength) throws TensorException {
        this.dimension = dimension;
        this.sideLength = sideLength;
        if (dimension < 0) {
            throw new TensorException("Cannot create tensor with dimension less than 0");
        }
        if (dimension == 0) {
            array = null;
            value = 0; // this is unnecessary but I'll write it out explicitly
        } else {
            array = new Tensor[sideLength];
            // for (int i = 0; i < sideLength; i++) {
            //     array[i] = new Tensor(dimension-1, sideLength);
            // }
        }
    }

    public boolean hasSubarray(int[] indices) throws TensorException {
        return (getSubarray(indices) != null);
    }

    // given `indices`, ensure that a subtree with this path exists.
    // general method: start from the root of the tree, then walk down along the path, adding new subtrees as needed.
    // returns the touched subtree.
    private Tensor touchSubarray(int[] indices) throws TensorException {
        if (indices.length > dimension) {
            throw new TensorException("Index depth " + indices.length + " is deeper than tensor dimension " + dimension);
        }
        Tensor leaf = this;
        for (int idx : indices) { // walk down the path, creating new subtrees as needed to reach the end
            Tensor trailer = leaf;
            leaf = leaf.array[idx];
            if (leaf == null) { // create new subtree if it's absent
                leaf = new Tensor(trailer.dimension-1, sideLength);
                trailer.array[idx] = leaf;
            }
        }
        return leaf;
    }

    // given a path from the root to a certain subarray, return the subarray!
    // returns null if the subarray does not exist
    public Tensor getSubarray(int[] indices) throws TensorException  {
        if (indices.length > dimension) {
            throw new TensorException("Index depth " + indices.length + " is deeper than tensor dimension " + dimension);
        }
        Tensor result = this;
        for (int idx : indices) {
            Tensor child = result.array[idx];
            if (child == null) {
                return null; 
                // throw new TensorSubtreeException("Child not found!!!1!");
            }
            result = child;
        }
        return result;
    }
    
    public boolean hasValue(int[] indices) throws TensorException {
        return hasSubarray(indices); // um this is a dumb method
    }

    public float getValue(int[] indices) throws TensorException {
        if (indices.length > dimension) {
            throw new TensorException("Index depth " + indices.length + " exceeds tensor dimension " + dimension);
        }
        Tensor zeroDim = getSubarray(indices); 
        if (zeroDim == null) {
            return Float.NaN;
        }
        return zeroDim.value;
    }

    public String toString() {
        if (dimension == 0) {return String.valueOf(value);}
        StringBuilder result = new StringBuilder();
        result.append("[");
        for (Tensor t : array) {
            if (t != null) {
                result.append(t).append(", ");
            } else {
                result.append("X, "); // marker for empty slot
            }

        }
        result.append("]");
        return result.toString();
    }
    
    public void setValue(int[] indices, float newValue) throws TensorException {
        if (indices.length > dimension) {
            throw new TensorException("Index depth " + indices.length + " exceeds tensor dimension " + dimension);
        }
        Tensor leaf = touchSubarray(indices);
        leaf.value = newValue;
    }

    // Returns the all of the subtrees of dimension `dimension` as an ArrayList
    // DFSes through the tensor
    public ArrayList<Tensor> iterator(int dimension) {
        ArrayList<Tensor> iterator = new ArrayList<Tensor>();
        Stack<Tensor> stack = new Stack<Tensor>();
        stack.push(this);
        while (!stack.isEmpty()) {
            Tensor top = stack.pop();
            if (top.dimension > dimension) {
                for (Tensor child : top.array) {
                    if (child != null) {
                        stack.push(child);
                    }
                }
            }
            if (top.dimension == dimension) {
                iterator.add(top);
            }
        }

        return iterator;
    }
}
