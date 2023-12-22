import java.util.Arrays;

public class CharBuffer {
    char[] arr;
    int cursor; 

    public CharBuffer(int size) {
        arr = new char[size];
        cursor = 0;
    }

    public CharBuffer(char[] source) {
        arr = Arrays.copyOf(source, source.length);
        cursor = 0;
    }

    void write(char c) {
        arr[cursor] = c;
        cursor = (cursor + 1) % arr.length;
    }

    // offset may be negative!
    char get(int offset) throws IndexOutOfBoundsException {
        if (offset < -arr.length) throw new IndexOutOfBoundsException(offset);
        return arr[(cursor + offset + arr.length) % arr.length];
    }
}