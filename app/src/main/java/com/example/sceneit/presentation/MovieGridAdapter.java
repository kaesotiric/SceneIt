package com.example.sceneit.presentation;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.sceneit.R;
import com.example.sceneit.domain.entities.Movie;

import java.util.List;

//turns each movie into one cell of the grid
public class MovieGridAdapter extends ArrayAdapter<Movie> {

    //hand the list to ArrayAdapter, so it knows how many cells there are.
    public MovieGridAdapter(Context context, List<Movie> movies){
        super(context, 0, movies);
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

        Movie movie = getItem(position);                        // the movie for this cell
        TextView title = cell.findViewById(R.id.movieTitle);    // the title inside this cell
        title.setText(movie.getTitle());                        // put the movie's title in it
        return cell;
    }

}
