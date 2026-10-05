package com.wildtrack.dao;

import com.wildtrack.model.Report;

import java.util.List;
import java.util.Optional;

/**
 * Persistence boundary for reports raised against submitted sightings.
 *
 * The service layer depends on this interface so US-A09 moderation behaviour can
 * be tested with in-memory fakes before wiring it to SQLite.
 */
public interface ReportDAO {
    Optional<Report> findById(int reportId);
    List<Report> findAll();
    void insert(Report report);
    void update(Report report);
}
