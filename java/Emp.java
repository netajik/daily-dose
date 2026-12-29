public class Emp {
    String name;

    Emp(String name) {
        this.name = name;
    }
}

class MemoryDemo {
    static Emp saved; // static field, lives as long as the class is loaded

    static Emp create() {
        Emp local = new Emp("Ravi"); // local ref on the stack, object on the heap
        return local; // caller gets a reference to the object
    } // local is gone; the object stays alive

    static void store() {
        Emp temp = new Emp("Sita");
        saved = temp; // a field now points to the object
    } // temp is gone; the object stays (saved points to it)

    static void lost() {
        Emp x = new Emp("Ghost");
    } // x is gone, nothing points to "Ghost" -> eligible for GC

    public static void main(String[] args) {
        Emp a = create();
        System.out.println(a.name); // Ravi (alive through the returned reference)

        store();
        System.out.println(saved.name); // Sita (alive through the field)

        lost(); // "Ghost" can't be reached, GC may free it

        saved = null; // now "Sita" is unreachable too -> eligible for GC

        // Strings
        String s1 = "hi";
        String s2 = "hi";
        String s3 = new String("hi");
        System.out.println(s1 == s2); // true (same pool object)
        System.out.println(s1 == s3); // false (s3 is a separate heap object)
        System.out.println(s1.equals(s3)); // true (same content)
    }
}
