package com.example.sceneit.business.domain.validators.unit_tests;

import org.junit.Test;

import static org.junit.Assert.*;

import com.example.sceneit.business.domain.ListNameValidationException;
import com.example.sceneit.business.domain.entities.ListType;
import com.example.sceneit.business.domain.validators.ListNameValidators;

public class ListNameValidatorsTest {

    @Test
    public void validateCustomListName_shouldAcceptValidListName(){
        ListNameValidators.validateCustomListName("myList1");
    }

    @Test
    public void validateCustomListName_shouldRejectEmptyListName(){
        assertThrows(ListNameValidationException.class, () -> ListNameValidators.validateCustomListName(null));
        assertThrows(ListNameValidationException.class, () -> ListNameValidators.validateCustomListName(""));
        assertThrows(ListNameValidationException.class, () -> ListNameValidators.validateCustomListName("  "));
    }

    @Test
    public void validateCustomListName_shouldRejectTooLongListName(){
        assertThrows(ListNameValidationException.class, () -> ListNameValidators.validateCustomListName("a".repeat(ListNameValidators.MAX_LIST_NAME_LENGTH + 1)));
    }

    @Test
    public void validateCustomListName_shouldRejectIllegalCharacters() {
        assertThrows(ListNameValidationException.class, () -> ListNameValidators.validateCustomListName("list\n123"));
        assertThrows(ListNameValidationException.class, () -> ListNameValidators.validateCustomListName("list\r123"));
        assertThrows(ListNameValidationException.class, () -> ListNameValidators.validateCustomListName("list\t123"));
        assertThrows(ListNameValidationException.class, () -> ListNameValidators.validateCustomListName("list\\123"));
    }

    @Test
    public void validateCustomListName_shouldRejectTheSameNameAsDefaultLists(){
        for(ListType listType : ListType.values()){
            if(listType != ListType.CUSTOM){
                assertThrows(ListNameValidationException.class, () -> ListNameValidators.validateCustomListName(listType.getDefaultName()));
            }
        }
    }

}
