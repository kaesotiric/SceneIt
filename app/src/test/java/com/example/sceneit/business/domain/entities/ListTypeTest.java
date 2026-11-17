package com.example.sceneit.business.domain.entities;

import org.junit.Test;

import static org.junit.Assert.*;

import com.example.sceneit.business.domain.UnknownListTypeException;

public class ListTypeTest {

    @Test
    public void fromString_shouldReturnCorrectListType_whenInputValid(){
        for (ListType listType : ListType.values()){
            assertEquals(listType, ListType.fromString(listType.name()));
        }
    }

    @Test
    public void fromString_shouldThrowUnknownListTypeException_whenInputEmpty(){
        assertThrows(UnknownListTypeException.class, () -> ListType.fromString(null));
        assertThrows(UnknownListTypeException.class, () -> ListType.fromString(""));
        assertThrows(UnknownListTypeException.class, () -> ListType.fromString(" "));
    }

    @Test
    public void fromString_shouldThrowUnknownListTypeException_whenInputIsNotOneOfEnumeratedValues(){
        assertThrows(UnknownListTypeException.class, () -> ListType.fromString("NotAListType"));
    }

}
