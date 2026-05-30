package com.xdinglu.repository;

import com.xdinglu.entity.Repair;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RepairRepository extends JpaRepository<Repair, Long> {
    List<Repair> findAllByOrderByCreatedAtDesc();
    long countByStatus(String status);
}
