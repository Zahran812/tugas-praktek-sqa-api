package com.dikahadir.api.utils;

/**
 * Generates isolated, predictable test data.
 *
 * <p>Every generated name carries the {@code AUTO_SIT_} prefix and a unique suffix so that
 * created records are unmistakably owned by the automation suite and can be cleaned up.</p>
 */
public final class TestDataFactory {

    public static final String PREFIX = "AUTO_SIT_";

    private TestDataFactory() {
    }

    public static String uniqueName(String label) {
        return PREFIX + label + "_" + DateUtils.uniqueSuffix();
    }

    public static String divisionName() {
        return uniqueName("DIV");
    }

    public static String scheduleName() {
        return uniqueName("SCH");
    }

    /**
     * Minimal valid JPEG placeholder encoded as a data URI, used for clock-in payloads.
     * It intentionally stays tiny so that attachments and logs remain readable.
     */
    public static String selfieDataUri() {
        return "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQEAYABgAAD/2wBDAAgGBgcGBQgHBwcJCQgKDBQNDAsL"
                + "DBkSEw8UHRofHh0aHBwgJC4nICIsIxwcKDcpLDAxNDQ0Hyc5PTgyPC4zNDL/wAARCAABAAEDASIA"
                + "AhEBAxEB/8QAHwAAAQUBAQEBAQEAAAAAAAAAAAECAwQFBgcICQoL/8QAtRAAAgEDAwIEAwUFBAQA"
                + "AAF9AQIDAAQRBRIhMUEGE1FhByJxFDKBkaEII0KxwRVS0fAkM2JyggkKFhcYGRolJicoKSo0NTY3"
                + "ODk6Q0RFRkdISUpTVFVWV1hZWmNkZWZnaGlqc3R1dnd4eXqDhIWGh4iJipKTlJWWl5iZmqKjpKWm"
                + "p6ipqrKztLW2t7i5usLDxMXGx8jJytLT1NXW19jZ2uHi4+Tl5ufo6erx8vP09fb3+Pn6/8QAHwEA"
                + "AwEBAQEBAQEBAQAAAAAAAAECAwQFBgcICQoL/8QAtREAAgECBAQDBAcFBAQAAQJ3AAECAxEEBSEx"
                + "BhJBUQdhcRMiMoEIFEKRobHBCSMzUvAVYnLRChYkNOEl8RcYGRomJygpKjU2Nzg5OkNERUZHSElK"
                + "U1RVVldYWVpjZGVmZ2hpanN0dXZ3eHl6goOEhYaHiImKkpOUlZaXmJmaoqOkpaanqKmqsrO0tba3"
                + "uLm6wsPExcbHyMnK0tPU1dbX2Nna4uPk5ebn6Onq8vP09fb3+Pn6/9oADAMBAAIRAxEAPwD3+iii"
                + "gD//2Q==";
    }
}
