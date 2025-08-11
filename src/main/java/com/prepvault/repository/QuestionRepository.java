package com.prepvault.repository;

import com.prepvault.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByIsPublicTrueOrderByCreatedAtDesc(Pageable pageable);
    List<Question> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);
}
