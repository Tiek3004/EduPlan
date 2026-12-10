
package com.eduplan.repository;

import com.eduplan.entity.LearningDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LearningDocumentRepository
        extends JpaRepository<LearningDocument, Long> {

    List<LearningDocument> findByTitleContainingIgnoreCaseOrSubjectNameContainingIgnoreCase(
            String title, String subjectName);
}
