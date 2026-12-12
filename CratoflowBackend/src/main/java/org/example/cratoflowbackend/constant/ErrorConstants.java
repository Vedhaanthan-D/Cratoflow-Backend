package org.example.cratoflowbackend.constant;

public final class ErrorConstants {

    private ErrorConstants() {
    }

    public static final String DUPLICATE_EMAIL =
            "Email already exists";

    public static final String DUPLICATE_UNIQUE_VALUE =
            "Vendor contains a duplicate unique value";

    public static final String VENDOR_NOT_FOUND =
            "Vendor not found: ";

    public static final String INVALID_REMIT_ID =
            "Invalid Remit-to ID: ";

    public static final String INVALID_BANK_ID =
            "Invalid Bank ID: ";

    public static final String DUPLICATE_REMIT_ID =
            "Duplicate Remit-to ID";

    public static final String DUPLICATE_BANK_ID =
            "Duplicate Bank ID";

    public static final String INVALID_REMIT_REFERENCE =
            "Invalid Remit-to reference: ";

    public static final String DUPLICATE_REMIT_REFERENCE =
            "Duplicate Remit-to reference: ";
}
