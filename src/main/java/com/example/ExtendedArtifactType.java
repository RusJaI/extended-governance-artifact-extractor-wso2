package com.example;
import java.util.Locale;

/**
 * Enum class to represent the artifact types of a ruleset
 */
public enum ExtendedArtifactType {
    REST_API,
    ASYNC_API;

    public static ExtendedArtifactType fromString(String text) {
        try {
            return ExtendedArtifactType.valueOf(text.toUpperCase(Locale.ENGLISH));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}


