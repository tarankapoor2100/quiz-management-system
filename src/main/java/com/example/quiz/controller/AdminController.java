package com.example.quiz.controller;

import com.example.quiz.model.Question;
import com.example.quiz.model.Quiz;
import com.example.quiz.repository.QuizRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final QuizRepository quizRepository;

    public AdminController(QuizRepository quizRepository) {
        this.quizRepository = quizRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("quizzes", quizRepository.findAll());
        return "admin/index";
    }

    @GetMapping("/create")
    public String createForm() {
        return "admin/create";
    }

    @PostMapping("/create")
    public String create(@RequestParam String title,
                         @RequestParam(name="qText[]", required=false) String[] qText,
                         @RequestParam(name="qType[]", required=false) String[] qType,
                         @RequestParam(name="qChoices[]", required=false) String[] qChoices,
                         @RequestParam(name="qCorrect[]", required=false) String[] qCorrect) {

        Quiz quiz = new Quiz();
        quiz.setTitle(title);
        List<Question> questions = new ArrayList<>();

        if (qText != null) {
            for (int i=0; i<qText.length; i++) {
                Question q = new Question();
                q.setText(qText[i]);
                q.setType(qType != null && qType.length>i ? qType[i] : "TEXT");
                q.setCorrect(qCorrect != null && qCorrect.length>i ? qCorrect[i] : null);
                if (qChoices != null && qChoices.length > i && qChoices[i] != null && !qChoices[i].trim().isEmpty()) {
                    q.setChoices(Arrays.asList(qChoices[i].split("\\|")));
                }
                q.setQuiz(quiz);
                questions.add(q);
            }
        }
        quiz.setQuestions(questions);
        quizRepository.save(quiz);
        return "redirect:/admin";
    }
}
