package com.parcelmanagement.auth.entity;

/**
 * Application roles. Stored as a STRING in the {@code users.role} column.
 * New self-registered users always receive {@link #CUSTOMER}; elevated roles
 * are provisioned out-of-band.
 */
public enum Role {
    CUSTOMER,
    STAFF,
    ADMIN
}
