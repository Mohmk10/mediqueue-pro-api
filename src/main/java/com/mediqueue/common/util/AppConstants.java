package com.mediqueue.common.util;

import lombok.experimental.UtilityClass;

@UtilityClass
public class AppConstants {

    public static final String API_VERSION = "v1";
    public static final String API_BASE_PATH = "/api/" + API_VERSION;

    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;
    public static final String DEFAULT_SORT_DIRECTION = "ASC";

    public static final int DEFAULT_CONSULTATION_DURATION_MINUTES = 30;
    public static final int MIN_CONSULTATION_DURATION_MINUTES = 10;
    public static final int MAX_CONSULTATION_DURATION_MINUTES = 120;

    public static final int ACCESS_TOKEN_EXPIRATION_MINUTES = 15;
    public static final int REFRESH_TOKEN_EXPIRATION_DAYS = 7;
    public static final int PASSWORD_RESET_TOKEN_EXPIRATION_HOURS = 24;
    public static final int EMAIL_VERIFICATION_TOKEN_EXPIRATION_HOURS = 48;
    public static final int OTP_EXPIRATION_MINUTES = 5;

    public static final int REMINDER_48H_HOURS = 48;
    public static final int REMINDER_24H_HOURS = 24;
    public static final int REMINDER_2H_HOURS = 2;

    public static final int WAITLIST_RESPONSE_TIMEOUT_MINUTES = 30;

    public static final int MIN_APPOINTMENT_ADVANCE_HOURS = 2;
    public static final int MAX_APPOINTMENT_ADVANCE_DAYS = 90;

    public static final int MAX_NO_SHOWS_BEFORE_WARNING = 2;
    public static final int MAX_NO_SHOWS_BEFORE_BLOCK = 3;

    public static final double HIGH_RISK_NOSHOW_THRESHOLD = 0.7;
    public static final double MEDIUM_RISK_NOSHOW_THRESHOLD = 0.4;

    public static final int QUEUE_REFRESH_INTERVAL_SECONDS = 30;

    public static final int MAX_FILE_SIZE_MB = 10;
    public static final String[] ALLOWED_FILE_EXTENSIONS = {
        "pdf", "jpg", "jpeg", "png", "doc", "docx"
    };

    public static final String DEFAULT_TIMEZONE = "Africa/Dakar";

}
