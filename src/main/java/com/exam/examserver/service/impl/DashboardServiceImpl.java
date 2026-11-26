package com.exam.examserver.service.impl;

import com.exam.examserver.helper.DashboardStats;
import com.exam.examserver.model.User;
import com.exam.examserver.repo.CategoryRepository;
import com.exam.examserver.repo.QuestionRepository;
import com.exam.examserver.repo.QuizRepository;
import com.exam.examserver.repo.UserRepository;
import com.exam.examserver.repo.blogrepo.CommentRepository;
import com.exam.examserver.repo.blogrepo.PostRepository;
import com.exam.examserver.repo.bookstorerepo.BookRepository;
import com.exam.examserver.service.DashboardService;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final BookRepository bookRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;

    public DashboardServiceImpl(UserRepository userRepository,
                                CategoryRepository categoryRepository,
                                QuizRepository quizRepository,
                                QuestionRepository questionRepository,
                                BookRepository bookRepository,
                                PostRepository postRepository,
                                CommentRepository commentRepository) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.bookRepository = bookRepository;
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
    }

    @Override
    public DashboardStats getStats(Principal principal) {
        User user = userRepository.findFirstByUsernameOrderByIdAsc(principal.getName());
        if (user == null) {
            throw new IllegalArgumentException("Authenticated user not found");
        }

        boolean admin = user.getAuthorities().stream()
                .anyMatch(authority -> "ADMIN".equals(authority.getAuthority()));

        Map<String, Object> totals = new LinkedHashMap<>();
        totals.put("users", userRepository.count());
        totals.put("categories", categoryRepository.count());
        totals.put("quizzes", quizRepository.count());
        totals.put("activeQuizzes", quizRepository.findByactive(true).size());
        totals.put("questions", questionRepository.count());
        totals.put("books", bookRepository.count());
        totals.put("posts", postRepository.count());
        totals.put("comments", commentRepository.count());

        Map<String, Object> mine = new LinkedHashMap<>();
        mine.put("myBlogs", postRepository.findAll().stream()
                .filter(post -> user.getUsername().equals(post.getPostedBy())).count());
        mine.put("myComments", commentRepository.findAll().stream()
                .filter(comment -> user.getUsername().equals(comment.getPostedBy())).count());
        mine.put("availableQuizzes", quizRepository.findByactive(true).size());
        mine.put("categories", categoryRepository.count());
        mine.put("books", bookRepository.count());

        DashboardStats stats = new DashboardStats();
        stats.setRole(admin ? "ADMIN" : "NORMAL");
        stats.setUsername(user.getUsername());
        stats.setTotals(admin ? totals : Collections.emptyMap());
        stats.setMine(mine);
        stats.setGeneratedAt(new Date());
        return stats;
    }
}
