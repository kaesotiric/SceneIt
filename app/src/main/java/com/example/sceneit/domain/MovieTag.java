package com.example.sceneit.domain;

/* Learned from 2452 not to make genre an enum since that will make refactoring for database annoying
*/
public class MovieTag {

    private final long id;
    private final String genre;

    /**
     * AllArgsConstructor
     * @param id movie tag's unique id, primary key
     * @param genre the genre associated with the movie tag
     */
    public MovieTag(long id, String genre){
        this.id = id;
        this.genre = genre;
        this.validateInvariants();
    }

    public long getId(){
        return this.id;
    }

    public String getGenre(){
        return this.genre;
    }

    private void validateInvariants(){
        if(id < 1)
            throw new IllegalArgumentException("MovieTag's id must be greater than or equal to 1, but is " + id);
        if(genre == null || genre.isEmpty())
            throw new IllegalArgumentException("MovieTag's genre must not be empty, but is empty");
    }

}
