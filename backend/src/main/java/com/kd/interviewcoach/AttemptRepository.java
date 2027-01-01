package com.kd.interviewcoach;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AttemptRepository extends JpaRepository<Attempt, Long> {
    List<Attempt> findAllByOrderByCreatedAtDesc();

    @Query(value = "SELECT * FROM  attempt WHERE embedding IS NOT NULL"+" ORDER BY embedding <=> CAST(:embedding AS vector) LIMIT :k", nativeQuery = true)
    List<Attempt> findSimilar(@Param("embedding") String embedding, @Param("k") int k);

}
