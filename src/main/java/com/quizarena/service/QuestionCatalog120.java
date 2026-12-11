package com.quizarena.service;

import com.quizarena.model.Difficulty;
import com.quizarena.model.Question;

import java.util.ArrayList;
import java.util.List;

public final class QuestionCatalog120 {
    private static final List<Question> ALL_120 = buildAll120();

    private QuestionCatalog120() {
    }

    public static List<Question> getAllQuestions() {
        return new ArrayList<>(ALL_120);
    }

    private static Question q(
            String id,
            String category,
            Difficulty difficulty,
            String code,
            List<String> options,
            int correctIndex,
            String explanation
    ) {
        return new Question(id, category, difficulty, code, options, correctIndex, explanation);
    }

    private static List<Question> buildAll120() {
        List<Question> list = new ArrayList<>(120);

        // 1) STREAM_API (20 questions: 7 EASY, 7 MEDIUM, 6 HARD)
        list.add(q("str-01", "Stream API", Difficulty.EASY,
                "var res = List.of(1, 2, 3, 4).stream().filter(x -> x > 2).count();\nSystem.out.println(res);",
                List.of("1", "2", "3", "4"), 1, "2-ზე მეტია 3 და 4 — სულ 2 ელემენტი."));
        list.add(q("str-02", "Stream API", Difficulty.EASY,
                "var res = List.of(\"a\", \"bb\", \"ccc\").stream().map(String::length).toList();\nSystem.out.println(res.get(1));",
                List.of("1", "2", "3", "bb"), 1, "\"bb\"-ის სიგრძე არის 2."));
        list.add(q("str-03", "Stream API", Difficulty.EASY,
                "var res = List.of(5, 10, 15).stream().limit(2).toList();\nSystem.out.println(res);",
                List.of("[5]", "[5, 10]", "[10, 15]", "[5, 10, 15]"), 1, "limit(2) აბრუნებს პირველ ორ ელემენტს."));
        list.add(q("str-04", "Stream API", Difficulty.EASY,
                "var res = List.of(1, 2, 3).stream().skip(1).toList();\nSystem.out.println(res);",
                List.of("[1]", "[2, 3]", "[1, 2]", "[3]"), 1, "skip(1) ტოვებს პირველ ელემენტს და რჩება [2, 3]."));
        list.add(q("str-05", "Stream API", Difficulty.EASY,
                "boolean b = List.of(2, 4, 6).stream().allMatch(n -> n % 2 == 0);\nSystem.out.println(b);",
                List.of("true", "false", "0", "Error"), 0, "ყველა რიცხვი ლუწია, ამიტომ allMatch აბრუნებს true-ს."));
        list.add(q("str-06", "Stream API", Difficulty.EASY,
                "var s = List.of(\"hi\", \"java\").stream().findFirst().orElse(\"empty\");\nSystem.out.println(s);",
                List.of("hi", "java", "empty", "null"), 0, "findFirst() პირველ ელემენტს \"hi\"-ს აბრუნებს."));
        list.add(q("str-07", "Stream API", Difficulty.EASY,
                "int sum = List.of(1, 2, 3, 4).stream().mapToInt(Integer::intValue).sum();\nSystem.out.println(sum);",
                List.of("6", "8", "10", "12"), 2, "1 + 2 + 3 + 4 = 10."));

        list.add(q("str-08", "Stream API", Difficulty.MEDIUM,
                "var res = List.of(3, 1, 2, 2).stream().distinct().sorted().toList();\nSystem.out.println(res);",
                List.of("[1, 2, 3]", "[1, 2, 2, 3]", "[3, 2, 1]", "[1, 3]"), 0, "distinct() შლის დუბლიკატ 2-ს, sorted() ალაგებს ზრდადობით."));
        list.add(q("str-09", "Stream API", Difficulty.MEDIUM,
                "int val = List.of(2, 3, 4).stream().reduce(1, (a, b) -> a * b);\nSystem.out.println(val);",
                List.of("9", "18", "24", "10"), 2, "1 * 2 * 3 * 4 = 24."));
        list.add(q("str-10", "Stream API", Difficulty.MEDIUM,
                "var flat = List.of(List.of(1, 2), List.of(3, 4)).stream()\n    .flatMap(List::stream).toList();\nSystem.out.println(flat.size());",
                List.of("2", "3", "4", "8"), 2, "flatMap აერთიანებს ორ სიას ერთ 4-ელემენტიან ნაკადში."));
        list.add(q("str-11", "Stream API", Difficulty.MEDIUM,
                "boolean none = List.of(1, 3, 5).stream().noneMatch(x -> x % 2 == 0);\nSystem.out.println(none);",
                List.of("true", "false", "Error", "null"), 0, "არცერთი რიცხვი არ არის ლუწი -> true."));
        list.add(q("str-12", "Stream API", Difficulty.MEDIUM,
                "var map = List.of(\"go\", \"java\", \"c\").stream()\n    .collect(java.util.stream.Collectors.groupingBy(String::length));\nSystem.out.println(map.get(4).size());",
                List.of("0", "1", "2", "3"), 1, "4-სიმბოლოიანი სიტყვა მხოლოდ \"java\"-ა."));
        list.add(q("str-13", "Stream API", Difficulty.MEDIUM,
                "var res = List.of(10, 20, 30, 40).stream()\n    .takeWhile(x -> x < 25).toList();\nSystem.out.println(res);",
                List.of("[10, 20]", "[10, 20, 30]", "[10]", "[]"), 0, "takeWhile ჩერდება 30-ზე, რადგან 30 >= 25."));
        list.add(q("str-14", "Stream API", Difficulty.MEDIUM,
                "var res = List.of(10, 20, 30, 40).stream()\n    .dropWhile(x -> x < 25).toList();\nSystem.out.println(res);",
                List.of("[30, 40]", "[20, 30, 40]", "[40]", "[10, 20]"), 0, "dropWhile აგდებს 10-ს და 20-ს, რჩება [30, 40]."));

        list.add(q("str-15", "Stream API", Difficulty.HARD,
                "var list = new java.util.ArrayList<>(List.of(1, 2));\nvar stream = list.stream();\nlist.add(3);\nSystem.out.println(stream.count());",
                List.of("2", "3", "0", "ConcurrentModificationException"), 1, "Stream ოპერაციები terminal მომენტში სრულდება და ხედავს 3-ს."));
        list.add(q("str-16", "Stream API", Difficulty.HARD,
                "var opt = java.util.stream.Stream.<String>empty().findAny();\nSystem.out.println(opt.isPresent());",
                List.of("false", "true", "NoSuchElementException", "null"), 0, "ცარიელ Stream-ზე findAny() აბრუნებს Optional.empty()-ს."));
        list.add(q("str-17", "Stream API", Difficulty.HARD,
                "int x = List.of(5, 10, 15).stream().reduce(100, (a, b) -> a - b);\nSystem.out.println(x);",
                List.of("70", "130", "100", "-30"), 0, "100 - 5 - 10 - 15 = 70."));
        list.add(q("str-18", "Stream API", Difficulty.HARD,
                "var res = java.util.stream.IntStream.range(1, 5).boxed().toList();\nSystem.out.println(res);",
                List.of("[1, 2, 3, 4]", "[1, 2, 3, 4, 5]", "[0, 1, 2, 3, 4]", "[2, 3, 4]"), 0, "range(1, 5) მოიცავს 1-დან 4-ის ჩათვლით რიცხვებს."));
        list.add(q("str-19", "Stream API", Difficulty.HARD,
                "var res = java.util.stream.IntStream.rangeClosed(1, 4).average().orElse(0);\nSystem.out.println(res);",
                List.of("2.5", "2.0", "3.0", "10.0"), 0, "(1 + 2 + 3 + 4) / 4 = 2.5."));
        list.add(q("str-20", "Stream API", Difficulty.HARD,
                "long c = List.of(\"a\", \"b\", \"a\").stream().peek(s -> {}).distinct().count();\nSystem.out.println(c);",
                List.of("2", "3", "1", "0"), 0, "უნიკალური მნიშვნელობებია \"a\" და \"b\" — სულ 2."));

        // 2) OOP / მემკვიდრეობა (20 questions: 7 EASY, 7 MEDIUM, 6 HARD)
        list.add(q("oop-01", "OOP / მემკვიდრეობა", Difficulty.EASY,
                "class Base { int v = 10; }\nclass Sub extends Base {}\nSystem.out.println(new Sub().v);",
                List.of("10", "0", "Compile Error", "null"), 0, "Sub მემკვიდრეობით იღებს Base-ის ველს v = 10."));
        list.add(q("oop-02", "OOP / მემკვიდრეობა", Difficulty.EASY,
                "class Animal { String speak() { return \"...\"; } }\nclass Dog extends Animal { @Override String speak() { return \"Woof\"; } }\nSystem.out.println(new Dog().speak());",
                List.of("...", "Woof", "null", "Error"), 1, "Dog-ში გადაფარულია speak() და აბრუნებს \"Woof\"-ს."));
        list.add(q("oop-03", "OOP / მემკვიდრეობა", Difficulty.EASY,
                "record Point(int x, int y) {}\nvar p = new Point(4, 6);\nSystem.out.println(p.x() + p.y());",
                List.of("4", "6", "10", "Error"), 2, "4 + 6 = 10."));
        list.add(q("oop-04", "OOP / მემკვიდრეობა", Difficulty.EASY,
                "interface Greeter { default String hi() { return \"Hello\"; } }\nclass Bot implements Greeter {}\nSystem.out.println(new Bot().hi());",
                List.of("Hello", "null", "Error", "Bot"), 0, "Bot იყენებს Greeter-ის default მეთოდს \"Hello\"."));
        list.add(q("oop-05", "OOP / მემკვიდრეობა", Difficulty.EASY,
                "class Parent { Parent() { System.out.print(\"P\"); } }\nclass Child extends Parent { Child() { System.out.print(\"C\"); } }\nnew Child();",
                List.of("PC", "CP", "P", "C"), 0, "ჯერ მშობლის კონსტრუქტორი სრულდება (P), შემდეგ შვილის (C)."));
        list.add(q("oop-06", "OOP / მემკვიდრეობა", Difficulty.EASY,
                "abstract class Shape { abstract int area(); }\nclass Square extends Shape { int area() { return 25; } }\nSystem.out.println(new Square().area());",
                List.of("25", "5", "0", "Error"), 0, "Square ახორციელებს აბსტრაქტულ მეთოდს area() -> 25."));
        list.add(q("oop-07", "OOP / მემკვიდრეობა", Difficulty.EASY,
                "class A {} class B extends A {}\nSystem.out.println(new B() instanceof A);",
                List.of("true", "false", "Error", "null"), 0, "B არის A-ს ქვეკლასი, ამიტომ instanceof A არის true."));

        list.add(q("oop-08", "OOP / მემკვიდრეობა", Difficulty.MEDIUM,
                "class Parent { String id() { return \"Parent\"; } }\nclass Child extends Parent { @Override String id() { return \"Child\"; } }\nParent ref = new Child();\nSystem.out.println(ref.id());",
                List.of("Parent", "Child", "null", "Compile Error"), 1, "მეთოდებისთვის მოქმედებს დინამიური დისპეტჩერიზაცია -> \"Child\"."));
        list.add(q("oop-09", "OOP / მემკვიდრეობა", Difficulty.MEDIUM,
                "class Parent { int x = 5; }\nclass Child extends Parent { int x = 9; }\nParent ref = new Child();\nSystem.out.println(ref.x);",
                List.of("5", "9", "0", "Compile Error"), 0, "ველები (fields) არ გადაიფარება (no polymorphism on fields) -> Parent.x = 5."));
        list.add(q("oop-10", "OOP / მემკვიდრეობა", Difficulty.MEDIUM,
                "class Parent { Parent(int n) { System.out.print(n); } }\nclass Child extends Parent { Child() { super(7); } }\nnew Child();",
                List.of("7", "0", "Compile Error", "null"), 0, "super(7) იძახებს Parent(7) კონსტრუქტორს."));
        list.add(q("oop-11", "OOP / მემკვიდრეობა", Difficulty.MEDIUM,
                "interface I { static String tag() { return \"I\"; } }\nSystem.out.println(I.tag());",
                List.of("I", "Compile Error", "null", "Error"), 0, "Interface-ის static მეთოდი იძახება ინტერფეისის სახელით."));
        list.add(q("oop-12", "OOP / მემკვიდრეობა", Difficulty.MEDIUM,
                "class A { void show(int x) { System.out.print(\"int\"); } }\nclass B extends A { void show(double x) { System.out.print(\"double\"); } }\nnew B().show(5);",
                List.of("int", "double", "intdouble", "Error"), 0, "5 არის int და B-მ მემკვიდრეობით მიიღო show(int)."));
        list.add(q("oop-13", "OOP / მემკვიდრეობა", Difficulty.MEDIUM,
                "class Base { protected int n = 12; }\nclass Derived extends Base { int get() { return n + 3; } }\nSystem.out.println(new Derived().get());",
                List.of("12", "15", "3", "Compile Error"), 1, "protected ველი ხელმისაწვდომია ქვეკლასში -> 12 + 3 = 15."));
        list.add(q("oop-14", "OOP / მემკვიდრეობა", Difficulty.MEDIUM,
                "record Box<T>(T value) {}\nvar b = new Box<>(\"OK\");\nSystem.out.println(b.value());",
                List.of("OK", "null", "Error", "Box"), 0, "b.value() აბრუნებს \"OK\"-ს."));

        list.add(q("oop-15", "OOP / მემკვიდრეობა", Difficulty.HARD,
                "class A { A() { System.out.print(\"1\"); } { System.out.print(\"2\"); } }\nclass B extends A { B() { System.out.print(\"3\"); } { System.out.print(\"4\"); } }\nnew B();",
                List.of("2143", "1234", "2413", "1324"), 0, "ჯერ A-ს instance block (2) და კონსტრუქტორი (1), შემდეგ B-ს block (4) და კონსტრუქტორი (3)."));
        list.add(q("oop-16", "OOP / მემკვიდრეობა", Difficulty.HARD,
                "interface A { default String m() { return \"A\"; } }\ninterface B { default String m() { return \"B\"; } }\nclass C implements A, B { public String m() { return A.super.m() + B.super.m(); } }\nSystem.out.println(new C().m());",
                List.of("AB", "BA", "A", "B"), 0, "C აერთიანებს ორივე ინტერფეისის default მეთოდს -> \"AB\"."));
        list.add(q("oop-17", "OOP / მემკვიდრეობა", Difficulty.HARD,
                "class Base { static void who() { System.out.print(\"B\"); } }\nclass Sub extends Base { static void who() { System.out.print(\"S\"); } }\nBase b = new Sub();\nb.who();",
                List.of("B", "S", "BS", "Compile Error"), 0, "static მეთოდები არ ექვემდებარება overriding-ს (method hiding) -> \"B\"."));
        list.add(q("oop-18", "OOP / მემკვიდრეობა", Difficulty.HARD,
                "class P { Number get() { return 10; } }\nclass C extends P { @Override Integer get() { return 20; } }\nP p = new C();\nSystem.out.println(p.get());",
                List.of("10", "20", "Compile Error", "0"), 1, "Covariant return type (Integer extends Number) ვალიდურია -> 20."));
        list.add(q("oop-19", "OOP / მემკვიდრეობა", Difficulty.HARD,
                "class A { private int x = 1; int read() { return x; } }\nclass B extends A { int x = 2; }\nSystem.out.println(new B().read());",
                List.of("1", "2", "0", "Compile Error"), 0, "A.read() კითხულობს A.x-ს, რომელიც არის 1."));
        list.add(q("oop-20", "OOP / მემკვიდრეობა", Difficulty.HARD,
                "sealed interface Node permits Leaf {}\nfinal class Leaf implements Node { int v() { return 99; } }\nNode n = new Leaf();\nSystem.out.println(((Leaf) n).v());",
                List.of("99", "0", "ClassCastException", "Compile Error"), 0, "n რეალურად Leaf ობიექტია და v() აბრუნებს 99-ს."));

        // 3) EXCEPTIONS: try / catch / finally (20 questions: 7 EASY, 7 MEDIUM, 6 HARD)
        list.add(q("exc-01", "try / catch / finally", Difficulty.EASY,
                "String out = \"start\";\ntry {\n    out = \"ok\";\n} catch (Exception e) {\n    out = \"err\";\n}\nSystem.out.println(out);",
                List.of("start", "ok", "err", "null"), 1, "გამონაკლისი არ მომხდარა, ამიტომ out გახდა \"ok\"."));
        list.add(q("exc-02", "try / catch / finally", Difficulty.EASY,
                "int r = 0;\ntry {\n    int x = 10 / 0;\n} catch (ArithmeticException e) {\n    r = -1;\n}\nSystem.out.println(r);",
                List.of("0", "-1", "10", "Error"), 1, "0-ზე გაყოფა იწვევს ArithmeticException-ს და r ხდება -1."));
        list.add(q("exc-03", "try / catch / finally", Difficulty.EASY,
                "StringBuilder sb = new StringBuilder();\ntry {\n    sb.append(\"A\");\n} finally {\n    sb.append(\"B\");\n}\nSystem.out.println(sb);",
                List.of("A", "B", "AB", "BA"), 1 + 1, "finally ბლოკი ყოველთვის სრულდება -> \"AB\"."));
        list.add(q("exc-04", "try / catch / finally", Difficulty.EASY,
                "String msg = \"init\";\ntry {\n    throw new IllegalArgumentException();\n} catch (IllegalArgumentException e) {\n    msg = \"caught\";\n}\nSystem.out.println(msg);",
                List.of("init", "caught", "Exception", "null"), 1, "IllegalArgumentException იჭერება catch ბლოკში."));
        list.add(q("exc-05", "try / catch / finally", Difficulty.EASY,
                "int x = 1;\ntry {\n    x = 2;\n} finally {\n    x += 3;\n}\nSystem.out.println(x);",
                List.of("1", "2", "5", "3"), 2, "try-ში x=2, finally-ში 2+3=5."));
        list.add(q("exc-06", "try / catch / finally", Difficulty.EASY,
                "boolean hit = false;\ntry {\n    Integer.parseInt(\"abc\");\n} catch (NumberFormatException e) {\n    hit = true;\n}\nSystem.out.println(hit);",
                List.of("false", "true", "Error", "null"), 1, "\"abc\" არ არის რიცხვი, ამიტომ NumberFormatException დაიჭირება."));
        list.add(q("exc-07", "try / catch / finally", Difficulty.EASY,
                "String s = \"\";\ntry {\n    s += \"1\";\n} finally {\n    s += \"2\";\n}\nSystem.out.println(s);",
                List.of("1", "2", "12", "21"), 2, "სრულდება 1 შემდეგ 2 -> \"12\"."));

        list.add(q("exc-08", "try / catch / finally", Difficulty.MEDIUM,
                "StringBuilder sb = new StringBuilder();\ntry {\n    sb.append(\"T\");\n    throw new RuntimeException();\n} catch (RuntimeException e) {\n    sb.append(\"C\");\n} finally {\n    sb.append(\"F\");\n}\nSystem.out.println(sb);",
                List.of("TCF", "TF", "CF", "TFC"), 0, "თანმიმდევრობაა try (T) -> catch (C) -> finally (F)."));
        list.add(q("exc-09", "try / catch / finally", Difficulty.MEDIUM,
                "String res = \"\";\ntry {\n    String s = null;\n    s.length();\n} catch (NullPointerException e) {\n    res = \"NPE\";\n} catch (Exception e) {\n    res = \"EX\";\n}\nSystem.out.println(res);",
                List.of("NPE", "EX", "null", "Error"), 0, "პირველი შესაბამისი catch ბლოკია NullPointerException."));
        list.add(q("exc-10", "try / catch / finally", Difficulty.MEDIUM,
                "StringBuilder sb = new StringBuilder();\ntry {\n    sb.append(\"A\");\n    return;\n} finally {\n    sb.append(\"B\");\n}\n// თუ მეთოდი აბრუნებს sb.toString()-ს, რა იქნება?",
                List.of("AB", "A", "B", "Error"), 0, "return-მდეც კი finally ბლოკი სრულდება და ამატებს \"B\"-ს."));
        list.add(q("exc-11", "try / catch / finally", Difficulty.MEDIUM,
                "int v = 0;\ntry {\n    int[] a = {1, 2};\n    v = a[5];\n} catch (IndexOutOfBoundsException e) {\n    v = 77;\n} finally {\n    v += 1;\n}\nSystem.out.println(v);",
                List.of("0", "77", "78", "Error"), 2, "catch-ში v=77, finally-ში 77+1=78."));
        list.add(q("exc-12", "try / catch / finally", Difficulty.MEDIUM,
                "String out = \"\";\ntry {\n    throw new IllegalStateException();\n} catch (IllegalArgumentException | IllegalStateException e) {\n    out = \"MULTI\";\n}\nSystem.out.println(out);",
                List.of("MULTI", "", "Error", "null"), 0, "multi-catch ბლოკი იჭერს IllegalStateException-ს."));
        list.add(q("exc-13", "try / catch / finally", Difficulty.MEDIUM,
                "StringBuilder sb = new StringBuilder();\ntry {\n    sb.append(\"1\");\n} catch (Exception e) {\n    sb.append(\"2\");\n} finally {\n    sb.append(\"3\");\n}\nSystem.out.println(sb);",
                List.of("13", "123", "1", "3"), 0, "გამონაკლისი არ მომხდარა, catch გამოტოვებულია -> \"13\"."));
        list.add(q("exc-14", "try / catch / finally", Difficulty.MEDIUM,
                "String tag = \"none\";\ntry {\n    try {\n        throw new RuntimeException();\n    } finally {\n        tag = \"inner-finally\";\n    }\n} catch (RuntimeException e) {\n    // outer catch\n}\nSystem.out.println(tag);",
                List.of("inner-finally", "none", "Error", "null"), 0, "შიდა finally სრულდება გარე catch-ში გადასვლამდე."));

        list.add(q("exc-15", "try / catch / finally", Difficulty.HARD,
                "static int test() {\n    try {\n        return 10;\n    } finally {\n        return 20;\n    }\n}\nSystem.out.println(test());",
                List.of("20", "10", "0", "Compile Error"), 0, "finally ბლოკში არსებული return გადაფარავს try-ის return-ს -> 20."));
        list.add(q("exc-16", "try / catch / finally", Difficulty.HARD,
                "static int test() {\n    int x = 10;\n    try {\n        return x;\n    } finally {\n        x = 99;\n    }\n}\nSystem.out.println(test());",
                List.of("10", "99", "0", "Error"), 0, "return 10-ის მნიშვნელობა უკვე დაფიქსირდა სანამ finally x-ს შეცვლიდა."));
        list.add(q("exc-17", "try / catch / finally", Difficulty.HARD,
                "StringBuilder sb = new StringBuilder();\ntry {\n    throw new RuntimeException(\"E1\");\n} catch (RuntimeException e) {\n    sb.append(\"C\");\n    throw new RuntimeException(\"E2\");\n} finally {\n    sb.append(\"F\");\n}\n// რა იქნება sb finally-ის ბოლოს?",
                List.of("CF", "C", "F", "TCF"), 0, "catch ამატებს C-ს, ისვრის ახალ გამონაკლისს და finally ამატებს F-ს."));
        list.add(q("exc-18", "try / catch / finally", Difficulty.HARD,
                "try (var r = new java.io.StringReader(\"hi\")) {\n    System.out.println(r.read() > 0);\n}",
                List.of("true", "false", "Error", "null"), 0, "try-with-resources კითხულობს 'h'-ის ASCII კოდს (> 0) და ავტომატურად ხურავს რესურსს."));
        list.add(q("exc-19", "try / catch / finally", Difficulty.HARD,
                "String s = \"ok\";\ntry {\n    if (true) throw new Exception();\n    s = \"after\";\n} catch (Exception e) {\n    s = \"caught\";\n} finally {\n    s += \"!\";\n}\nSystem.out.println(s);",
                List.of("caught!", "after!", "ok!", "caught"), 0, "throw-ის შემდეგ s=\"after\" არ შესრულებულა, catch -> \"caught\", finally -> \"caught!\"."));
        list.add(q("exc-20", "try / catch / finally", Difficulty.HARD,
                "int count = 0;\nfor (int i = 0; i < 3; i++) {\n    try {\n        if (i == 1) continue;\n        count++;\n    } finally {\n        count += 10;\n    }\n}\nSystem.out.println(count);",
                List.of("32", "22", "12", "30"), 0, "3 იტერაციაზე finally 3-ჯერ სრულდება (+30) და count++ 2-ჯერ (+2) -> 32."));

        // 4) STRINGS (20 questions: 7 EASY, 7 MEDIUM, 6 HARD)
        list.add(q("stg-01", "Strings", Difficulty.EASY,
                "String s = \"Java\";\nSystem.out.println(s.length());",
                List.of("4", "3", "5", "0"), 0, "\"Java\" შედგება 4 სიმბოლოსგან."));
        list.add(q("stg-02", "Strings", Difficulty.EASY,
                "String s = \"Hello\";\nSystem.out.println(s.charAt(1));",
                List.of("e", "H", "l", "o"), 0, "ინდექსზე 1 დგას 'e'."));
        list.add(q("stg-03", "Strings", Difficulty.EASY,
                "String s = \"code quiz\";\nSystem.out.println(s.toUpperCase());",
                List.of("CODE QUIZ", "Code Quiz", "code quiz", "error"), 0, "toUpperCase() გადააქვს დიდ ასოებში."));
        list.add(q("stg-04", "Strings", Difficulty.EASY,
                "System.out.println(\"arena\".startsWith(\"ar\"));",
                List.of("true", "false", "0", "Error"), 0, "\"arena\" იწყება \"ar\"-ით -> true."));
        list.add(q("stg-05", "Strings", Difficulty.EASY,
                "System.out.println(\"test.java\".endsWith(\".java\"));",
                List.of("true", "false", "Error", "null"), 0, "სტრიქონი მთავრდება \".java\"-თი -> true."));
        list.add(q("stg-06", "Strings", Difficulty.EASY,
                "System.out.println(\"  hi  \".trim().length());",
                List.of("2", "4", "6", "0"), 0, "trim() შლის კიდის ცარიელ ადგილებს და რჩება \"hi\" (სიგრძე 2)."));
        list.add(q("stg-07", "Strings", Difficulty.EASY,
                "System.out.println(\"ha\".repeat(3));",
                List.of("hahaha", "ha3", "ha ha ha", "Error"), 0, "repeat(3) იმეორებს \"ha\"-ს 3-ჯერ -> \"hahaha\"."));

        list.add(q("stg-08", "Strings", Difficulty.MEDIUM,
                "String a = \"Java\";\nString b = new String(\"Java\");\nSystem.out.println((a == b) + \" \" + a.equals(b));",
                List.of("false true", "true true", "false false", "true false"), 0, "== ადარებს მითითებას (false), equals — მნიშვნელობას (true)."));
        list.add(q("stg-09", "Strings", Difficulty.MEDIUM,
                "System.out.println(\"Programming\".substring(3, 7));",
                List.of("gram", "rog", "prog", "ramm"), 0, "substring(3, 7) იღებს ინდექსებს 3, 4, 5, 6 -> \"gram\"."));
        list.add(q("stg-10", "Strings", Difficulty.MEDIUM,
                "System.out.println(\"a-b-c\".split(\"-\").length);",
                List.of("3", "2", "5", "1"), 0, "გაყოფისას მიიღება [\"a\", \"b\", \"c\"] -> სიგრძე 3."));
        list.add(q("stg-11", "Strings", Difficulty.MEDIUM,
                "System.out.println(\"banana\".indexOf('a'));",
                List.of("1", "3", "5", "0"), 0, "'a'-ს პირველი შემხვედრი ინდექსი არის 1."));
        list.add(q("stg-12", "Strings", Difficulty.MEDIUM,
                "System.out.println(\"banana\".lastIndexOf('a'));",
                List.of("5", "3", "1", "4"), 0, "'a'-ს ბოლო ინდექსი არის 5."));
        list.add(q("stg-13", "Strings", Difficulty.MEDIUM,
                "System.out.println(\"1_2_3\".replace('_', '.'));",
                List.of("1.2.3", "1_2_3", "123", "Error"), 0, "replace('_', '.') ცვლის ყველა '_' სიმბოლოს '.'-ით."));
        list.add(q("stg-14", "Strings", Difficulty.MEDIUM,
                "System.out.println(String.join(\"-\", \"A\", \"B\", \"C\"));",
                List.of("A-B-C", "ABC", "A B C", "Error"), 0, "String.join აერთიანებს გამყოფით \"-\"."));

        list.add(q("stg-15", "Strings", Difficulty.HARD,
                "String s1 = \"Hello\";\nString s2 = \"Hel\" + \"lo\";\nSystem.out.println(s1 == s2);",
                List.of("true", "false", "Error", "null"), 0, "კონსტანტების კონკატენაცია compile-time-ში ხდება და ორივე String Pool-ის ერთ ობიექტზე მიუთითებს."));
        list.add(q("stg-16", "Strings", Difficulty.HARD,
                "String prefix = \"Hel\";\nString s1 = \"Hello\";\nString s2 = prefix + \"lo\";\nSystem.out.println(s1 == s2);",
                List.of("false", "true", "Error", "null"), 0, "ცვლადით კონკატენაცია ქმნის ახალ String ობიექტს heap-ში -> false."));
        list.add(q("stg-17", "Strings", Difficulty.HARD,
                "String prefix = \"Hel\";\nString s1 = \"Hello\";\nString s2 = (prefix + \"lo\").intern();\nSystem.out.println(s1 == s2);",
                List.of("true", "false", "Error", "null"), 0, "intern() აბრუნებს String Pool-ში არსებულ მითითებას -> true."));
        list.add(q("stg-18", "Strings", Difficulty.HARD,
                "String s = \"\";\nSystem.out.println(s.isEmpty() + \" \" + \"   \".isBlank());",
                List.of("true true", "false true", "true false", "false false"), 0, "\"\" არის empty (true), ხოლო \"   \" არის blank (true)."));
        list.add(q("stg-19", "Strings", Difficulty.HARD,
                "var sb = new StringBuilder(\"abc\");\nsb.reverse().deleteCharAt(0);\nSystem.out.println(sb);",
                List.of("ba", "cb", "abc", "ab"), 0, "reverse() -> \"cba\", deleteCharAt(0) შლის 'c'-ს -> \"ba\"."));
        list.add(q("stg-20", "Strings", Difficulty.HARD,
                "System.out.println(\"\\u0041\" + 1);",
                List.of("A1", "66", "B", "Error"), 0, "\\u0041 არის 'A', ხოლო 'A' + 1 სტრიქონთან კონკატენაციით იძლევა \"A1\"-ს."));

        // 5) COLLECTIONS (20 questions: 7 EASY, 7 MEDIUM, 6 HARD)
        list.add(q("col-01", "Collections", Difficulty.EASY,
                "var list = new java.util.ArrayList<String>();\nlist.add(\"Java\");\nlist.add(\"FX\");\nSystem.out.println(list.size());",
                List.of("2", "1", "0", "3"), 0, "სიაში 2 ელემენტია."));
        list.add(q("col-02", "Collections", Difficulty.EASY,
                "var list = List.of(\"x\", \"y\", \"z\");\nSystem.out.println(list.get(1));",
                List.of("y", "x", "z", "Error"), 0, "ინდექსზე 1 მდებარე ელემენტია \"y\"."));
        list.add(q("col-03", "Collections", Difficulty.EASY,
                "var set = new java.util.HashSet<>(List.of(1, 2, 2, 3));\nSystem.out.println(set.size());",
                List.of("3", "4", "2", "1"), 0, "HashSet-ში დუბლიკატი 2 არ ინახება -> ზომა 3."));
        list.add(q("col-04", "Collections", Difficulty.EASY,
                "var map = new java.util.HashMap<String, Integer>();\nmap.put(\"A\", 10);\nSystem.out.println(map.get(\"A\"));",
                List.of("10", "null", "0", "Error"), 0, "\"A\" გასაღების მნიშვნელობაა 10."));
        list.add(q("col-05", "Collections", Difficulty.EASY,
                "var list = new java.util.ArrayList<>(List.of(5, 6, 7));\nlist.remove(0);\nSystem.out.println(list.get(0));",
                List.of("6", "5", "7", "Error"), 0, "0-ინდექსის (5) წაშლის შემდეგ პირველი ხდება 6."));
        list.add(q("col-06", "Collections", Difficulty.EASY,
                "System.out.println(List.of(10, 20, 30).contains(20));",
                List.of("true", "false", "1", "Error"), 0, "სია შეიცავს 20-ს -> true."));
        list.add(q("col-07", "Collections", Difficulty.EASY,
                "var stack = new java.util.ArrayDeque<Integer>();\nstack.push(1);\nstack.push(2);\nSystem.out.println(stack.pop());",
                List.of("2", "1", "null", "Error"), 0, "LIFO პრინციპით ბოლოს ჩასმული 2 ამოდის პირველი."));

        list.add(q("col-08", "Collections", Difficulty.MEDIUM,
                "var map = new java.util.HashMap<String, Integer>();\nmap.put(\"k\", 1);\nmap.put(\"k\", 2);\nSystem.out.println(map.size() + \" \" + map.get(\"k\"));",
                List.of("1 2", "2 2", "1 1", "2 1"), 0, "იგივე გასაღებზე put აახლებს მნიშვნელობას 2-ზე, ზომა რჩება 1."));
        list.add(q("col-09", "Collections", Difficulty.MEDIUM,
                "var map = new java.util.HashMap<String, Integer>();\nSystem.out.println(map.getOrDefault(\"missing\", 42));",
                List.of("42", "null", "0", "Error"), 0, "გასაღები არ არსებობს, ამიტომ ბრუნდება default მნიშვნელობა 42."));
        list.add(q("col-10", "Collections", Difficulty.MEDIUM,
                "var list = new java.util.ArrayList<>(List.of(3, 1, 2));\njava.util.Collections.sort(list);\nSystem.out.println(list);",
                List.of("[1, 2, 3]", "[3, 2, 1]", "[3, 1, 2]", "Error"), 0, "Collections.sort ალაგებს ზრდადობით -> [1, 2, 3]."));
        list.add(q("col-11", "Collections", Difficulty.MEDIUM,
                "var set = new java.util.TreeSet<>(List.of(9, 2, 5));\nSystem.out.println(set.first());",
                List.of("2", "9", "5", "Error"), 0, "TreeSet ინახავს ელემენტებს დალაგებულად; first() არის 2."));
        list.add(q("col-12", "Collections", Difficulty.MEDIUM,
                "var q = new java.util.ArrayDeque<String>();\nq.offer(\"first\");\nq.offer(\"second\");\nSystem.out.println(q.poll());",
                List.of("first", "second", "null", "Error"), 0, "FIFO რიგში poll() აბრუნებს პირველ ელემენტს \"first\"."));
        list.add(q("col-13", "Collections", Difficulty.MEDIUM,
                "var list = new java.util.ArrayList<>(List.of(\"a\", \"b\", \"c\"));\nlist.clear();\nSystem.out.println(list.isEmpty());",
                List.of("true", "false", "0", "Error"), 0, "clear()-ის შემდეგ სია ცარიელია -> true."));
        list.add(q("col-14", "Collections", Difficulty.MEDIUM,
                "var map = new java.util.HashMap<String, Integer>();\nmap.putIfAbsent(\"x\", 7);\nmap.putIfAbsent(\"x\", 8);\nSystem.out.println(map.get(\"x\"));",
                List.of("7", "8", "null", "Error"), 0, "putIfAbsent არ ცვლის უკვე არსებულ მნიშვნელობას (7)."));

        list.add(q("col-15", "Collections", Difficulty.HARD,
                "var list = List.of(1, 2, 3);\nboolean threw = false;\ntry {\n    list.add(4);\n} catch (UnsupportedOperationException e) {\n    threw = true;\n}\nSystem.out.println(threw);",
                List.of("true", "false", "Error", "null"), 0, "List.of(...) ქმნის unmodifiable სიას და add() ისვრის UnsupportedOperationException-ს."));
        list.add(q("col-16", "Collections", Difficulty.HARD,
                "var list = new java.util.ArrayList<>(List.of(\"a\", \"b\"));\nboolean caught = false;\ntry {\n    for (String s : list) {\n        list.add(\"c\");\n    }\n} catch (java.util.ConcurrentModificationException e) {\n    caught = true;\n}\nSystem.out.println(caught);",
                List.of("true", "false", "Error", "null"), 0, "for-each იტერაციისას სიის სტრუქტურული ცვლილება იწვევს ConcurrentModificationException-ს."));
        list.add(q("col-17", "Collections", Difficulty.HARD,
                "var s1 = java.util.Set.of(\"A\", \"B\");\nvar s2 = java.util.Set.of(\"B\", \"A\");\nSystem.out.println(s1.equals(s2));",
                List.of("true", "false", "Error", "null"), 0, "Set.equals ადარებს ელემენტთა სიმრავლეს რიგის მიუხედავად -> true."));
        list.add(q("col-18", "Collections", Difficulty.HARD,
                "var l1 = List.of(1, 2);\nvar l2 = List.of(2, 1);\nSystem.out.println(l1.equals(l2));",
                List.of("false", "true", "Error", "null"), 0, "List.equals ითვალისწინებს ელემენტების რიგს -> false."));
        list.add(q("col-19", "Collections", Difficulty.HARD,
                "var map = new java.util.HashMap<String, Integer>();\nmap.merge(\"hits\", 1, Integer::sum);\nmap.merge(\"hits\", 1, Integer::sum);\nSystem.out.println(map.get(\"hits\"));",
                List.of("2", "1", "null", "Error"), 0, "merge ორჯერ ჯამავს 1+1 -> 2."));
        list.add(q("col-20", "Collections", Difficulty.HARD,
                "var list = new java.util.ArrayList<>(List.of(10, 20, 30, 40));\nlist.removeIf(n -> n < 25);\nSystem.out.println(list);",
                List.of("[30, 40]", "[10, 20]", "[20, 30, 40]", "[]"), 0, "იშლება 10 და 20; რჩება [30, 40]."));

        // 6) CORE JAVA / TYPES & CONTROL FLOW (20 questions: 7 EASY, 7 MEDIUM, 6 HARD)
        list.add(q("cor-01", "Core Java", Difficulty.EASY,
                "int x = 5;\nx += 3;\nSystem.out.println(x);",
                List.of("8", "53", "3", "5"), 0, "5 + 3 = 8."));
        list.add(q("cor-02", "Core Java", Difficulty.EASY,
                "System.out.println(7 / 2);",
                List.of("3", "3.5", "4", "2"), 0, "ორი int-ის გაყოფა int შედეგს იძლევა -> 3."));
        list.add(q("cor-03", "Core Java", Difficulty.EASY,
                "System.out.println(7 % 2);",
                List.of("1", "0", "3", "2"), 0, "7-ის გაყოფისას 2-ზე ნაშთია 1."));
        list.add(q("cor-04", "Core Java", Difficulty.EASY,
                "boolean a = true, b = false;\nSystem.out.println(a && b);",
                List.of("false", "true", "0", "Error"), 0, "true && false არის false."));
        list.add(q("cor-05", "Core Java", Difficulty.EASY,
                "boolean a = true, b = false;\nSystem.out.println(a || b);",
                List.of("true", "false", "1", "Error"), 0, "true || false არის true."));
        list.add(q("cor-06", "Core Java", Difficulty.EASY,
                "int[] arr = {10, 20, 30};\nSystem.out.println(arr.length);",
                List.of("3", "2", "4", "0"), 0, "მასივის სიგრძეა 3."));
        list.add(q("cor-07", "Core Java", Difficulty.EASY,
                "int x = 2;\nString label = switch (x) {\n    case 1 -> \"One\";\n    case 2 -> \"Two\";\n    default -> \"Other\";\n};\nSystem.out.println(label);",
                List.of("Two", "One", "Other", "Error"), 0, "switch expression აბრუნებს \"Two\"-ს."));

        list.add(q("cor-08", "Core Java", Difficulty.MEDIUM,
                "int a = 5;\nint b = a++;\nSystem.out.println(b + \" \" + a);",
                List.of("5 6", "6 6", "5 5", "6 5"), 0, "postfix ++ ჯერ აბრუნებს ძველ მნიშვნელობას (5) და მერე ზრდის a-ს (6)."));
        list.add(q("cor-09", "Core Java", Difficulty.MEDIUM,
                "int a = 5;\nint b = ++a;\nSystem.out.println(b + \" \" + a);",
                List.of("6 6", "5 6", "6 5", "5 5"), 0, "prefix ++ ჯერ ზრდის a-ს (6) და მერე აბრუნებს 6-ს."));
        list.add(q("cor-10", "Core Java", Difficulty.MEDIUM,
                "int sum = 0;\nfor (int i = 1; i <= 5; i++) {\n    if (i == 3) continue;\n    sum += i;\n}\nSystem.out.println(sum);",
                List.of("12", "15", "10", "9"), 0, "1 + 2 + 4 + 5 = 12 (3 გამოტოვებულია)."));
        list.add(q("cor-11", "Core Java", Difficulty.MEDIUM,
                "int last = 0;\nfor (int i = 0; i < 10; i++) {\n    if (i == 4) break;\n    last = i;\n}\nSystem.out.println(last);",
                List.of("3", "4", "9", "0"), 0, "i == 4-ზე ციკლი წყდება; ბოლო შესრულებული იყო i = 3."));
        list.add(q("cor-12", "Core Java", Difficulty.MEDIUM,
                "Integer x = 100;\nInteger y = 100;\nSystem.out.println(x == y);",
                List.of("true", "false", "Error", "null"), 0, "Integer cache (-128..127) საზღვარში 100-ზე == არის true."));
        list.add(q("cor-13", "Core Java", Difficulty.MEDIUM,
                "Integer x = 200;\nInteger y = 200;\nSystem.out.println(x.equals(y));",
                List.of("true", "false", "Error", "null"), 0, "equals() ყოველთვის ადარებს მნიშვნელობებს -> true."));
        list.add(q("cor-14", "Core Java", Difficulty.MEDIUM,
                "int n = -5;\nString sign = n > 0 ? \"+\" : (n < 0 ? \"-\" : \"0\");\nSystem.out.println(sign);",
                List.of("-", "+", "0", "Error"), 0, "-5 < 0, ამიტომ ბრუნდება \"-\"."));

        list.add(q("cor-15", "Core Java", Difficulty.HARD,
                "byte b = (byte) 130;\nSystem.out.println(b);",
                List.of("-126", "130", "126", "-128"), 0, "signed byte დიაპაზონია -128..127; 130 wrap-დება -126-ზე."));
        list.add(q("cor-16", "Core Java", Difficulty.HARD,
                "System.out.println(1 + 2 + \"3\" + 4 + 5);",
                List.of("3345", "339", "12345", "645"), 0, "ჯერ 1+2=3, შემდეგ \"3\"-თან კონკატენაცია -> \"33\", შემდეგ \"4\" და \"5\" -> \"3345\"."));
        list.add(q("cor-17", "Core Java", Difficulty.HARD,
                "int x = 16;\nSystem.out.println(x >> 2);",
                List.of("4", "64", "8", "2"), 0, "16 >> 2 იგივეა რაც 16 / 4 -> 4."));
        list.add(q("cor-18", "Core Java", Difficulty.HARD,
                "int x = 1;\nSystem.out.println(x << 3);",
                List.of("8", "3", "4", "6"), 0, "1 << 3 იგივეა რაც 1 * 8 -> 8."));
        list.add(q("cor-19", "Core Java", Difficulty.HARD,
                "int count = 0;\nif (false && (++count > 0)) {}\nSystem.out.println(count);",
                List.of("0", "1", "true", "Error"), 0, "short-circuit &&-ის გამო ++count არ შესრულებულა -> 0."));
        list.add(q("cor-20", "Core Java", Difficulty.HARD,
                "int count = 0;\nif (true || (++count > 0)) {}\nSystem.out.println(count);",
                List.of("0", "1", "true", "Error"), 0, "short-circuit ||-ის გამო ++count არ შესრულებულა -> 0."));

        return list;
    }
}