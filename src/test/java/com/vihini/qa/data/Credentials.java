package com.vihini.qa.data;

/** A username/password pair. toString() hides the password so it never appears in logs or reports. */
public record Credentials(String username, String password) {

    @Override
    public String toString() {
        return "Credentials[username=" + username + ", password=****]";
    }
}
