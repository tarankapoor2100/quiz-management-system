package com.example.quiz.controller;

import com.example.quiz.model.Question;
import com.example.quiz.model.Quiz;
import com.example.quiz.repository.QuizRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
public class PublicController {

    private final QuizRepository quizRepository;

    public PublicController(QuizRepository quizRepository) {
        this.quizRepository = quizRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("quizzes", quizRepository.findAll());
        return "public/list";
    }

    @GetMapping("/take/{id}")
    public String take(@PathVariable Long id, Model model) {
        Quiz quiz = quizRepository.findById(id).orElse(null);
        if (quiz == null) return "redirect:/";
        model.addAttribute("quiz", quiz);
        return "public/take";
    }

    @PostMapping("/submit/{id}")
    public String submit(@PathVariable Long id, @RequestParam Map<String,String> form, Model model) {
        Quiz quiz = quizRepository.findById(id).orElse(null);
        if (quiz == null) return "redirect:/";

        int total = 0;
        int score = 0;
        List<Boolean> resultFlags = new ArrayList<>();
        List<String> userAnswersForDisplay = new ArrayList<>();
        List<String> correctAnswersForDisplay = new ArrayList<>();

        // Ensure deterministic order using quiz.getQuestions() as stored
        List<Question> questions = quiz.getQuestions() == null ? Collections.emptyList() : quiz.getQuestions();

        total = questions.size();
        for (Question q : questions) {
            String key = "q_" + q.getId();
            String submitted = form.get(key);
            if (submitted == null) submitted = "";

            boolean correct = false;
            String displayAnswer = submitted; // default

            if ("MCQ".equalsIgnoreCase(q.getType())) {
                // submitted is expected to be index (string). Try to map to choice text.
                String correctIndex = null;
                if (q.getCorrect() != null && q.getCorrect().matches("^\\d+$")) {
                    correctIndex = q.getCorrect();
                } else if (q.getChoices() != null && q.getCorrect() != null) {
                    for (int i=0;i<q.getChoices().size();i++) {
                        if (q.getChoices().get(i).equalsIgnoreCase(q.getCorrect())) {
                            correctIndex = String.valueOf(i);
                            break;
                        }
                    }
                }
                // check correctness
                if (correctIndex != null && correctIndex.equals(submitted)) correct = true;

                // display human readable value
                if (submitted.matches("^\\d+$") && q.getChoices() != null) {
                    try {
                        int idx = Integer.parseInt(submitted);
                        if (idx >=0 && idx < q.getChoices().size()) displayAnswer = q.getChoices().get(idx);
                    } catch (NumberFormatException e) { /* keep submitted */ }
                }
                // also prepare correct answer display
                if (correctIndex != null && q.getChoices() != null) {
                    try {
                        int cidx = Integer.parseInt(correctIndex);
                        if (cidx >=0 && cidx < q.getChoices().size()) correctAnswersForDisplay.add(q.getChoices().get(cidx));
                        else correctAnswersForDisplay.add(q.getCorrect());
                    } catch (NumberFormatException e) {
                        correctAnswersForDisplay.add(q.getCorrect());
                    }
                } else {
                    correctAnswersForDisplay.add(q.getCorrect() != null ? q.getCorrect() : "");
                }
            } else if ("TRUE_FALSE".equalsIgnoreCase(q.getType())) {
                if (q.getCorrect() != null && q.getCorrect().equalsIgnoreCase(submitted)) correct = true;
                displayAnswer = submitted;
                correctAnswersForDisplay.add(q.getCorrect() != null ? q.getCorrect() : ""); 
            } else {
                // TEXT
                if (q.getCorrect() != null && q.getCorrect().trim().equalsIgnoreCase(submitted.trim())) correct = true;
                displayAnswer = submitted;
                correctAnswersForDisplay.add(q.getCorrect() != null ? q.getCorrect() : "");
            }

            resultFlags.add(correct);
            userAnswersForDisplay.add(displayAnswer);
            if (correct) score++;
        }

        model.addAttribute("quiz", quiz);
        model.addAttribute("score", score);
        model.addAttribute("total", total);
        model.addAttribute("resultFlags", resultFlags);
        model.addAttribute("userAnswers", userAnswersForDisplay);
        model.addAttribute("correctAnswers", correctAnswersForDisplay);
        return "public/result";
    }
}
