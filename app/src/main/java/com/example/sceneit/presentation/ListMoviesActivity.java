package com.example.sceneit.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.ListNameValidationException;
import com.example.sceneit.business.services.lists.ListService;
import com.example.sceneit.business.services.movie.MovieService;

import java.util.ArrayList;
import java.util.List;

// the  screen for one list. shows its movies, lets the user open or remove them, and for custom
// lists also delete or rename the whole list.
public class ListMoviesActivity extends AppCompatActivity {

    // keys the account page uses to tell this screen, which list was tapped.
    public static final String EXTRA_LIST_ID = "listId";
    public static final String EXTRA_LIST_NAME = "listName";
    public static final String EXTRA_IS_CUSTOM = "isCustom";

    private ListService listService;
    private long listId;
    private String listName;

    // the ids of the movies currently shown, in the same order as the rows, so a tapped row number
    // can be turned back into a movie id
    private final List<Long> movieIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_movies);

        // read which list was tapped, sent along by the account page
        listService = Services.getListService(this);
        listId = getIntent().getLongExtra(EXTRA_LIST_ID, -1);
        listName = getIntent().getStringExtra(EXTRA_LIST_NAME);
        boolean isCustom = getIntent().getBooleanExtra(EXTRA_IS_CUSTOM, false);

        TextView title = findViewById(R.id.listTitle);
        title.setText(listName);

        // rename and delete only makes sense for custom lists, so the main three(favorites, watchlist, watched)
        // keep them hidden.
        View customActions = findViewById(R.id.customListActions);
        customActions.setVisibility(isCustom ? View.VISIBLE : View.GONE);
        findViewById(R.id.renameListButton).setOnClickListener(v -> renameList());
        findViewById(R.id.deleteListButton).setOnClickListener(v -> confirmDelete());
    }

    // reloads every time the screen comes back, like after opening a movie and removing it from
    // this list on the movie details screen
    @Override
    protected void onResume() {
        super.onResume();
        loadMovies();
    }

    // the list only stores movie ids, which come from the local database,then each title is looked
    // up on tmdb, which is a network call, so that runs on a background thread
    private void loadMovies() {
        List<Long> ids;
        try {
            ids = listService.getMovieIdsByListId(listId);
        } catch (RuntimeException e) {
            Toast.makeText(this, R.string.list_action_error, Toast.LENGTH_LONG).show();
            return;
        }

        MovieService movieService = Services.getMovieService();
        new Thread(() -> {
            List<String> titles = new ArrayList<>();
            for (long id : ids) {
                titles.add(loadTitle(movieService, id));
            }
            // since views can only be changed on the main thread, we hop back to show the rows
            runOnUiThread(() -> showMovies(ids, titles));
        }).start();
    }

    // looks up one movie's title. if that movie fails (no internet, or tmdb is missing data),
    // we still gets a placeholder row, so one bad movie doesn't hide the whole list and can still
    // be removed.
    private String loadTitle(MovieService movieService, long movieId) {
        try {
            return movieService.getMovieById(movieId).getTitle();
        } catch (RuntimeException e) {
            return getString(R.string.movie_unavailable);
        }
    }

    // fills the screen with the loaded titles, or shows the empty message if there are none
    private void showMovies(List<Long> ids, List<String> titles) {
        movieIds.clear();
        movieIds.addAll(ids);

        TextView emptyText = findViewById(R.id.emptyListText);
        emptyText.setVisibility(ids.isEmpty() ? View.VISIBLE : View.GONE);

        // no detail text on movie rows, tapping a row opens the movie, and each row gets a remove button
        RecyclerView moviesView = findViewById(R.id.listMoviesView);
        moviesView.setAdapter(new TextRowAdapter(titles, null, this::openMovie, this::removeMovie));
    }

    // opens the details screen for the tapped movie.
    private void openMovie(int position) {
        Intent intent = new Intent(this, MovieDetailsActivity.class);
        intent.putExtra(MovieDetailsActivity.EXTRA_MOVIE_ID, movieIds.get(position));
        startActivity(intent);
    }

    // removes the movie from this list, then reloads so its row disappears
    private void removeMovie(int position) {
        try {
            listService.removeMovieFromList(listId, movieIds.get(position));
            Toast.makeText(this, getString(R.string.movie_removed, listName), Toast.LENGTH_SHORT).show();
            loadMovies();
        } catch (RuntimeException e) {
            Toast.makeText(this, R.string.list_action_error, Toast.LENGTH_LONG).show();
        }
    }

    // renames the list. Here the business layer checks the name (not empty, not too long,
    // not one of the main list names), and if it breaks a rule the message shows on the text box
    private void renameList() {
        EditText nameInput = findViewById(R.id.renameListInput);
        String newName = nameInput.getText().toString().trim();
        try {
            listService.renameCustomList(listId, newName);
            listName = newName;
            TextView title = findViewById(R.id.listTitle);
            title.setText(newName);
            nameInput.setText("");
        } catch (ListNameValidationException e) {
            nameInput.setError(e.getMessage());
        } catch (RuntimeException e) {
            Toast.makeText(this, R.string.list_action_error, Toast.LENGTH_LONG).show();
        }
    }

    // since deleting can't be undone, a popup asks the user to confirm first
    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setMessage(getString(R.string.delete_list_confirm, listName))
                .setPositiveButton(R.string.delete_list, (dialog, which) -> deleteList())
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    // deletes the list and closes this screen, going back to the account page,
    // which reloads its lists so the deleted one is gone
    private void deleteList() {
        try {
            listService.deleteCustomList(listId);
            finish();
        } catch (RuntimeException e) {
            Toast.makeText(this, R.string.list_action_error, Toast.LENGTH_LONG).show();
        }
    }
}

