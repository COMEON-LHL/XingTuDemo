package com.example.mydemo.data.database;

import androidx.annotation.NonNull;

/**
 * Simple value object that represents the persisted user profile row.
 */
public class UserAccount {
    private final long id;
    private final String username;
    private final String displayName;
    private final String signature;

    public UserAccount(long id, @NonNull String username, @NonNull String displayName, @NonNull String signature) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.signature = signature;
    }

    public long getId() {
        return id;
    }

    @NonNull
    public String getUsername() {
        return username;
    }

    @NonNull
    public String getDisplayName() {
        return displayName;
    }

    @NonNull
    public String getSignature() {
        return signature;
    }
}
