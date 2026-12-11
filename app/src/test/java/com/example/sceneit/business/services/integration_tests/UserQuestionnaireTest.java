package com.example.sceneit.business.services.integration_tests;

import static androidx.test.core.app.ApplicationProvider.getApplicationContext;
import static org.junit.Assert.*;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.sceneit.business.domain.entities.Account;
import com.example.sceneit.business.domain.entities.UserQuestionnaire;
import com.example.sceneit.business.services.questionnaire.UserQuestionnaireService;
import com.example.sceneit.business.services.questionnaire.InvalidQuestionnaireException;
import com.example.sceneit.business.services.questionnaire.QuestionnaireAlrdyExistException;
import com.example.sceneit.business.services.questionnaire.QuestionnaireNotFoundException;
import com.example.sceneit.persistence.interfaces.AccountPersistence;
import com.example.sceneit.persistence.interfaces.UserQuestionnairePersistence;
import com.example.sceneit.persistence.reals.AccountPersistenceReal;
import com.example.sceneit.persistence.reals.UserQuestionnairePersistenceReal;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import java.util.List;
import java.util.UUID;

@RunWith(AndroidJUnit4.class)
public class UserQuestionnaireTest {

    private UserQuestionnaireService questionnaireService;
    private UserQuestionnairePersistence questionnairePersistence;
    private AccountPersistence accountPersistence;
    private UserQuestionnaire questionnaire;
    private Context context;
    private long accountId;

    @Before
    public void setUp() {
        context = getApplicationContext();
        accountPersistence = new AccountPersistenceReal(context);
        questionnairePersistence = new UserQuestionnairePersistenceReal(context);
        questionnaireService = new UserQuestionnaireService(questionnairePersistence);

        // Gotham needs a hero but SceneIt needs a valid acc
        Account account = new Account(null, "Vengeance_" + UUID.randomUUID(), "TheBattinson", "IAmVengeance");
        accountId = accountPersistence.insert(account);
        assertTrue("He is vengeance but he still needs a primary key", accountId > 0);

        // User believes Robert Pattinson is the superior Batman...
        questionnaire = new UserQuestionnaire(
                accountId,
                List.of(28L, 80L, 10749L), // Fav genres: Action, Crime, Romance
                List.of(11288L), // Fav actors: Robert Pattinson
                List.of(32278L), // Fav dir: Matt Reeves
                List.of(414906L), // Fav movies: The Batman
                List.of(27L) // Disliked genres: Horror
        );
    }

    @After
    public void tearDown() throws SQLException {
        if (accountId > 0) {
            // Erases all evidence of questionable movie taste jokes
            questionnairePersistence.deleteQuestionnaire(accountId);

            // Gives the test acc its end credits
            String dbPath = context.getDatabasePath("app.db").getAbsolutePath();
            String sql = "DELETE FROM accounts WHERE id = ?;";

            try (Connection conn = DriverManager.getConnection("jdbc:sqldroid:" + dbPath);
                 PreparedStatement prepStatement = conn.prepareStatement(sql)) {

                prepStatement.setLong(1, accountId);
                prepStatement.executeUpdate();
            }
        }
    }

    @Test
    public void submitQuestionnaire_shouldSaveResponses_whenInputValid() {
        // The critic makes their movie taste official
        questionnaireService.submitQuestionnaire(questionnaire);
        UserQuestionnaire result = questionnaireService.getQuestionnaire(accountId);

        assertNotNull("The questionnaire should not disappear like a movie plot hole", result);
        assertQuestionnaireEquals(questionnaire, result);
    }

    @Test
    public void submitQuestionnaire_shouldThrowException_whenQuestionnaireExists() {
        // Nobody asked for a questionnaire sequel
        questionnaireService.submitQuestionnaire(questionnaire);

        assertThrows(QuestionnaireAlrdyExistException.class,
                () -> questionnaireService.submitQuestionnaire(questionnaire));
    }

    @Test
    public void submitQuestionnaire_shouldThrowException_whenQuestionnaireNull() {
        // User submits absolutely nothing
        assertThrows(InvalidQuestionnaireException.class,
                () -> questionnaireService.submitQuestionnaire(null));
    }

    @Test
    public void submitQuestionnaire_shouldThrowException_whenAccountIdInvalid() {
        // Even a ghost needs a valid acc id
        UserQuestionnaire invalid = new UserQuestionnaire(
                -1L,
                List.of(28L),
                List.of(),
                List.of(),
                List.of(),
                List.of()
        );

        assertThrows(InvalidQuestionnaireException.class,
                () -> questionnaireService.submitQuestionnaire(invalid));
    }

    @Test
    public void submitQuestionnaire_shouldThrowException_whenTmdbIdInvalid() {
        // Movie taste so obscure even the id is invalid
        UserQuestionnaire invalid = new UserQuestionnaire(
                accountId,
                List.of(-1L),
                List.of(),
                List.of(),
                List.of(),
                List.of()
        );

        assertThrows(InvalidQuestionnaireException.class,
                () -> questionnaireService.submitQuestionnaire(invalid));
    }

    @Test
    public void submitQuestionnaire_shouldThrowException_whenPreferencesDuplicate() {
        // User loves action so much they select it twice
        UserQuestionnaire invalid = new UserQuestionnaire(
                accountId,
                List.of(28L, 28L),
                List.of(),
                List.of(),
                List.of(),
                List.of()
        );
        assertThrows(InvalidQuestionnaireException.class,
                () -> questionnaireService.submitQuestionnaire(invalid));
    }

    @Test
    public void submitQuestionnaire_shouldThrowException_whenGenrePreferencesConflict() {
        // User loves action until the explosions start
        UserQuestionnaire invalid = new UserQuestionnaire(
                accountId,
                List.of(28L),
                List.of(),
                List.of(),
                List.of(),
                List.of(28L)
        );

        assertThrows(InvalidQuestionnaireException.class,
                () -> questionnaireService.submitQuestionnaire(invalid));
    }

    @Test
    public void submitQuestionnaire_shouldSaveQuestionnaire_whenResponsesEmpty() {
        // User cant decide what to watch as usual which is why we created our own version of tmdb
        UserQuestionnaire empty = new UserQuestionnaire(
                accountId,
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of()
        );

        questionnaireService.submitQuestionnaire(empty);
        UserQuestionnaire result = questionnaireService.getQuestionnaire(accountId);
        assertNotNull("The questionnaire should not disappear like a movie plot hole", result);
        assertQuestionnaireEquals(empty, result);
    }

    @Test
    public void getQuestionnaire_shouldReturnCorrectValues_whenQuestionnaireExists() {
        questionnaireService.submitQuestionnaire(questionnaire);

        UserQuestionnaire result = questionnaireService.getQuestionnaire(accountId);
        assertNotNull("The questionnaire should not disappear like a movie plot hole", result);
        assertQuestionnaireEquals(questionnaire, result);
    }

    @Test
    public void getQuestionnaire_shouldReturnNull_whenQuestionnaireNotFound() {
        assertNull(questionnaireService.getQuestionnaire(accountId));
    }

    @Test
    public void updateQuestionnaire_shouldReplaceResponses_whenInputValid() {
        questionnaireService.submitQuestionnaire(questionnaire);

        // The critic enters their serious film phase
        UserQuestionnaire updated = new UserQuestionnaire(
                accountId,
                List.of(18L),
                List.of(6193L),
                List.of(138L),
                List.of(27205L),
                List.of(35L)
        );

        questionnaireService.updateQuestionnaire(updated);
        UserQuestionnaire result = questionnaireService.getQuestionnaire(accountId);
        assertNotNull("The questionnaire should not disappear like a movie plot hole", result);
        assertQuestionnaireEquals(updated, result);
    }

    @Test
    public void updateQuestionnaire_shouldThrowException_whenQuestionnaireNotFound() {
        assertThrows(QuestionnaireNotFoundException.class,
                () -> questionnaireService.updateQuestionnaire(questionnaire));
    }

    @Test
    public void deleteQuestionnaire_shouldRemoveResponses_whenQuestionnaireExists() {
        // Deletes questionable movie taste from history
        questionnaireService.submitQuestionnaire(questionnaire);
        questionnaireService.deleteQuestionnaire(accountId);

        assertNull(questionnaireService.getQuestionnaire(accountId));
        assertFalse("The questionnaire should not have a surprise sequel", questionnaireService.hasCompletedQuestionnaire(accountId));
    }

    @Test
    public void hasCompletedQuestionnaire_shouldReturnTrue_whenQuestionnaireExists() {
        questionnaireService.submitQuestionnaire(questionnaire);
        assertTrue(questionnaireService.hasCompletedQuestionnaire(accountId));
    }

    @Test
    public void hasCompletedQuestionnaire_shouldReturnFalse_whenQuestionnaireNotFound() {
        assertFalse("The questionnaire should not have a surprise sequel", questionnaireService.hasCompletedQuestionnaire(accountId));
    }

    @Test
    public void saveQuestionnaire_shouldSaveResponses_whenInputValid() {
        // Goes straight to the db w/o the middleman
        questionnairePersistence.saveQuestionnaire(questionnaire);

        UserQuestionnaire result = questionnairePersistence.getQuestionnaire(accountId);
        assertNotNull("The questionnaire should not disappear like a movie plot hole", result);
        assertQuestionnaireEquals(questionnaire, result);
    }

    // Checks if the db remembers the user movie taste
    private void assertQuestionnaireEquals(UserQuestionnaire expected, UserQuestionnaire actual) {
        assertEquals(expected.getAccountId(), actual.getAccountId());
        assertEquals(expected.getFavouriteGenreIds(), actual.getFavouriteGenreIds());
        assertEquals(expected.getFavouriteActorIds(), actual.getFavouriteActorIds());
        assertEquals(expected.getFavouriteDirectorIds(), actual.getFavouriteDirectorIds());
        assertEquals(expected.getFavouriteMovieIds(), actual.getFavouriteMovieIds());
        assertEquals(expected.getDislikedGenreIds(), actual.getDislikedGenreIds());
    }
}