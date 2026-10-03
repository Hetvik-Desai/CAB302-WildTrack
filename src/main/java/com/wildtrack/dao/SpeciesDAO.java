package com.wildtrack.dao;

import com.wildtrack.model.Species;

import java.util.List;
import java.util.Optional;

/**
 * Defines the database operations for managing species records (US-A02, US-A03, US-A05/US-A04).
 * Deactivation is soft-delete only - so species are
 * never hard-removed once linked migration or sighting data exists.
 */
public interface SpeciesDAO {

    /** Looks up a single species by id; empty if no species exists with that id. */
    Optional<Species> findById(int id);

    /**
     * Returns species records. Confirm with the implementation whether this includes deactivated species or active-only
     */
    List<Species> findAll();

    /** Returns every species, including deactivated ones. Used for duplicate-name checks. */
    List<Species> findAllIncludingInactive();

    /** Persists a new species record; the DAO assigns its generated id. */
    void insert(Species species);

    /** Saves changes to an existing species record, matched by its speciesId. */
    void update(Species species);

    /** Hides a species from active user-facing lists while retaining linked data. */
    void deactivate(int speciesId);
}