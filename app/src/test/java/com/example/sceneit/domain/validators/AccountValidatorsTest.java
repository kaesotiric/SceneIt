package com.example.sceneit.domain.validators;

import static org.junit.Assert.*;

import com.example.sceneit.domain.AccountValidationException;

import org.junit.Test;

public class AccountValidatorsTest {

    @Test
    public void validateUsername_shouldAcceptValidUsername(){
        // if no exception thrown, passes the test, since there are no return values
        AccountValidators.validateUsername("username123");
        AccountValidators.validateUsername("UsErNaMe123");
        AccountValidators.validateUsername("1UsERN4mE_23");
        AccountValidators.validateUsername("username-123");
        AccountValidators.validateUsername("!username123!");
        AccountValidators.validateUsername("us*rn#me123");
        AccountValidators.validateUsername("120_123-034");
    }

    @Test
    public void validateUsername_shouldRejectEmptyUsername(){
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername(null));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername(""));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("  "));
    }

    @Test
    public void validateNickname_shouldAcceptValidNickname() {
        // if no exception thrown, passes the test, since there are no return values
        AccountValidators.validateNickname("nickname123");
        AccountValidators.validateNickname("nickname_123");
        AccountValidators.validateNickname("NiCknAmE123");
        AccountValidators.validateNickname("123NICKNAME");
        AccountValidators.validateNickname("#_32_32432#19_");
    }

    @Test
    public void validateNickname_shouldRejectEmptyNickname(){
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname(null));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname(""));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("   "));
    }

    @Test
    public void validatePasswordRaw_shouldAcceptValidPassword(){
        // if no exception thrown, passes the test, since there are no return values
        AccountValidators.validatePasswordRaw("PaSsWoRd123$");
        AccountValidators.validatePasswordRaw("Password123");
        AccountValidators.validatePasswordRaw("PASSWORD0123");
        AccountValidators.validatePasswordRaw("12_Pass03_Word_56");
    }

    @Test
    public void validatePasswordRaw_shouldRejectEmptyPassword(){
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw(null));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw(""));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("   "));
    }

    @Test
    public void validateUsername_shouldRejectIllegalChars()
    {
        //There are a LOT of cases. Have to check a lot of things
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("User Name123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("User  Name123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("Username(123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername(")UserName123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("Us{er Name123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("User Name123}"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("User'Name123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("User\"Name123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("UserName@23"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("Use`rName123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("UserNam/e123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("Userna;me123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("U\\serName123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("User Name12:3"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("User,Name123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("UserNa[[me123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("UserName]3"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("USER,NAME"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername(".UserNa..me123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("Us==erName123"));
    }

    @Test
    public void validateNickname_shouldRejectIllegalChars()
    {
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("Nick Name123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("Nick  Name123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("Nickname(123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname(")NickName123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("Ni{ck Name123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("Nick Name123}"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("Nick'Name123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("niCk\"Name123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("NIcKName@23"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("nikkc`kName123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("NICNam/e123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("nockNa;me123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("U\\niName123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("ksad Name12:3"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("Nick,Name123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("nICKKNa[[me123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("ickName]3"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("ni,NAME"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname(".nNa..me123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("==Name123"));
    }

    @Test
    public void validatePassword_shouldRejectIllegalChars()
    {
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("Pass 123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("Pass  123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("Pa2ss(123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("Pass12)3"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("Pa2s{s123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("Pass12}3"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw(".Pa2ss123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("Pas\\s123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("Pa/ss123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("Pass212,3"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("Pa[ss123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("Pass123]"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("Pas22s`123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("P'oz3s123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("Pass\"123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("Pa=2ss123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("Pas2s1:23"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw(";Pas2s123;"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("P@s32s123"));

    }

    @Test
    public void validateUsername_shouldRejectShortUsername()
    {
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("a".repeat(AccountValidators.MIN_USER_CHAR_LIMIT - 1)));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("hel"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("1+"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername(""));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername(" "));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("   "));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("l0l"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("_!_"));
    }

    @Test
    public void validateUsername_shouldRejectLongUsername()
    {
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("a".repeat(AccountValidators.MAX_USER_CHAR_LIMIT + 1)));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("1".repeat(Integer.MAX_VALUE)));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("TheGreatestUserInAllTheLand1234"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("                                             "));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("!sadsdoasdpaojfepojfpw!!_2313"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateUsername("DjS2dswqe221dsdqcd+1"));
    }

    @Test
    public void validatePassword_shouldRejectShortPassword()
    {
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw(""));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("  "));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("      "));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("Pass123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("-lock1-"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("PaSsWrD1"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("102930"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("a".repeat(AccountValidators.PASS_MIN_CHARS-1)));
    }

    @Test
    public void validatePassword_shouldRejectLongPassword()
    {
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("a".repeat(AccountValidators.PASS_MAX_CHARS+1)));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("1".repeat(Integer.MAX_VALUE)));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("adsjapsfjpjrpewnfpiwefp"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("123123123123123123123123"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("_123dfsdfq!fdredpasfkd=213"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validatePasswordRaw("AVerySecurePasswordTheGreatestInAllTheLandActuallyHehehehehe1234"));
    }

    @Test
    public void validateNickname_shouldRejectLongNickname()
    {
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("a".repeat(AccountValidators.MAX_NICKNAME_CHARS + 1)));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("1".repeat(Integer.MAX_VALUE)));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("TheGreatestUserInAllTheLand123412"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("                                             "));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("!sadsdoasdpaojfepojfpw!!_23132"));
        assertThrows(AccountValidationException.class, () -> AccountValidators.validateNickname("DjS2dswqe221dsdqcd321+1"));
    }


}
