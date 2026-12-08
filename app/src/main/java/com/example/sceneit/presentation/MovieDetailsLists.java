package com.example.sceneit.presentation;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.entities.ListType;
import com.example.sceneit.business.domain.entities.UserList;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.services.lists.DuplicateMovieInSameListException;
import com.example.sceneit.business.services.lists.ListService;

import java.util.ArrayList;
import java.util.List;

//runs the save buttons on the movie details screen for favourites, whishlist, watched, and add to a
// custom list. Seperated this into its own class os MovieDetailsActivity doesn't grow too big.
//Note: Needed to make this extend activity for testing. Hope this is okay
public class MovieDetailsLists extends Activity {
    private final MovieDetailsActivity activity;
    private final long movieId;
    private final ListService listService;

    public MovieDetailsLists(MovieDetailsActivity activity, long movieId){
        this.activity = activity;
        this.movieId = movieId;
        this.listService = Services.getListService(activity);
    }

    // sets up all for buttons for whoever is logged in at right now. called from onResume, so the
    // buttons update after signing in, or after removing a movie from a list elsewhere.
    //a custom list
    public void refresh(){
        AccountInfo account = Services.getSessionManager().getCurrentAccount();
        try{
            // a signed out user has no lists, so an empty list is used for them.
            List<UserList> lists = new ArrayList<>();
            if(account != null){
                lists = listService.getListsByAccountId(account.getId());
            }

            setUpMainButton(R.id.favouritesButton, ListType.FAVOURITES, lists, account);
            setUpMainButton(R.id.wishListButton, ListType.WISHLIST, lists, account);
            setUpMainButton(R.id.watchedButton, ListType.WATCHED, lists, account);
            setUpCustomButton(lists, account);
        } catch (RuntimeException e){
            Toast.makeText(activity, R.string.lists_load_error, Toast.LENGTH_LONG).show();
        }
    }

    private void setUpMainButton(int buttonId, ListType type, List<UserList> lists, AccountInfo account){
        Button button = activity.findViewById(buttonId);
        button.setVisibility(View.VISIBLE);

        // signed out - still shows the button, but tapping it prompts to sign in.
        if(account == null){
            button.setText(activity.getString(R.string.list_row, ListIcons.forType(activity, type), type.getDefaultName()));
            button.setOnClickListener(v->askToSignIn());
            return;
        }

        // accounts created b4 list were saved in the database don't have the main lists, so there's
        // nothing for this button to save to, and it's hidden
        UserList list = findByType(lists,type);
        if(list == null){
            button.setVisibility(View.GONE);
            return;
        }

        // icon + name with a tick in front when the movie is already in the list
        boolean inList = listService.getMovieIdsByListId(list.getListId()).contains(movieId);
        String label = activity.getString(R.string.list_row,ListIcons.forType(activity, type),
                list.getListName());
        button.setText(inList ? activity.getString(R.string.in_list, label) : label);
        button.setOnClickListener(v->toggle(list, inList));
    }

    // adds a movie to the list, or removes it if it was already in the list. we then refresh so the
    // tick of the button updates.
    private void toggle(UserList list, boolean inList){
        try{
            if(inList){
                listService.removeMovieFromList(list.getListId(), movieId);
            }else {
                listService.addMovieToList(list.getListId(), movieId);
            }
            refresh();
        }catch (RuntimeException e){
            Toast.makeText(activity, R.string.list_action_error, Toast.LENGTH_LONG).show();
        }
    }

    // sets up the "add to list" button. a user can have many custom lists, so instead of one button
    // each, tapping it opens a popup to chose one.
    private void setUpCustomButton(List<UserList> lists, AccountInfo account){
        Button button = activity.findViewById(R.id.addToListButton);
        if(account == null){
            button.setOnClickListener(v->askToSignIn());
            return;
        }

        // only custom lists go in the popup since the main 3 already have their save buttons.
        List<UserList> customLists = new ArrayList<>();
        for(UserList list: lists){
            if(list.getListType() == ListType.CUSTOM){
                customLists.add(list);
            }
        }
        button.setOnClickListener(v->pickCustomList(customLists));
    }

    // shows the popup with the user's custom list names. if they have not yet, tell the user where to make one
    private void pickCustomList(List<UserList> customLists){
        if(customLists.isEmpty()){
            Toast.makeText(activity, R.string.no_custom_lists, Toast.LENGTH_SHORT).show();
            return;
        }

        String[] names = new String[customLists.size()];
        for (int i = 0; i< customLists.size(); i++){
            names[i] = customLists.get(i).getListName();
        }

        new AlertDialog.Builder(activity).setTitle(R.string.add_to_custom_list)
                .setItems(names, (dialog, which) -> addToCustomList(customLists.get(which)))
                .show();

    }


    // adds the movie to the chosen custom list. the business layer checks and rejects duplicates.
    // so if its already in the list, user gets notified instead of an error.
    private void addToCustomList(UserList list){
        try {
            listService.addMovieToList(list.getListId(), movieId);
            Toast.makeText(activity, activity.getString(R.string.added_to_list, list.getListName()), Toast.LENGTH_SHORT).show();
        } catch(DuplicateMovieInSameListException e){
            Toast.makeText(activity, activity.getString(R.string.already_in_list, list.getListName()), Toast.LENGTH_SHORT).show();
        } catch (RuntimeException e) {
            Toast.makeText(activity, R.string.list_action_error, Toast.LENGTH_LONG).show();
        }
    }


    // signed out users can see the buttons, but saving needs an account, so this sends them to sign in.
    private void askToSignIn(){
        Toast.makeText(activity, R.string.sign_in_to_save, Toast.LENGTH_SHORT).show();
        activity.startActivity(new Intent(activity, SignInActivity.class));
    }


    // finds the user's list of the given type (like favourites). returns null if they don't have one.
    private UserList findByType(List<UserList> lists, ListType type){
        for(UserList list: lists){
            if(list.getListType() == type){
                return list;
            }
        }
        return null;
    }

}
