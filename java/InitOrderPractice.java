// Practice: class loading + object init order.
// HOW TO USE: read main(), write your predicted output on paper, THEN run:
//   javac InitOrderPractice.java && java InitOrderPractice
// Expected output + why = at the bottom of this file (don't peek first).

class Parent {
    static int count = log("1. Parent static field");
    static { log("2. Parent static block"); }

    private int secret = log("3. Parent instance field (private)");
    { log("4. Parent instance block"); }

    Parent() {                                  // compiler inserts super() -> Object()
        log("5. Parent() ctor, this = " + getClass().getSimpleName()
                + " id=" + System.identityHashCode(this));
        show();                                 // TRAP: calls Child's override
    }

    void show() { log("Parent.show"); }
    int getSecret() { return secret; }
    void setSecret(int s) { secret = s; }

    static int log(String msg) { System.out.println(msg); return 1; }
}

class Child extends Parent {
    static { log("6. Child static block"); }

    int x = 5;                                  // assigned AFTER Parent() finishes
    String name = "child";
    { log("7. Child instance block, x=" + x); }

    Child() {
        this(0);                                // this() -> no instance init here
        log("9. Child() ctor");
    }

    Child(int v) {                              // this ctor calls super() -> runs instance init
        log("8. Child(int) ctor, id=" + System.identityHashCode(this));
        setSecret(42);                          // private parent field: only via parent's method
        // secret = 42;                         // compile error: private in Parent
    }

    @Override
    void show() { log("   Child.show -> x=" + x + ", name=" + name); }
}

public class InitOrderPractice {
    static { System.out.println("0. Main static block"); }

    public static void main(String[] args) {
        System.out.println("--- A: static field via Child ref ---");
        System.out.println("count=" + Child.count);   // which static blocks run?

        System.out.println("--- B: first new Child() ---");
        Child c = new Child();
        System.out.println("secret=" + c.getSecret());

        System.out.println("--- C: second new Child() ---");
        new Child();

        System.out.println("--- D: class loaders ---");
        System.out.println("String loader: " + String.class.getClassLoader());
        System.out.println("Child loader : " + Child.class.getClassLoader().getName());
    }
}

/* ===================== EXPECTED OUTPUT (ids will differ) =====================
0. Main static block                 <- Main class initialized before main()
--- A: static field via Child ref ---
1. Parent static field               <- count is declared in Parent -> ONLY Parent initialized
2. Parent static block
count=1                              <- Child static block did NOT run
--- B: first new Child() ---
6. Child static block                <- first real use of Child; Parent already done
3. Parent instance field (private)   <- Parent part first (private field still in object)
4. Parent instance block
5. Parent() ctor, this = Child id=111   <- 'this' is already the Child object
   Child.show -> x=0, name=null      <- TRAP: Child fields still defaults (zeroed by new)
7. Child instance block, x=5         <- now Child fields get real values
8. Child(int) ctor, id=111           <- SAME id -> ONE object
9. Child() ctor                      <- this(0) returned; Child() body runs last
secret=42
--- C: second new Child() ---
3. Parent instance field (private)   <- no static lines: statics run once per class
4. Parent instance block
5. Parent() ctor, this = Child id=222
   Child.show -> x=0, name=null
7. Child instance block, x=5
8. Child(int) ctor, id=222
9. Child() ctor
--- D: class loaders ---
String loader: null                  <- bootstrap loader (native) -> null
Child loader : app                   <- application class loader

PRACTICE TWEAKS (predict, then run):
 1. Change Parent() to Parent(int v) only. What breaks and how do you fix it?
    -> Child(int) fails to compile (implicit super() missing); add super(v) as first line.
 2. Move "static int count" BELOW the static block and make the block print count. Value?
    -> "count" by simple name = compile error (illegal forward reference);
       print "Parent.count" instead -> 0 (default, textual order), then set to 1.
 3. Make x "final int x = 5;". What does Child.show print from Parent()?
    -> x=5 (compile-time constant, inlined), name still null.
============================================================================== */