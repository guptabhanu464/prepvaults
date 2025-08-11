package com.prepvault.service;

import com.prepvault.model.Question;
import com.prepvault.model.User;
import com.prepvault.repository.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.PageRequest;
import java.util.List;
import java.util.Optional;

@Service
public class QuestionService {
    private final QuestionRepository questionRepository;
    private final UserService userService;

    public QuestionService(QuestionRepository questionRepository, UserService userService) {
        this.questionRepository = questionRepository;
        this.userService = userService;
    }

    public Question createQuestion(Question q, User owner) {
        q.setOwner(owner);
        return questionRepository.save(q);
    }

    public List<Question> publicFeed(int limit) {
        return questionRepository.findByIsPublicTrueOrderByCreatedAtDesc(PageRequest.of(0, Math.max(1, limit)));
    }

    public List<Question> findByOwner(Long ownerId) {
        return questionRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId);
    }

    public Optional<Question> findById(Long id) {
        return questionRepository.findById(id);
    }

    public Question save(Question q) {
        return questionRepository.save(q);
    }

    public void delete(Long id) {
        questionRepository.deleteById(id);
    }
}
