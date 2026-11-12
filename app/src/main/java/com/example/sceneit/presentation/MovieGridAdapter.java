package com.example.sceneit.presentation;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.sceneit.R;
import com.example.sceneit.business.domain.entities.SceneItMovie;

import java.util.List;
import java.util.Objects;

//turns each movie into one cell of the grid
public class MovieGridAdapter extends ArrayAdapter<SceneItMovie> {

    //hand the list to ArrayAdapter, so it knows how many cells there are.
    public MovieGridAdapter(Context context, List<SceneItMovie> sceneItMovies){
        super(context, 0, sceneItMovies);
    }

    //the grid calls this once for every cell it needs to show
    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent){
        View cell = convertView; // a cell that scrolled off-screen, reused if there is one.
        if(cell == null){
            // no cell to reuse, so build a new one from the xml
            cell = LayoutInflater.from(getContext()).inflate(R.layout.item_movie, parent, false);
        }

        SceneItMovie sceneItMovie = Objects.requireNonNull(getItem(position));    // the movie for this cell
        TextView title = cell.findViewById(R.id.movieTitle);        // the title inside this cell
        title.setText(sceneItMovie.getTitle());                            // put the movie's title in it
        ImageView poster = cell.findViewById(R.id.moviePoster);     // the poster inside this cell
        poster.setImageResource(Posters.forMovie(sceneItMovie.getMovieId())); // show this movie's poster
        return cell;
    }

}
