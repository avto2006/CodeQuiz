package com.quizarena.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.quizarena.exception.AiGenerationException;
import com.quizarena.exception.QuizDataException;
import com.quizarena.model.Difficulty;
import com.quizarena.model.Question;
import javafx.concurrent.Task;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class AiQuestionGenerator {
    public static final String PLACEHOLDER_API_KEY = "YOUR_GEMINI_API_KEY";
    private static final List<String> MODEL_CANDIDATES = List.of(
            "gemini-2.5-flash",
            "gemini-3.5-flash-lite",
            "gemini-3.8-flash"
    );
    private static final String GEMINI_ENDPOINT_TEMPLATE =
            "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";

    private final HttpClient httpClient;
    private final QuestionValidator validator;
    private final String apiKey;

    public AiQuestionGenerator() {
        this(resolveApiKey(), new QuestionValidator());
    }

    public AiQuestionGenerator(String apiKey, QuestionValidator validator) {
        this.apiKey = apiKey;
        this.validator = validator;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(20))
                .build();
    }

    private static String resolveApiKey() {
        String envKey = System.getenv("GEMINI_API_KEY");
        if (envKey != null && !envKey.isBlank()) {
            return envKey.trim();
        }
        String propKey = System.getProperty("gemini.api.key");
        if (propKey != null && !propKey.isBlank()) {
            return propKey.trim();
        }
        return PLACEHOLDER_API_KEY;
    }

    public Task<List<Question>> createGenerationTask(
            Difficulty difficulty,
            String topicFocus,
            Set<String> existingNormalizedCodeKeys
    ) {
        return new Task<>() {
            @Override
            protected List<Question> call() throws Exception {
                return generateFiveQuestions(difficulty, topicFocus, existingNormalizedCodeKeys);
            }
        };
    }

    public List<Question> generateFiveQuestions(
            Difficulty difficulty,
            String topicFocus,
            Set<String> existingNormalizedCodeKeys
    ) throws QuizDataException {
        if (apiKey == null || apiKey.isBlank() || PLACEHOLDER_API_KEY.equals(apiKey.trim())) {
            throw new QuizDataException(
                    "Gemini API გასაღები არ არის კონფიგურირებული (`YOUR_GEMINI_API_KEY`). მიუთითეთ `GEMINI_API_KEY` გარემოს ცვლადი და სცადეთ თავიდან."
            );
        }

        String sanitizedTopic = (topicFocus == null || topicFocus.isBlank())
                ? "Java 17 Core, OOP, Collections, Streams, Exceptions, String Pool"
                : topicFocus.trim();

        String requestBodyJson = buildRequestPayload(difficulty, sanitizedTopic);
        String cleanKey = apiKey.trim();

        HttpResponse<String> response = null;
        int lastStatusCode = -1;
        String lastErrorBody = "";

        for (String model : MODEL_CANDIDATES) {
            String url = String.format(GEMINI_ENDPOINT_TEMPLATE, model);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(20))
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .header("x-goog-api-key", cleanKey)
                    .POST(HttpRequest.BodyPublishers.ofString(requestBodyJson, StandardCharsets.UTF_8))
                    .build();

            try {
                HttpResponse<String> candidateResponse =
                        httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                lastStatusCode = candidateResponse.statusCode();
                lastErrorBody = candidateResponse.body() != null ? candidateResponse.body() : "";

                if (lastStatusCode >= 200 && lastStatusCode < 300) {
                    response = candidateResponse;
                    break;
                }

                if (lastStatusCode != 404 && lastStatusCode != 503) {
                    break;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new AiGenerationException("AI მოთხოვნა შეწყდა.", e);
            } catch (Exception e) {
                throw new QuizDataException(
                        "Gemini API-სთან კავშირი ვერ დამყარდა (შესაძლოა არ გაქვთ ინტერნეტი ან ამოიწურა 20-წამიანი ვადა).",
                        e
                );
            }
        }

        if (response == null) {
            String detail = extractApiErrorMessage(lastErrorBody);
            throw new AiGenerationException(
                    "Gemini API-მ დააბრუნა შეცდომა (HTTP " + lastStatusCode + ")" +
                            (detail.isBlank() ? "." : ": " + detail)
            );
        }

        List<Question> parsed = parseQuestionsFromResponse(response.body(), difficulty);
        List<Question> validQuestions = validator.filterValidQuestions(parsed, existingNormalizedCodeKeys);

        if (validQuestions.isEmpty()) {
            throw new AiGenerationException(
                    "AI-ის მიერ დაგენერირებულმა კითხვებმა ვერ გაიარა პროგრამული ვალიდაცია ან დუბლიკატები აღმოჩნდა."
            );
        }

        return validQuestions;
    }

    private String extractApiErrorMessage(String body) {
        if (body == null || body.isBlank()) {
            return "";
        }
        try {
            JsonObject obj = JsonParser.parseString(body).getAsJsonObject();
            if (obj.has("error") && obj.get("error").isJsonObject()) {
                JsonObject err = obj.getAsJsonObject("error");
                if (err.has("message") && err.get("message").isJsonPrimitive()) {
                    return err.get("message").getAsString();
                }
            }
        } catch (Exception ignored) {
        }
        return "";
    }

    private String buildRequestPayload(Difficulty difficulty, String topicFocus) {
        String prompt = """
                შექმენი ზუსტად 5 Java პროგრამირების მრავალვარიანტიანი ქვიზ-კითხვა სირთულის დონისთვის: %s (%s).
                თემატიკური ფოკუსი: %s.

                Write all explanations and text options in natural, grammatically flawless Georgian (ქართული ენა). Avoid machine-translated phrasing, typos, or unnatural syntax. Keep Java terms clear and accurate. Guarantee that codeSnippet compiles cleanly in Java 17 and correctIndex matches the exact output.

                მოთხოვნები:
                - თითოეულ კითხვას უნდა ჰქონდეს ზუსტად 4 განსხვავებული პასუხის ვარიანტი (`options`).
                - `correctIndex` უნდა იყოს 0-დან 3-მდე მთელი რიცხვი.
                - `codeSnippet` უნდა იყოს სრული, კომპილირებადი Java 17 კოდის ფრაგმენტი (მინიმუმ 15 სიმბოლო).
                - `explanation` უნდა ხსნიდეს სწორ პასუხს ბუნებრივ, გამართულ ქართულად (მინიმუმ 15 სიმბოლო).
                """.formatted(difficulty.name(), difficulty.getGeorgianLabel(), topicFocus);

        JsonObject root = new JsonObject();

        JsonArray contents = new JsonArray();
        JsonObject contentObj = new JsonObject();
        JsonArray parts = new JsonArray();
        JsonObject textPart = new JsonObject();
        textPart.addProperty("text", prompt);
        parts.add(textPart);
        contentObj.add("parts", parts);
        contents.add(contentObj);
        root.add("contents", contents);

        JsonObject generationConfig = new JsonObject();
        generationConfig.addProperty("responseMimeType", "application/json");
        generationConfig.add("responseSchema", buildResponseSchema());
        root.add("generationConfig", generationConfig);

        return root.toString();
    }

    private JsonObject buildResponseSchema() {
        JsonObject itemProperties = new JsonObject();
        itemProperties.add("category", primitiveSchema("STRING"));
        itemProperties.add("codeSnippet", primitiveSchema("STRING"));

        JsonObject optionsSchema = new JsonObject();
        optionsSchema.addProperty("type", "ARRAY");
        optionsSchema.add("items", primitiveSchema("STRING"));
        optionsSchema.addProperty("minItems", 4);
        optionsSchema.addProperty("maxItems", 4);
        itemProperties.add("options", optionsSchema);

        JsonObject correctIndexSchema = new JsonObject();
        correctIndexSchema.addProperty("type", "INTEGER");
        correctIndexSchema.addProperty("minimum", 0);
        correctIndexSchema.addProperty("maximum", 3);
        itemProperties.add("correctIndex", correctIndexSchema);

        itemProperties.add("explanation", primitiveSchema("STRING"));
        itemProperties.add("difficulty", primitiveSchema("STRING"));

        JsonArray requiredFields = new JsonArray();
        requiredFields.add("category");
        requiredFields.add("codeSnippet");
        requiredFields.add("options");
        requiredFields.add("correctIndex");
        requiredFields.add("explanation");
        requiredFields.add("difficulty");

        JsonObject itemSchema = new JsonObject();
        itemSchema.addProperty("type", "OBJECT");
        itemSchema.add("properties", itemProperties);
        itemSchema.add("required", requiredFields);

        JsonObject rootArraySchema = new JsonObject();
        rootArraySchema.addProperty("type", "ARRAY");
        rootArraySchema.add("items", itemSchema);
        rootArraySchema.addProperty("minItems", 5);
        rootArraySchema.addProperty("maxItems", 5);

        return rootArraySchema;
    }

    private JsonObject primitiveSchema(String type) {
        JsonObject obj = new JsonObject();
        obj.addProperty("type", type);
        return obj;
    }

    private List<Question> parseQuestionsFromResponse(String responseBody, Difficulty fallbackDifficulty) throws AiGenerationException {
        try {
            JsonObject responseJson = JsonParser.parseString(responseBody).getAsJsonObject();
            JsonArray candidates = responseJson.getAsJsonArray("candidates");
            if (candidates == null || candidates.isEmpty()) {
                throw new AiGenerationException("Gemini პასუხში `candidates` მასივი ცარიელია.");
            }

            JsonObject firstCandidate = candidates.get(0).getAsJsonObject();
            JsonObject content = firstCandidate.getAsJsonObject("content");
            JsonArray parts = content.getAsJsonArray("parts");
            if (parts == null || parts.isEmpty()) {
                throw new AiGenerationException("Gemini პასუხში `parts` მასივი ცარიელია.");
            }

            String rawJsonText = parts.get(0).getAsJsonObject().get("text").getAsString();
            JsonArray itemsArray = JsonParser.parseString(rawJsonText).getAsJsonArray();

            List<Question> result = new ArrayList<>();
            for (JsonElement element : itemsArray) {
                if (!element.isJsonObject()) {
                    continue;
                }
                JsonObject obj = element.getAsJsonObject();

                String category = getOptionalString(obj, "category", "Java Core");
                String codeSnippet = getOptionalString(obj, "codeSnippet", "");
                int correctIndex = obj.has("correctIndex") && obj.get("correctIndex").isJsonPrimitive()
                        ? obj.get("correctIndex").getAsInt()
                        : -1;
                String explanation = getOptionalString(obj, "explanation", "");
                Difficulty parsedDifficulty = obj.has("difficulty")
                        ? Difficulty.fromString(getOptionalString(obj, "difficulty", fallbackDifficulty.name()))
                        : fallbackDifficulty;

                List<String> options = new ArrayList<>();
                if (obj.has("options") && obj.get("options").isJsonArray()) {
                    for (JsonElement optElem : obj.getAsJsonArray("options")) {
                        if (optElem.isJsonPrimitive()) {
                            options.add(optElem.getAsString());
                        }
                    }
                }

                Question q = new Question(
                        "ai-" + UUID.randomUUID().toString().substring(0, 8),
                        category,
                        parsedDifficulty,
                        codeSnippet,
                        options,
                        correctIndex,
                        explanation
                );
                result.add(q);
            }
            return result;
        } catch (AiGenerationException e) {
            throw e;
        } catch (Exception e) {
            throw new AiGenerationException("AI JSON პასუხის დამუშავება ვერ მოხერხდა.", e);
        }
    }

    private String getOptionalString(JsonObject obj, String field, String defaultValue) {
        if (obj.has(field) && obj.get(field).isJsonPrimitive()) {
            return obj.get(field).getAsString();
        }
        return defaultValue;
    }
}