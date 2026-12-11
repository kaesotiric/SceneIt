package com.example.sceneit.business.e2e_tests;

import androidx.test.espresso.intent.Intents;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi") //Fixes the screen size of Robolectric to a standard size
public class MovieDetailsTest
{

    @Before
    public void setup(){
        Intents.init();

    }

    @After
    public void destroy(){
        Intents.release();
    }

    @Test
    public void movieGridActivity_clickOnMovie_bringsToDetailsPage(){

    }

    @Test
    public void movieDetailsActivity_displaysCorrectInfo(){

    }
}
