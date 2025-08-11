package com.prepvault.controller;

import com.prepvault.dto.QuestionDTO;
import com.prepvault.model.Question;
import com.prepvault.model.User;
import com.prepvault.service.JwtUtil;
import com.prepvault.service.QuestionService;
import com.prepvault.service.UserService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {
    private final QuestionService questionService;
    private final UserService userService;
    private final JwtUtil jwtUtil;

    public QuestionController(QuestionService questionService, UserService userService, JwtUtil jwtUtil) {
        this.questionService = questionService;
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    private Optional<User> getUserFromToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) return Optional.empty();
        String token = authHeader.substring(7);
        try {
            Jws<Claims> claims = jwtUtil.parseToken(token);
            Long uid = Long.valueOf(claims.getBody().get("uid").toString());
            return userService.findByEmail(claims.getBody().getSubject()).filter(u -> u.getId().equals(uid));
        } catch (JwtException e) {
            return Optional.empty();
        }
    }

    @PostMapping
    public ResponseEntity<?> createQuestion(@RequestHeader(value = "Authorization", required = false) String auth,
                                            @RequestBody QuestionDTO dto) {
        Optional<User> ou = getUserFromToken(auth);
        if (ou.isEmpty()) return ResponseEntity.status(401).body("Unauthorized");
        Question q = Question.builder()
                .text(dto.getText())
                .company(dto.getCompany())
                .role(dto.getRole())
                .tags(dto.getTags())
                .difficulty(dto.getDifficulty())
                .isPublic(dto.isIsPublic())
                .improved(false)
                .build();
        Question saved = questionService.createQuestion(q, ou.get());
        return ResponseEntity.ok(toDto(saved));
    }

    @GetMapping("/me")
    public ResponseEntity<?> myQuestions(@RequestHeader(value = "Authorization", required = false) String auth) {
        Optional<User> ou = getUserFromToken(auth);
        if (ou.isEmpty()) return ResponseEntity.status(401).body("Unauthorized");
        List<Question> qs = questionService.findByOwner(ou.get().getId());
        List<QuestionDTO> res = qs.stream().map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(res);
    }

    @GetMapping("/public")
    public ResponseEntity<?> publicFeed(@RequestParam(defaultValue = "20") int limit) {
        List<Question> qs = questionService.publicFeed(limit);
        List<QuestionDTO> res = qs.stream().map(this::toDto).collect(Collectors.toList());
        return ResponseEntity.ok(res);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@RequestHeader(value = "Authorization", required = false) String auth,
                                    @PathVariable Long id,
                                    @RequestBody QuestionDTO dto) {
        Optional<User> ou = getUserFromToken(auth);
        if (ou.isEmpty()) return ResponseEntity.status(401).body("Unauthorized");
        Optional<Question> oq = questionService.findById(id);
        if (oq.isEmpty()) return ResponseEntity.status(404).body("Not found");
        Question q = oq.get();
        if (!q.getOwner().getId().equals(ou.get().getId())) return ResponseEntity.status(403).body("Forbidden");
        q.setText(dto.getText());
        q.setCompany(dto.getCompany());
        q.setRole(dto.getRole());
        q.setTags(dto.getTags());
        q.setDifficulty(dto.getDifficulty());
        q.setPublic(dto.isIsPublic());
        q.setImproved(dto.isImproved());
        Question saved = questionService.save(q);
        return ResponseEntity.ok(toDto(saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@RequestHeader(value = "Authorization", required = false) String auth,
                                    @PathVariable Long id) {
        Optional<User> ou = getUserFromToken(auth);
        if (ou.isEmpty()) return ResponseEntity.status(401).body("Unauthorized");
        Optional<Question> oq = questionService.findById(id);
        if (oq.isEmpty()) return ResponseEntity.status(404).body("Not found");
        Question q = oq.get();
        if (!q.getOwner().getId().equals(ou.get().getId())) return ResponseEntity.status(403).body("Forbidden");
        questionService.delete(id);
        return ResponseEntity.ok("Deleted");
    }

    private QuestionDTO toDto(Question q) {
        return QuestionDTO.builder()
                .id(q.getId())
                .text(q.getText())
                .company(q.getCompany())
                .role(q.getRole())
                .tags(q.getTags())
                .difficulty(q.getDifficulty())
                .isPublic(q.isPublic())
                .improved(q.isImproved())
                .build();
    }
}
