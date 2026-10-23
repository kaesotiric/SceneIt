package com.example.sceneit.presentation;

import com.example.sceneit.R;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

// since images are a ui concern, movie id-> drawable lookup lives here
public class Posters {
    private static final Map<Long, Integer> POSTERS = new HashMap<>();

    // runs once when the class is 1st used, filling up the lookup table
    static{
        POSTERS.put(1L, R.drawable.interstellar);
        POSTERS.put(2L, R.drawable.inception);
        POSTERS.put(3L, R.drawable.titanic);
        POSTERS.put(4L, R.drawable.barbie);
    }

    // falls back to a buit-in placeholder for movies without a poster
    public static int forMovie(long movieId){
        return Objects.requireNonNull(POSTERS.getOrDefault(movieId, android.R.drawable.ic_menu_gallery));
    }
}
