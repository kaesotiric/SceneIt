package com.example.sceneit.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.ListNameValidationException;
import com.example.sceneit.business.domain.entities.ListType;
import com.example.sceneit.business.domain.entities.UserList;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.services.lists.ListService;

import java.util.ArrayList;
import java.util.List;

// Shows who is logged in and their lists, and lets them log out
public class AccountActivity extends AppCompatActivity {

    private ListService listService;
    private AccountInfo account;
    private final List<UserList> lists = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);

        // account details are only for signed in users, so close the screen if nobody is logged in
        account = Services.getSessionManager().getCurrentAccount();
        if(account == null){
            finish();
            return;
        }
        listService = Services.getListService(this);

        TextView nickName = findViewById(R.id.accountNickname);
        nickName.setText(account.getNickname());

        TextView username = findViewById(R.id.accountUsername);
        username.setText(getString(R.string.account_username, account.getUsername()));

        // logs out and goes back home, where the button flips back to sign in
        Button logoutButton = findViewById(R.id.logoutButton);
        logoutButton.setOnClickListener(v->{
            Services.getAccountService(getApplicationContext()).logout();
            finish();
        });

        Button createListButton = findViewById(R.id.createListButton);
        createListButton.setOnClickListener(v->createList());
    }

    // reloads every time the screen comes back to the front
    @Override
    protected void onResume(){
        super.onResume();
        loadLists();
    }

    private void loadLists(){
        try{
            lists.clear();
            lists.addAll(listService.getListsByAccountId(account.getId()));

            List<String> names = new ArrayList<>();
            List<String> counts = new ArrayList<>();

            for (UserList list : lists){
                names.add(getString(R.string.list_row, iconFor(list.getListType()), list.getListName()));
                int movieCount = listService.getMovieIdsByListId(list.getListId()).size();
                counts.add(getResources().getQuantityString(R.plurals.movie_count, movieCount, movieCount));
            }

            RecyclerView listsView = findViewById(R.id.listsView);
            listsView.setAdapter(new TextRowAdapter(names, counts, this::openList, null));

        }catch (RuntimeException e){
            Toast.makeText(this, R.string.lists_load_error, Toast.LENGTH_LONG).show();
        }
    }

    private void createList(){
        EditText nameInput = findViewById(R.id.newListName);
        try{
            listService.createCustomList(nameInput.getText().toString().trim());
            nameInput.setText("");
            loadLists();
        } catch(ListNameValidationException e){
            nameInput.setError(e.getMessage());
        } catch(RuntimeException e){
            Toast.makeText(this, R.string.lists_load_error, Toast.LENGTH_LONG).show();
        }
    }

    // opens the tapped list
    private void openList(int position){
     UserList list = lists.get(position);
     Intent intent = new Intent(this, ListMoviesActivity.class);
     intent.putExtra(ListMoviesActivity.EXTRA_LIST_ID, list.getListId());
     intent.putExtra(ListMoviesActivity.EXTRA_LIST_NAME, list.getListName());
     intent.putExtra(ListMoviesActivity.EXTRA_IS_CUSTOM, list.getListType() == ListType.CUSTOM);
     startActivity(intent);
    }

    // a small icon in front of each list name, so the main three(favourites, wishlist, watched) are easy to tell apart
    private String iconFor(ListType type){
        switch (type){
            case FAVOURITES:
                return getString(R.string.icon_favourites);
            case WISHLIST:
                return getString(R.string.icon_wishlist);
            case WATCHED:
                return getString(R.string.icon_watched);
            default:
                return getString(R.string.icon_custom);
        }
    }
}
