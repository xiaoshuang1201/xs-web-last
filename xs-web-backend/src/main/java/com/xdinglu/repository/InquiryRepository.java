package com.xdinglu.repository;

import com.xdinglu.entity.Inquiry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {
    List<Inquiry> findAllByOrderByCreatedAtDesc();
    long countByCreatedAtAfter(LocalDateTime after);
}
