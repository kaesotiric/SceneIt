package com.example.sceneit.business.domain.validators;

import com.example.sceneit.business.domain.ListNameValidationException;
import com.example.sceneit.business.domain.entities.ListType;

public class ListNameValidators {

    public static final String[] ILLEGAL_CHARS = {"\n", "\r", "\t", "\\"}; // different from the one for username, I think we should allow more special characters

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
                throw new ListNameValidationException("List's name cannot contain " + illegalChar);
            }
        }
        for (ListType listType : ListType.values()){
            if(listType != ListType.CUSTOM && listName.equals(listType.getDefaultName())){
                throw new ListNameValidationException("List's name cannot be " + listType.getDefaultName() + ", but is " + listName);
            }
        }
    }

}
