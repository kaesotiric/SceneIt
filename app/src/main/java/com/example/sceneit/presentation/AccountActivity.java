package com.example.sceneit.presentation;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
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
    }

    // reloads every time the screen comes back to the front
    @Override
    protected void onResume(){
        super.onResume();
        loadLists();
    }

    private void loadLists(){
        try{
            List<String> names = new ArrayList<>();
            List<String> counts = new ArrayList<>();

            for (UserList list : listService.getListsByAccountId(account.getId())){
                names.add(getString(R.string.list_row, iconFor(list.getListType()), list.getListName()));

                int movieCount = listService.getMovieIdsByListId(list.getListId()).size();
                counts.add(getResources().getQuantityString(R.plurals.movie_count, movieCount, movieCount));
            }

            RecyclerView listsView = findViewById(R.id.listsView);
            listsView.setAdapter(new TextRowAdapter(names, counts, null, null));

        }catch (RuntimeException e){
            Toast.makeText(this, R.string.lists_load_error, Toast.LENGTH_LONG).show();
        }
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
