# Code Quiz Arena

**Code Quiz Arena** არის Java-ზე შექმნილი დესკტოპ ქვიზ-აპლიკაცია, რომელიც აერთიანებს ინტერაქტიულ კითხვებს, თამაშის მექანიკებსა და ხელოვნურ ინტელექტს.

### ძირითადი ფუნქციები

- **18 ჩაშენებული Java კითხვა** — Easy, Medium და Hard სირთულის დონეებით.
- **Game Engine** — თამაშის მდგომარეობის მართვა სასრული ავტომატის (Finite State Machine) პრინციპით.
- **20-წამიანი რაუნდები** — დროის შეზღუდვით.
- **50/50 დახმარება** — ორი არასწორი პასუხის გამორიცხვა.
- **Streak Multipliers** — ზედიზედ სწორი პასუხებისთვის დამატებითი ქულები.
- **AI Leaderboard** — ხუთი კალიბრირებული ბოტი და რეიტინგების სისტემა.
- **Gemini 2.5 Flash** — ქართული კითხვების გენერირება, JSON ფორმატირება და სამსაფეხურიანი ვალიდაცია.
- **Cosmic Dark UI** — JavaFX-ზე შექმნილი თანამედროვე Glassmorphism დიზაინი.

### ტექნოლოგიები

- Java 17+
- JavaFX 21
- Maven
- Gson 2.11
- Gemini 2.5 Flash API

### გაშვება

**1. წინაპირობები**

დარწმუნდით, რომ დაინსტალირებული გაქვთ:
- JDK 17 ან უფრო ახალი ვერსია
- Maven 3.8+
- აქტიური ინტერნეტკავშირი

**2. Gemini API Key-ის კონფიგურაცია**

Linux / macOS:

```bash
export GEMINI_API_KEY="YOUR_GEMINI_API_KEY"
```

**3. პროექტის გაშვება**

```bash
cd code-quiz-arena
mvn clean javafx:run
```

---

**Code Quiz Arena** — Test your Java knowledge, challenge AI bots, and climb the leaderboard!
