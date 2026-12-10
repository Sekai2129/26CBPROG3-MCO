package com.anny.security;

public class PasswordHasherTest {

    public static void main(String[] args) {

        String password = "test123";

        String hashedPassword = PasswordHasher.hash(password);

        System.out.println("Hashed password: " + hashedPassword);

        System.out.println(
                "Correct password: "
                + PasswordHasher.verify(password, hashedPassword)
        );

        System.out.println(
                "Incorrect password: "
                + PasswordHasher.verify("wrong123", hashedPassword)
        );
    }
}
