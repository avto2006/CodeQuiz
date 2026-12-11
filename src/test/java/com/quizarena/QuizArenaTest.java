package com.quizarena;

import com.quizarena.model.Difficulty;
import com.quizarena.model.Question;
import com.quizarena.repository.QuestionRepository;
import com.quizarena.service.GameEngine;
import com.quizarena.service.LeaderboardService;
import com.quizarena.service.QuestionValidator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class QuizArenaTest {

    @Test
    public void testQuestionRepositoryDefault18() {
        QuestionRepository repo = new QuestionRepository();
        List<Question> all = repo.getAllQuestions();
        assertTrue(all.size() >= 18, "Repository should have at least 18 built-in questions");

        List<Question> easy = repo.getQuestionsByDifficulty(Difficulty.EASY, 3);
        assertEquals(3, easy.size());
        assertEquals(Difficulty.EASY, easy.get(0).getDifficulty());
    }

    @Test
    public void testQuestionValidator() {
        Question valid = new Question("test", "What?", "code", List.of("A", "B", "C", "D"), 0, Difficulty.EASY, "Exp");
        assertTrue(QuestionValidator.validate(valid));

        Question invalid = new Question("test", "", "code", List.of("A", "B", "C", "A"), 0, Difficulty.EASY, "Exp");
        assertFalse(QuestionValidator.validate(invalid)); // Duplicate options and blank text
    }

    @Test
    public void testGameEngine() {
        QuestionRepository repo = new QuestionRepository();
        List<Question> questions = repo.getQuestionsByDifficulty(Difficulty.MEDIUM, 3);

        GameEngine engine = new GameEngine();
        engine.startNewGame("Tester", Difficulty.MEDIUM, questions);

        assertNotNull(engine.getCurrentQuestion());
        assertEquals(0, engine.getScore());

        Question q = engine.getCurrentQuestion();
        boolean correct = engine.answerCurrentQuestion(q.getCorrectAnswerIndex(), 15);
        assertTrue(correct);
        assertTrue(engine.getScore() > 0);

        List<Integer> lifeline = engine.use5050Lifeline();
        assertNotNull(lifeline);
        assertEquals(2, lifeline.size());
        assertTrue(lifeline.contains(q.getCorrectAnswerIndex()));
    }

    @Test
    public void testLeaderboardService() {
        LeaderboardService service = new LeaderboardService();
        var top15 = service.getTop15();
        assertFalse(top15.isEmpty(), "Leaderboard should contain AI bots by default");
    }
}
