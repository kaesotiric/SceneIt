package com.example.sceneit.presentation;

import android.content.Context;

import com.example.sceneit.R;
import com.example.sceneit.business.domain.entities.ListType;

// the icon shown in front of a list's name. shared by the account page and the save buttons,
// so both screens always use the same icon for the same list
public class ListIcons {

    public static String forType(Context context, ListType type) {
        switch (type) {
            case FAVOURITES:
                return context.getString(R.string.icon_favourites);
            case WISHLIST:
                return context.getString(R.string.icon_wishlist);
            case WATCHED:
                return context.getString(R.string.icon_watched);
            default:
                return context.getString(R.string.icon_custom);
        }
    }
}