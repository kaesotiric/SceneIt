package com.example.sceneit.business.domain.entities;

import com.example.sceneit.business.domain.UnknownListTypeException;

public enum ListType {

    CUSTOM(null),
    FAVOURITES("Favourites"),
    WISHLIST("Wishlist"),
    WATCHED("Watched"),

    ;
    private final String defaultName;

    ListType(String defaultName){
        this.defaultName = defaultName;
    }

    public String getDefaultName(){
        return defaultName;
    }

    public static ListType fromString(String value){
        if(value == null){
            throw new UnknownListTypeException("Unknown list type null");
        }
        ListType result;
        try{
            result = ListType.valueOf(value);
        }catch(IllegalArgumentException e){
            throw new UnknownListTypeException("Unknown list type " + value);
        }
        return result;
    }

}
