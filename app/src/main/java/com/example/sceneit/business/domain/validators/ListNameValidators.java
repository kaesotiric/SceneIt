package com.example.sceneit.business.domain.validators;

import com.example.sceneit.business.domain.ListNameValidationException;

public class ListNameValidators {
    public static final String[] ILLEGAL_CHARS = {" ", "\\",
            "'", "\"", "," , "/", ":", ";", "`", ".", "(",
            "{", "[", ")", "}", "]", "@", "="};

    public static final int MAX_LIST_NAME_LENGTH = 100; // set it to 100 for now, see if we have more ideas

    public static void validateCustomListName(String listName){
        if(listName == null || listName.isBlank())
            throw new ListNameValidationException("List's name cannot be empty, but is empty");
        if(listName.length() > MAX_LIST_NAME_LENGTH){
            throw new ListNameValidationException("List's name can have at most " + MAX_LIST_NAME_LENGTH
                    + " characters, but current list's name has " + listName.length() + " characters");
        }
        for (String illegalChar : ILLEGAL_CHARS) {
            if (listName.contains(illegalChar)) {
                throw new ListNameValidationException("List's name cannot contain " + (" ".equals(illegalChar) ? "space" : illegalChar));
            }
        }
    }

}
