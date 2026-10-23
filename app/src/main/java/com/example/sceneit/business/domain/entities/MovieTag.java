package com.example.sceneit.business.domain.entities;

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
    }

    public long getId(){
        return this.id;
    }

    public String getGenre(){
        return this.genre;
    }


}
