
package com.nakul.pestsenseai.repository;

import com.nakul.pestsenseai.entity.PestDetection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PestDetectionRepository
        extends JpaRepository<PestDetection, Long> {

    List<PestDetection> findAllByOrderByUploadedAtDesc();
}
