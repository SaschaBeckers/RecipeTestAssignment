package de.fairsource.recipes.entity;

public enum Unit {

    GRAM("g"),
    ML("ml"),
    PIECE("pcs"),
    TBSP("tbsp"),
    TSP("tsp");

    private final String abbreviation;

    Unit(String abbreviation) {
        this.abbreviation = abbreviation;
    }

    public String getAbbreviation() {
        return abbreviation;
    }
}
