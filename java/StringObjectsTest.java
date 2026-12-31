public class StringObjectsTest {
    public static void main(String[] args) {
        String a = new String("Hi");   // creates: "Hi" in pool + 1 heap object
        String b = new String("Hi");   // creates: only 1 heap object (pool "Hi" reused)
        String p = "Hi";               // no new object, just points to pool "Hi"

        // Each object has its own identity number
        System.out.println("a    : " + System.identityHashCode(a));
        System.out.println("b    : " + System.identityHashCode(b));
        System.out.println("pool : " + System.identityHashCode(p));

        System.out.println("a == b          : " + (a == b));          // false: 2 different heap objects
        System.out.println("a == p          : " + (a == p));          // false: heap object != pool object
        System.out.println("a.intern() == p : " + (a.intern() == p)); // true: only one "Hi" in pool
        System.out.println("a.equals(p)     : " + a.equals(p));       // true: same content
    }
}