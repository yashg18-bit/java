import java.util.ArrayList;
import java.util.List;

/**
 * TOPIC 5: OBJECT-ORIENTED PROGRAMMING
 * Many classes live in ONE file here (only one may be public).
 * Run: javac Topic05_OOP.java && java Topic05_OOP
 */
public class Topic05_OOP {

    public static void main(String[] args) {
        classesAndConstructors();
        thisKeyword();
        staticKeyword();
        finalKeyword();
        encapsulation();
        inheritance();
        polymorphism();
        abstraction();
        interfaces();
        accessModifiers();
        relationships();
        innerClasses();
        objectClassMethods();
    }

    // 5.1 CLASSES & OBJECTS, 5.2 CONSTRUCTORS, 5.3 OVERLOADING ------------
    static void classesAndConstructors() {
        System.out.println("--- Class, Object, Constructors ---");
        // class = blueprint; object = instance created with 'new' (stored in heap)
        Student s1 = new Student();                  // default/no-arg constructor
        Student s2 = new Student("Yash", 21);        // parameterized
        Student s3 = new Student("Amit");            // overloaded
        Student s4 = new Student(s2);                // copy constructor
        s1.display(); s2.display(); s3.display(); s4.display();
        Student s5 = s2;                             // reference copy: same object
        s5.age = 99;
        System.out.println(s2.age);                  // 99
    }

    static class Student {
        String name;                                 // instance variables (fields)
        int age;

        Student() { this("Unknown", 0); }            // constructor chaining with this(...)
        Student(String name) { this(name, 18); }     // constructor overloading
        Student(String name, int age) { this.name = name; this.age = age; }
        Student(Student other) { this.name = other.name; this.age = other.age; }

        void display() { System.out.println(name + " (" + age + ")"); }   // instance method
        // Constructor rules: same name as class, no return type, called by new.
        // If you write NO constructor, compiler adds a default one.
    }

    // 5.4 this KEYWORD ----------------------------------------------------
    static void thisKeyword() {
        System.out.println("--- this ---");
        // this.field  -> disambiguate from param  | this(...) -> call another constructor
        // this.method() -> call current object's method | return this -> method chaining
        Builder b = new Builder().setA(1).setB(2).setA(10);
        System.out.println(b);
    }
    static class Builder {
        int a, b;
        Builder setA(int a) { this.a = a; return this; }
        Builder setB(int b) { this.b = b; return this; }
        public String toString() { return "a=" + a + ", b=" + b; }
    }

    // 5.5 static KEYWORD --------------------------------------------------
    static void staticKeyword() {
        System.out.println("--- static ---");
        Counter c1 = new Counter(), c2 = new Counter(), c3 = new Counter();
        System.out.println(Counter.count + " " + Counter.getCount());     // shared by all: 3
        System.out.println(Counter.MAX);
    }
    static class Counter {
        static int count = 0;                        // one copy for the whole class
        static final int MAX = 100;
        int id;
        static { System.out.println("static block runs once when class loads"); }
        { id = ++count; }                            // instance init block: runs before every constructor
        static int getCount() { return count; }      // static method: can only touch static members directly
        // static nested class, static import, and static methods are common uses
    }

    // 5.6 final KEYWORD ---------------------------------------------------
    static void finalKeyword() {
        System.out.println("--- final ---");
        final int x = 10;                            // variable: constant
        // x = 20;                                   // ERROR
        final int[] arr = {1, 2};
        arr[0] = 5;                                  // OK: reference is final, content isn't
        // arr = new int[3];                         // ERROR
        System.out.println(arr[0] + x);
        // final method  -> cannot be overridden
        // final class   -> cannot be extended (e.g., String)
        System.out.println(new Circle(2).area());
    }
    static final class Circle {                      // final class
        final double r;                              // blank final: set once in constructor
        static final double PI = 3.14159;
        Circle(double r) { this.r = r; }
        final double area() { return PI * r * r; }   // final method
    }

    // 5.7 ENCAPSULATION: private fields + public getters/setters ----------
    static void encapsulation() {
        System.out.println("--- Encapsulation ---");
        BankAccount acc = new BankAccount("ACC1", 1000);
        acc.deposit(500);
        acc.withdraw(200);
        acc.withdraw(5000);
        // acc.balance = 1_000_000;                  // ERROR: private
        System.out.println(acc.getBalance());
    }
    static class BankAccount {
        private final String id;
        private double balance;
        BankAccount(String id, double balance) { this.id = id; this.balance = balance; }
        public double getBalance() { return balance; }        // getter
        public void deposit(double amt) { if (amt > 0) balance += amt; }   // validation in setter-like method
        public void withdraw(double amt) {
            if (amt > balance) System.out.println("Insufficient funds");
            else balance -= amt;
        }
    }

    // 5.8 INHERITANCE (IS-A) + 5.9 OVERRIDING -----------------------------
    static void inheritance() {
        System.out.println("--- Inheritance & Overriding ---");
        Dog d = new Dog("Bruno");
        d.eat();                                     // inherited
        d.sound();                                   // overridden
        d.fetch();                                   // own method
        Puppy p = new Puppy("Tiny");                 // multilevel: Animal -> Dog -> Puppy
        p.sound();
        // Java: single class inheritance only (multiple via interfaces)
        // Types: single, multilevel, hierarchical (Dog & Cat extend Animal)
    }
    static class Animal {
        String name;
        Animal(String name) { this.name = name; System.out.println("Animal ctor"); }
        void eat() { System.out.println(name + " eats"); }
        void sound() { System.out.println("Some sound"); }
        static void who() { System.out.println("Animal static"); }
    }
    static class Dog extends Animal {
        Dog(String name) { super(name); System.out.println("Dog ctor"); }  // super() must be first line
        @Override                                    // method overriding: same signature, runtime decided
        void sound() { super.sound(); System.out.println(name + " barks"); }
        void fetch() { System.out.println(name + " fetches"); }
        // Overriding rules: same name/params, return type same (or covariant), access not weaker,
        // cannot override static/final/private. Static methods get "hidden", not overridden.
    }
    static class Puppy extends Dog {
        Puppy(String name) { super(name); }
        @Override void sound() { System.out.println(name + " squeaks"); }
    }

    // 5.10 POLYMORPHISM ---------------------------------------------------
    static void polymorphism() {
        System.out.println("--- Polymorphism ---");
        // Compile-time (static): method overloading
        Calc c = new Calc();
        System.out.println(c.sum(1, 2) + " " + c.sum(1.5, 2.5) + " " + c.sum(1, 2, 3));
        // Runtime (dynamic): overriding + upcasting
        Animal a = new Dog("Rex");                   // parent ref -> child object
        a.sound();                                   // Dog's version is called
        // a.fetch();                                // ERROR: ref type decides what's visible
        if (a instanceof Dog dog) dog.fetch();       // pattern matching instanceof (Java 16+)
        Dog d = (Dog) a;                             // downcast (explicit)
        Animal[] zoo = {new Dog("A"), new Puppy("B"), new Animal("C")};
        for (Animal an : zoo) an.sound();            // same call, different behaviour
        // Fields are NOT polymorphic, only instance methods are.
    }
    static class Calc {
        int sum(int a, int b) { return a + b; }
        double sum(double a, double b) { return a + b; }
        int sum(int a, int b, int c) { return a + b + c; }
    }

    // 5.11 ABSTRACTION + 5.12 ABSTRACT CLASSES ----------------------------
    static void abstraction() {
        System.out.println("--- Abstract Classes ---");
        Shape[] shapes = {new Rect(4, 5), new Tri(3, 6)};
        for (Shape s : shapes) { s.describe(); System.out.println("area=" + s.area()); }
        // Shape s = new Shape();                    // ERROR: can't instantiate abstract class
    }
    static abstract class Shape {
        String color = "red";
        Shape() { System.out.println("Shape ctor"); }           // abstract classes can have constructors
        abstract double area();                                  // no body: subclasses MUST implement
        void describe() { System.out.println("A " + color + " " + getClass().getSimpleName()); }  // concrete method
    }
    static class Rect extends Shape {
        double w, h;
        Rect(double w, double h) { this.w = w; this.h = h; }
        double area() { return w * h; }
    }
    static class Tri extends Shape {
        double b, h;
        Tri(double b, double h) { this.b = b; this.h = h; }
        double area() { return 0.5 * b * h; }
    }

    // 5.13 INTERFACES -----------------------------------------------------
    static void interfaces() {
        System.out.println("--- Interfaces ---");
        Duck d = new Duck();
        d.fly(); d.swim(); d.info(); Flyable.helper();
        Flyable f = d;                               // interface reference
        f.fly();
        Flyable anon = new Flyable() {               // anonymous class
            public void fly() { System.out.println("anonymous fly"); }
        };
        anon.fly();
        Flyable lambda = () -> System.out.println("lambda fly");   // functional interface (1 abstract method)
        lambda.fly();
        System.out.println(Flyable.MAX_HEIGHT);      // fields are public static final
    }
    interface Flyable {
        int MAX_HEIGHT = 1000;                       // implicitly public static final
        void fly();                                  // implicitly public abstract
        default void info() { System.out.println("default method in interface"); }   // Java 8
        static void helper() { System.out.println("static method in interface"); }   // Java 8
        // private methods allowed too (Java 9)
    }
    interface Swimmable { void swim(); }
    static class Duck implements Flyable, Swimmable {   // multiple interface implementation
        public void fly() { System.out.println("Duck flies"); }
        public void swim() { System.out.println("Duck swims"); }
    }
    // Interface can extend multiple interfaces:  interface A extends B, C { }
    // Abstract class vs Interface: state+constructors+partial impl  vs  contract+multiple inheritance

    // 5.14 ACCESS MODIFIERS ----------------------------------------------
    static void accessModifiers() {
        System.out.println("--- Access Modifiers ---");
        Access a = new Access();
        // Modifier  | class | package | subclass | world
        // private   |  yes  |   no    |   no     |  no
        // default   |  yes  |  yes    |   no     |  no
        // protected |  yes  |  yes    |  yes     |  no
        // public    |  yes  |  yes    |  yes     |  yes
        System.out.println(a.pub + a.prot + a.def);
        // NOTE: a.priv would compile HERE only because Access is nested inside Topic05_OOP
        // (nested classes share private access with their top-level class).
        // From a separate top-level class, a.priv is a compile error.
    }
    static class Access {
        public int pub = 1;
        protected int prot = 2;
        int def = 3;                                 // package-private (no keyword)
        private int priv = 4;
    }

    // 5.15 PACKAGES -------------------------------------------------------
    // package com.yash.project;            <- first line of a file, matches folder structure
    // import java.util.List;               <- import single class
    // import java.util.*;                  <- import all in package
    // import static java.lang.Math.*;      <- static import
    // Compile: javac -d out com/yash/project/Main.java ; Run: java -cp out com.yash.project.Main
    // java.lang is auto-imported.

    // 5.16 ASSOCIATION, AGGREGATION, COMPOSITION -------------------------
    static void relationships() {
        System.out.println("--- Association / Aggregation / Composition ---");
        // ASSOCIATION: general "uses-a" relation (Teacher <-> Student)
        // AGGREGATION: "has-a", weak - part can exist without whole (Department has Teachers)
        Teacher t1 = new Teacher("Mr. A");
        Department dept = new Department("CS");
        dept.teachers.add(t1);                       // t1 lives on even if dept is gone
        // COMPOSITION: "has-a", strong - part dies with whole (House has Rooms)
        House h = new House(2);
        System.out.println(dept.name + " teachers=" + dept.teachers.size() + " rooms=" + h.rooms.size());
    }
    static class Teacher { String name; Teacher(String n) { name = n; } }
    static class Department { String name; List<Teacher> teachers = new ArrayList<>(); Department(String n) { name = n; } }
    static class House {
        class Room { }                               // Room can't exist without House
        List<Room> rooms = new ArrayList<>();
        House(int n) { for (int i = 0; i < n; i++) rooms.add(new Room()); }
    }

    // 5.17 INNER CLASSES --------------------------------------------------
    static void innerClasses() {
        System.out.println("--- Inner Classes ---");
        Outer o = new Outer();
        Outer.Inner in = o.new Inner();              // member inner class
        in.show();
        Outer.StaticNested sn = new Outer.StaticNested();   // static nested (no outer instance)
        sn.show();
        o.localClassDemo();
        // Anonymous inner class: see interfaces() above
    }
    static class Outer {
        private int data = 42;
        class Inner {                                // can access outer's private members
            void show() { System.out.println("Inner sees data=" + data); }
        }
        static class StaticNested {
            void show() { System.out.println("StaticNested: no access to instance data"); }
        }
        void localClassDemo() {
            class Local { void hi() { System.out.println("Local class, data=" + data); } }   // inside a method
            new Local().hi();
        }
    }

    // BONUS: Object class methods (toString, equals, hashCode) -----------
    static void objectClassMethods() {
        System.out.println("--- Object methods ---");
        Point p1 = new Point(1, 2), p2 = new Point(1, 2);
        System.out.println(p1 + " " + (p1 == p2) + " " + p1.equals(p2) + " " + (p1.hashCode() == p2.hashCode()));
        record Pair(int a, String b) { }             // record (Java 16+): immutable data class
        Pair pr = new Pair(1, "x");
        System.out.println(pr + " " + pr.a() + " " + pr.equals(new Pair(1, "x")));
    }
    static class Point {
        int x, y;
        Point(int x, int y) { this.x = x; this.y = y; }
        @Override public String toString() { return "(" + x + "," + y + ")"; }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Point)) return false;
            Point p = (Point) o;
            return x == p.x && y == p.y;
        }
        @Override public int hashCode() { return java.util.Objects.hash(x, y); }   // equal objects => equal hash
    }
}
