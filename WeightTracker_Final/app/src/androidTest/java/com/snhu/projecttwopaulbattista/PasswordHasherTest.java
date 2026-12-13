
package com.snhu.projecttwopaulbattista;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class PasswordHasherTest {

    //---Correct Password Test---//

    @Test
    public void correctPasswordIsAccepted() {

        PasswordHasher hasher = new PasswordHasher();

        String storedHash = hasher.hashPassword("TestPassword123");

        assertTrue(hasher.verifyPassword(
                "TestPassword123", storedHash
        ));
    }


    //---Incorrect Password Test---//

    @Test
    public void incorrectPasswordIsRejected() {

        PasswordHasher hasher = new PasswordHasher();

        String storedHash = hasher.hashPassword("TestPassword123");

        assertFalse(hasher.verifyPassword(
                "WrongPassword", storedHash
        ));
    }


    //---Random Salt Test---//

    @Test
    public void identicalPasswordsProduceDifferentHashes() {

        PasswordHasher hasher = new PasswordHasher();

        String firstHash = hasher.hashPassword("TestPassword123");
        String secondHash = hasher.hashPassword("TestPassword123");

        assertNotEquals(firstHash, secondHash);

        assertTrue(hasher.verifyPassword(
                "TestPassword123", firstHash
        ));

        assertTrue(hasher.verifyPassword(
                "TestPassword123", secondHash
        ));
    }


    //---Invalid Stored Hash Test---//

    @Test
    public void invalidStoredHashIsRejected() {

        PasswordHasher hasher = new PasswordHasher();

        assertFalse(hasher.verifyPassword(
                "TestPassword123", "invalidHash"
        ));

        assertFalse(hasher.verifyPassword(
                "TestPassword123", null
        ));
    }


    //---Empty Password Test---//

    @Test(expected = IllegalArgumentException.class)
    public void emptyPasswordIsRejected() {

        PasswordHasher hasher = new PasswordHasher();

        hasher.hashPassword("");
    }
}
