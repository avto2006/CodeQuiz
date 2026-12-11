package com.quizarena.repository;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.quizarena.exception.QuizDataException;
import com.quizarena.model.Difficulty;
import com.quizarena.model.Question;
import com.quizarena.model.TopicFilter;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class QuestionRepository {
    public static final Path DATA_DIR = Paths.get("data");
    public static final Path QUESTIONS_FILE = DATA_DIR.resolve("questions.json");
    private static final Type QUESTION_LIST_TYPE = new TypeToken<List<Question>>() { }.getType();

    private final Gson gson;
    private final List<Question> questions;

    public QuestionRepository() throws QuizDataException {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.questions = new ArrayList<>();
        initialize();
    }

    private void initialize() throws QuizDataException {
        try {
            Files.createDirectories(DATA_DIR);
            if (!Files.exists(QUESTIONS_FILE) || Files.size(QUESTIONS_FILE) == 0) {
                questions.addAll(buildStarterQuestions());
                persistToDisk();
            } else {
                String json = Files.readString(QUESTIONS_FILE, StandardCharsets.UTF_8);
                List<Question> loaded = gson.fromJson(json, QUESTION_LIST_TYPE);
                if (loaded == null || loaded.isEmpty()) {
                    questions.addAll(buildStarterQuestions());
                    persistToDisk();
                } else {
                    questions.addAll(loaded);
                }
            }
        } catch (IOException e) {
            throw new QuizDataException("კითხვების ბაზის (`data/questions.json`) ინიციალიზაცია ვერ მოხერხდა.", e);
        }
    }

    public synchronized List<Question> getAllQuestions() {
        return Collections.unmodifiableList(new ArrayList<>(questions));
    }

    public synchronized Set<String> getExistingNormalizedCodeKeys() {
        return questions.stream()
                .map(Question::normalizedCodeKey)
                .filter(key -> !key.isBlank())
                .collect(Collectors.toSet());
    }

    public synchronized void addQuestions(List<Question> newQuestions) throws QuizDataException {
        if (newQuestions == null || newQuestions.isEmpty()) {
            return;
        }
        Set<String> existingKeys = getExistingNormalizedCodeKeys();
        boolean addedAny = false;
        for (Question q : newQuestions) {
            if (q == null) {
                continue;
            }
            if (q.getId() == null || q.getId().isBlank()) {
                q.setId("q-" + UUID.randomUUID().toString().substring(0, 8));
            }
            String key = q.normalizedCodeKey();
            if (!key.isBlank() && existingKeys.add(key)) {
                questions.add(q);
                addedAny = true;
            }
        }
        if (addedAny) {
            persistToDisk();
        }
    }

    public synchronized List<Question> selectMatchQuestions(Difficulty difficulty, int count) throws QuizDataException {
        return selectMatchQuestions(difficulty, TopicFilter.ALL, count);
    }

    public synchronized List<Question> selectMatchQuestions(
            Difficulty difficulty,
            TopicFilter topicFilter,
            int count
    ) throws QuizDataException {
        Objects.requireNonNull(difficulty, "სირთულის დონე აუცილებელია.");
        TopicFilter filter = topicFilter == null ? TopicFilter.ALL : topicFilter;

        if (questions.isEmpty()) {
            throw new QuizDataException("კითხვების ბაზა ცარიელია.");
        }

        List<Question> topicMatchingDiff = questions.stream()
                .filter(q -> filter.matchesCategory(q.getCategory()) && q.getDifficulty() == difficulty)
                .collect(Collectors.toCollection(ArrayList::new));

        List<Question> topicOtherDiff = questions.stream()
                .filter(q -> filter.matchesCategory(q.getCategory()) && q.getDifficulty() != difficulty)
                .collect(Collectors.toCollection(ArrayList::new));

        List<Question> generalDiff = questions.stream()
                .filter(q -> !filter.matchesCategory(q.getCategory()) && q.getDifficulty() == difficulty)
                .collect(Collectors.toCollection(ArrayList::new));

        List<Question> generalRest = questions.stream()
                .filter(q -> !filter.matchesCategory(q.getCategory()) && q.getDifficulty() != difficulty)
                .collect(Collectors.toCollection(ArrayList::new));

        Collections.shuffle(topicMatchingDiff);
        Collections.shuffle(topicOtherDiff);
        Collections.shuffle(generalDiff);
        Collections.shuffle(generalRest);

        List<Question> pool = new ArrayList<>();
        pool.addAll(topicMatchingDiff);
        pool.addAll(topicOtherDiff);
        pool.addAll(generalDiff);
        pool.addAll(generalRest);

        return pool.stream()
                .limit(Math.min(count, pool.size()))
                .collect(Collectors.toList());
    }

    private void persistToDisk() throws QuizDataException {
        try {
            Files.createDirectories(DATA_DIR);
            String json = gson.toJson(questions, QUESTION_LIST_TYPE);
            Files.writeString(QUESTIONS_FILE, json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new QuizDataException("კითხვების შენახვა `data/questions.json` ფაილში ვერ მოხერხდა.", e);
        }
    }

    private List<Question> buildStarterQuestions() {
        List<Question> bank = new ArrayList<>();

        // --- 6 EASY QUESTIONS ---
        bank.add(new Question(
                "q-easy-1",
                "String & String Pool",
                Difficulty.EASY,
                """
                public class Main {
                    public static void main(String[] args) {
                        String a = "Java";
                        String b = "Java";
                        String c = new String("Java");
                        System.out.println((a == b) + " " + (a == c));
                    }
                }
                """,
                List.of("true false", "true true", "false false", "false true"),
                0,
                "სტრიქონის ლიტერალები \"Java\" ინახება String Pool-ში, ამიტომ a == b არის true. ხოლო new String(\"Java\") ქმნის ახალ ობიექტს Heap-ში, რის გამოც a == c არის false."
        ));

        bank.add(new Question(
                "q-easy-2",
                "Increment & Precedence",
                Difficulty.EASY,
                """
                public class Main {
                    public static void main(String[] args) {
                        int i = 5;
                        int res = i++ + ++i;
                        System.out.println(res + ":" + i);
                    }
                }
                """,
                List.of("12:7", "11:7", "12:6", "10:7"),
                0,
                "პირველი i++ აბრუნებს 5-ს და i ხდება 6. შემდეგ ++i ზრდის i-ს 7-მდე და აბრუნებს 7-ს. ჯამი 5 + 7 = 12, ხოლო i-ს საბოლოო მნიშვნელობა არის 7."
        ));

        bank.add(new Question(
                "q-easy-3",
                "OOP & Overriding",
                Difficulty.EASY,
                """
                class Animal {
                    String sound() { return "sound"; }
                }
                class Dog extends Animal {
                    @Override
                    String sound() { return "bark"; }
                }
                public class Main {
                    public static void main(String[] args) {
                        Animal pet = new Dog();
                        System.out.println(pet.sound());
                    }
                }
                """,
                List.of("bark", "sound", "კომპილაციის შეცდომა", "null"),
                0,
                "არა-სტატიკური მეთოდების გამოძახება Java-ში დინამიკური პოლიმორფიზმით ხდება (runtime type არის Dog), ამიტომ იბეჭდება \"bark\"."
        ));

        bank.add(new Question(
                "q-easy-4",
                "try-catch-finally",
                Difficulty.EASY,
                """
                public class Main {
                    public static int test() {
                        try {
                            return 10;
                        } finally {
                            return 20;
                        }
                    }
                    public static void main(String[] args) {
                        System.out.println(test());
                    }
                }
                """,
                List.of("20", "10", "0", "კომპილაციის შეცდომა"),
                0,
                "finally ბლოკი თითქმის ყოველთვის სრულდება try-დან გამოსვლამდე; finally-ში მოთავსებული return გადაფარავს try ბლოკის მნიშვნელობას და დაბრუნდება 20."
        ));

        bank.add(new Question(
                "q-easy-5",
                "Collections (Set)",
                Difficulty.EASY,
                """
                import java.util.*;
                public class Main {
                    public static void main(String[] args) {
                        Set<Integer> nums = new HashSet<>();
                        nums.add(1);
                        nums.add(1);
                        nums.add(2);
                        System.out.println(nums.size());
                    }
                }
                """,
                List.of("2", "3", "1", "0"),
                0,
                "HashSet არ ინახავს დუბლიკატ ელემენტებს (`equals` და `hashCode` კონტრაქტის მიხედვით), ამიტომ ორი `1`-ის დამატების შემდეგ სიმრავლეში მხოლოდ 2 ელემენტია."
        ));

        bank.add(new Question(
                "q-easy-6",
                "Stream API",
                Difficulty.EASY,
                """
                import java.util.List;
                public class Main {
                    public static void main(String[] args) {
                        int sum = List.of(1, 2, 3, 4)
                                .stream()
                                .filter(n -> n % 2 == 0)
                                .mapToInt(n -> n * 10)
                                .sum();
                        System.out.println(sum);
                    }
                }
                """,
                List.of("60", "100", "20", "40"),
                0,
                "ლუწი რიცხვებია 2 და 4; 10-ზე გამრავლების შემდეგ ვიღებთ 20-ს და 40-ს, რომელთა ჯამიც არის 60."
        ));

        // --- 6 MEDIUM QUESTIONS ---
        bank.add(new Question(
                "q-med-1",
                "String & String Pool",
                Difficulty.MEDIUM,
                """
                public class Main {
                    public static void main(String[] args) {
                        String s1 = "JVM";
                        String s2 = "J" + "VM";
                        String part = "VM";
                        String s3 = "J" + part;
                        System.out.println((s1 == s2) + " " + (s1 == s3));
                    }
                }
                """,
                List.of("true false", "true true", "false true", "false false"),
                0,
                "ორი კონსტანტური სტრიქონის კონკატენაცია (\"J\" + \"VM\") კომპილაციისას ოპტიმიზდება Pool-ის ლიტერალად (true), ხოლო ცვლად `part`-თან კონკატენაცია ქმნის ახალ String ობიექტს (false)."
        ));

        bank.add(new Question(
                "q-med-2",
                "Increment & Precedence",
                Difficulty.MEDIUM,
                """
                public class Main {
                    public static void main(String[] args) {
                        int x = 3;
                        int y = x++ * 2 + ++x;
                        System.out.println(y);
                    }
                }
                """,
                List.of("11", "10", "12", "9"),
                0,
                "x++ აბრუნებს 3-ს და x ხდება 4; 3 * 2 = 6. შემდეგ ++x ზრდის x-ს 5-მდე და აბრუნებს 5-ს. 6 + 5 = 11."
        ));

        bank.add(new Question(
                "q-med-3",
                "OOP & Overriding",
                Difficulty.MEDIUM,
                """
                class Base {
                    static String who() { return "Base"; }
                }
                class Sub extends Base {
                    static String who() { return "Sub"; }
                }
                public class Main {
                    public static void main(String[] args) {
                        Base ref = new Sub();
                        System.out.println(ref.who());
                    }
                }
                """,
                List.of("Base", "Sub", "კომპილაციის შეცდომა", "null"),
                0,
                "სტატიკური მეთოდები არ ექვემდებარება overriding-ს — ხდება method hiding ცვლადის გამოცხადებული ტიპის (`Base`) მიხედვით, ამიტომ იბეჭდება \"Base\"."
        ));

        bank.add(new Question(
                "q-med-4",
                "try-catch-finally",
                Difficulty.MEDIUM,
                """
                public class Main {
                    public static void main(String[] args) {
                        StringBuilder sb = new StringBuilder("A");
                        try {
                            sb.append("B");
                            throw new RuntimeException();
                        } catch (RuntimeException e) {
                            sb.append("C");
                        } finally {
                            sb.append("D");
                        }
                        System.out.println(sb.toString());
                    }
                }
                """,
                List.of("ABCD", "ABD", "ACBD", "AB"),
                0,
                "try ამატებს \"B\"-ს, ისვრის გამონაკლისს, catch იჭერს და ამატებს \"C\"-ს, ხოლო finally ყოველთვის სრულდება და ამატებს \"D\"-ს — შედეგია \"ABCD\"."
        ));

        bank.add(new Question(
                "q-med-5",
                "Collections & Fail-Fast",
                Difficulty.MEDIUM,
                """
                import java.util.*;
                public class Main {
                    public static void main(String[] args) {
                        List<String> list = new ArrayList<>(List.of("A", "B", "C"));
                        try {
                            for (String item : list) {
                                if ("B".equals(item)) {
                                    list.remove(item);
                                }
                            }
                            System.out.println("OK");
                        } catch (ConcurrentModificationException e) {
                            System.out.println("CME");
                        }
                    }
                }
                """,
                List.of("CME", "OK", "AC", "IndexOutOfBoundsException"),
                0,
                "for-each ციკლი იყენებს ArrayList-ის fail-fast იტერატორს; ციკლის მიმდინარეობისას `list.remove(...)`-ის პირდაპირ გამოძახება ცვლის `modCount`-ს და ისვრის `ConcurrentModificationException`-ს."
        ));

        bank.add(new Question(
                "q-med-6",
                "Stream API",
                Difficulty.MEDIUM,
                """
                import java.util.List;
                public class Main {
                    public static void main(String[] args) {
                        long count = List.of("java", "stream", "api")
                                .stream()
                                .peek(s -> {})
                                .map(String::toUpperCase)
                                .filter(s -> s.length() > 3)
                                .count();
                        System.out.println(count);
                    }
                }
                """,
                List.of("2", "3", "1", "0"),
                0,
                "\"JAVA\" (4 სიმბოლო) და \"STREAM\" (6 სიმბოლო) აკმაყოფილებენ `length() > 3` პირობას, ხოლო \"API\" (3 სიმბოლო) იფილტრება — პასუხია 2."
        ));

        // --- 6 HARD QUESTIONS ---
        bank.add(new Question(
                "q-hard-1",
                "String & Interning",
                Difficulty.HARD,
                """
                public class Main {
                    public static void main(String[] args) {
                        String s1 = new StringBuilder("he").append("llo").toString();
                        String s2 = s1.intern();
                        String s3 = "hello";
                        System.out.println((s1 == s3) + " " + (s2 == s3));
                    }
                }
                """,
                List.of("false true", "true true", "false false", "true false"),
                0,
                "`s1` არის Heap-ში შექმნილი ახალი ობიექტი (`s1 == s3` არის false). `s1.intern()` აბრუნებს String Pool-ში არსებულ მითითებას, რომელიც ემთხვევა ლიტერალ `\"hello\"`-ს (`s2 == s3` არის true)."
        ));

        bank.add(new Question(
                "q-hard-2",
                "Operator Precedence & Bitwise",
                Difficulty.HARD,
                """
                public class Main {
                    public static void main(String[] args) {
                        int a = 1;
                        int b = 2;
                        boolean r = (++a > 1) || (++b > 2);
                        System.out.println(r + ":" + a + ":" + b);
                    }
                }
                """,
                List.of("true:2:2", "true:2:3", "false:2:2", "true:1:2"),
                0,
                "ლოგიკური `||` არის short-circuit ოპერატორი: რადგან `++a > 1` (`2 > 1`) უკვე `true`-ა, მარჯვენა ოპერანდი `++b > 2` საერთოდ არ სრულდება და `b` რჩება 2."
        ));

        bank.add(new Question(
                "q-hard-3",
                "OOP & Constructor Order",
                Difficulty.HARD,
                """
                class Parent {
                    Parent() { greet(); }
                    void greet() { System.out.print("P-"); }
                }
                class Child extends Parent {
                    private String tag = "C";
                    Child() { super(); }
                    @Override
                    void greet() { System.out.print(tag + "-"); }
                }
                public class Main {
                    public static void main(String[] args) {
                        new Child();
                    }
                }
                """,
                List.of("null-", "C-", "P-", "null-C-"),
                0,
                "`Parent`-ის კონსტრუქტორის მუშაობისას `Child`-ის ველის ინიციალიზაცია (`tag = \"C\"`) ჯერ არ მომხდარა. გამოძახებული გადაფარული `greet()` ხედავს `tag == null`-ს და ბეჭდავს `\"null-\"`."
        ));

        bank.add(new Question(
                "q-hard-4",
                "try-catch-finally",
                Difficulty.HARD,
                """
                public class Main {
                    static int x = 1;
                    static int calc() {
                        try {
                            return x;
                        } finally {
                            x = 99;
                        }
                    }
                    public static void main(String[] args) {
                        System.out.println(calc() + ":" + x);
                    }
                }
                """,
                List.of("1:99", "99:99", "1:1", "99:1"),
                0,
                "`return x` აფიქსირებს დასაბრუნებელ პრიმიტიულ მნიშვნელობას (`1`) `finally`-მდე; შემდეგ `finally` სტატიკურ `x`-ს ხდის `99`-ს, მაგრამ `calc()` მაინც აბრუნებს `1`-ს."
        ));

        bank.add(new Question(
                "q-hard-5",
                "Collections (Map & Hash)",
                Difficulty.HARD,
                """
                import java.util.*;
                public class Main {
                    record Key(int id) {}
                    public static void main(String[] args) {
                        Map<Key, String> map = new HashMap<>();
                        Key k1 = new Key(7);
                        map.put(k1, "Val");
                        System.out.println(map.get(new Key(7)));
                    }
                }
                """,
                List.of("Val", "null", "კომპილაციის შეცდომა", "NoSuchElementException"),
                0,
                "Java 16+ `record Key(int id)` ავტომატურად გენერირებს `equals` და `hashCode` მეთოდებს ყველა კომპონენტის (`id`) მიხედვით, ამიტომ ახალი `new Key(7)` წარმატებით პოულობს ჩანაწერს."
        ));

        bank.add(new Question(
                "q-hard-6",
                "Stream API (Lazy Evaluation)",
                Difficulty.HARD,
                """
                import java.util.List;
                import java.util.concurrent.atomic.AtomicInteger;
                public class Main {
                    public static void main(String[] args) {
                        AtomicInteger ops = new AtomicInteger(0);
                        var stream = List.of(10, 20, 30)
                                .stream()
                                .map(n -> {
                                    ops.incrementAndGet();
                                    return n / 2;
                                });
                        System.out.println(ops.get());
                    }
                }
                """,
                List.of("0", "3", "60", "1"),
                0,
                "Stream-ის შუალედური ოპერაციები (`map`) lazy-ა და არ შესრულდება ტერმინალური ოპერაციის (მაგ., `collect`, `forEach`, `count`) გარეშე — `ops.get()` რჩება 0."
        ));

        return bank;
    }
}