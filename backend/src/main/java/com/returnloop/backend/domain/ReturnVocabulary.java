package com.returnloop.backend.domain;

import java.util.Set;

/**
 * Controlled vocabularies for the free-text categorical fields on a
 * {@link ReturnRecord}. Kept as validated strings rather than Java enums or
 * database enums so new values can be agreed and added during early
 * development without a schema migration; see docs/architecture.md.
 */
public final class ReturnVocabulary {

    public static final Set<String> RETURN_REASONS = Set.of(
            "Damaged on Arrival", "Faulty Product", "Incorrect Item", "Late Delivery",
            "Missing Parts", "No Longer Needed", "Not as Described", "Wrong Size");

    public static final Set<String> SALES_CHANNELS = Set.of(
            "Click & Collect", "In Store", "Marketplace", "Online");

    public static final Set<String> RETURN_STATUSES = Set.of(
            "Approved", "Closed", "Inspection Complete", "Received", "Recycled",
            "Refunded", "Rejected", "Repair Required", "Requested", "Resale Approved",
            "Restock Approved");

    public static final Set<String> CONDITION_GRADES = Set.of(
            "Damaged", "Fair", "Faulty", "Good", "Incomplete", "Like New", "Sealed");

    public static final Set<String> PACKAGING_CONDITIONS = Set.of(
            "Damaged", "Intact", "Missing", "Opened");

    public static final Set<String> FUNCTIONAL_TESTS = Set.of(
            "Fail", "Not Required", "Pass", "Pending");

    public static final Set<String> DISPOSITION_ROUTES = Set.of(
            "Parts Recovery", "Recycle", "Repair", "Resale", "Restock");

    public static final Set<String> APPROVAL_STATUSES = Set.of(
            "Approved", "Pending", "Rejected");

    /** Status assigned to a return record created via intake, before review. */
    public static final String INITIAL_RETURN_STATUS = "Requested";

    /** Approval status assigned to a return record created via intake, before review. */
    public static final String INITIAL_APPROVAL_STATUS = "Pending";

    /** A return still "Pending" this many days after request_date counts as aging. */
    public static final int PENDING_AGING_THRESHOLD_DAYS = 7;

    private ReturnVocabulary() {
    }

    public static boolean contains(Set<String> allowedValues, String value) {
        if (value == null) {
            return false;
        }
        return allowedValues.stream().anyMatch(allowed -> allowed.equalsIgnoreCase(value));
    }
}
