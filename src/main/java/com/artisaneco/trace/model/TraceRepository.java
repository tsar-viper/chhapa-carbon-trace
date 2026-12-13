package com.artisaneco.trace.model;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TraceRepository extends JpaRepository<TraceEntry, Long> {
    List<TraceEntry> findTop20ByOrderByCreatedAtDesc();
}
