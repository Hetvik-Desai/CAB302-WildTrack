package com.wildtrack.model;

public class Species {

    private int speciesId;
    private String commonName;
    private String scientificName;
    private String description;
    private String funFacts;
    private String conservationStatus;
    private String conservationNotes;
    private boolean isActive;

    public Species() {
    }

    public Species(int speciesId, String commonName, String scientificName, String description,
                   String funFacts, String conservationStatus, String conservationNotes, boolean isActive) {
        this.speciesId = speciesId;
        this.commonName = commonName;
        this.scientificName = scientificName;
        this.description = description;
        this.funFacts = funFacts;
        this.conservationStatus = conservationStatus;
        this.conservationNotes = conservationNotes;
        this.isActive = isActive;
    }

    public int getSpeciesId() { return speciesId; }
    public void setSpeciesId(int speciesId) { this.speciesId = speciesId; }

    public String getCommonName() { return commonName; }
    public void setCommonName(String commonName) { this.commonName = commonName; }

    public String getScientificName() { return scientificName; }
    public void setScientificName(String scientificName) { this.scientificName = scientificName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getFunFacts() { return funFacts; }
    public void setFunFacts(String funFacts) { this.funFacts = funFacts; }

    public String getConservationStatus() { return conservationStatus; }
    public void setConservationStatus(String conservationStatus) { this.conservationStatus = conservationStatus; }

    public String getConservationNotes() { return conservationNotes; }
    public void setConservationNotes(String conservationNotes) { this.conservationNotes = conservationNotes; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}