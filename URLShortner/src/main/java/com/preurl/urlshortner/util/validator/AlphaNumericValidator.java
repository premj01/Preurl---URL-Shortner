package com.preurl.urlshortner.util.validator;

import java.util.regex.Pattern;

public class AlphaNumericValidator {
    private static final Pattern VALID_URL_PATTERN = Pattern.compile("^[\\w-]+$");

    public static boolean validate(String shortUrl) {
        return shortUrl != null && VALID_URL_PATTERN.matcher(shortUrl).matches();
    }

}
