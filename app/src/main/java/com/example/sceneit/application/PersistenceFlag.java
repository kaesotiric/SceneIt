package com.example.sceneit.application;

import android.content.Context;

import com.example.sceneit.persistence.interfaces.AccountPersistence;
import com.example.sceneit.persistence.interfaces.LikePersistence;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;
import com.example.sceneit.persistence.interfaces.UserQuestionnairePersistence;
import com.example.sceneit.persistence.reals.AccountPersistenceReal;
import com.example.sceneit.persistence.reals.LikePersistenceReal;
import com.example.sceneit.persistence.reals.MovieListPersistenceReal;
import com.example.sceneit.persistence.reals.ReviewPersistenceReal;
import com.example.sceneit.persistence.reals.UserQuestionnairePersistenceReal;
import com.example.sceneit.persistence.stubs.AccountPersistenceStub;
import com.example.sceneit.persistence.stubs.LikePersistenceStub;
import com.example.sceneit.persistence.stubs.MovieListPersistenceStub;
import com.example.sceneit.persistence.stubs.ReviewPersistenceStub;
import com.example.sceneit.persistence.stubs.UserQuestionnairePersistenceStub;

public class PersistenceFlag {
    private static final boolean useReal = true;

    private static ReviewPersistence reviewPersistence;
    private static LikePersistence likePersistence;
    private static MovieListPersistence movieListPersistence;
    private static AccountPersistence accountPersistence;
    private static UserQuestionnairePersistence userQuestionnairePersistence;



    public static ReviewPersistence getReviewPersistence(Context context) {
        if (reviewPersistence == null) {
            if (useReal) {
                reviewPersistence = new ReviewPersistenceReal(context);
                return reviewPersistence;
            } else {
                reviewPersistence = new ReviewPersistenceStub((LikePersistenceStub) getLikePersistence(context), (AccountPersistenceStub) getAccountPersistence(context));
                return reviewPersistence;
            }
        }
        else {
            return reviewPersistence;
        }
    }

    public static LikePersistence getLikePersistence(Context context) {
        if (likePersistence == null) {
            if (useReal) {
                likePersistence = new LikePersistenceReal(context);
                return likePersistence;
            } else {
                likePersistence = new LikePersistenceStub();
                return likePersistence;
            }
        }
        else {
            return likePersistence;
        }
    }

    public static AccountPersistence getAccountPersistence(Context context) {
        if (accountPersistence == null) {
            if (useReal) {
                accountPersistence = new AccountPersistenceReal(context);
                return accountPersistence;
            } else {
                accountPersistence = new AccountPersistenceStub();
                return accountPersistence;
            }
        }
        else {
            return accountPersistence;
        }
    }

    public static MovieListPersistence getMovieListPersistence(Context context) {
        if (movieListPersistence == null) {
            if (useReal) {
                movieListPersistence = new MovieListPersistenceReal(context);
                return movieListPersistence;
            } else {
                movieListPersistence = new MovieListPersistenceStub();
                return movieListPersistence;
            }
        }
        else {
            return movieListPersistence;
        }
    }

    public static UserQuestionnairePersistence getUserQuestionnairePersistence(Context context) {
        if (userQuestionnairePersistence == null) {
            if (useReal) {
                userQuestionnairePersistence = new UserQuestionnairePersistenceReal(context);
                return userQuestionnairePersistence;
            } else {
                userQuestionnairePersistence = new UserQuestionnairePersistenceStub();
                return userQuestionnairePersistence;
            }
        }
        else {
            return userQuestionnairePersistence;
        }
    }
}
