package com.example.campus_lost_and_found_backend.util;

public class MatchUtil {

    // ✨ Basic text similarity calculator (using cosine-like logic)
    public static double similarity(String a, String b) {
        if (a == null || b == null || a.isEmpty() || b.isEmpty()) return 0.0;

        a = a.toLowerCase();
        b = b.toLowerCase();

        // Split into words and count overlap
        String[] wordsA = a.split("\\s+");
        String[] wordsB = b.split("\\s+");

        int matches = 0;
        for (String wa : wordsA) {
            for (String wb : wordsB) {
                if (wa.equals(wb)) {
                    matches++;
                    break;
                }
            }
        }

        double total = (wordsA.length + wordsB.length) / 2.0;
        return matches / total; // normalized between 0 and 1
    }
}