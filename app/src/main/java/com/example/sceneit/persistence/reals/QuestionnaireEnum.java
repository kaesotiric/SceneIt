package com.example.sceneit.persistence.reals;

// Defines table and column names for questionnaire preferences
public enum QuestionnaireEnum {
    FAV_GENRES("favourite_genres", "genreId"),
    FAV_ACTORS("favourite_actors", "actorId"),
    FAV_DIRECTORS("favourite_directors", "directorId"),
    FAV_MOVIES("favourite_movies", "movieId"),
    DISLIKED_GENRES("disliked_genres", "genreId");

    private final String tableName;
    private final String columnName;

    QuestionnaireEnum(String tableName, String columnName) {
        this.tableName = tableName;
        this.columnName = columnName;
    }

    public String getTableName() {
        return tableName;
    }

    public String getColumnName() {
        return columnName;
    }
}