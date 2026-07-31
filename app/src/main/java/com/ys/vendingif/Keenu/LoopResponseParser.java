package com.ys.vendingif.Keenu;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class LoopResponseParser {

    public static final String START_MARKER = "----START----";
    public static final String END_MARKER = "----END----";

    private LoopResponseParser() {}

    public static LoopTransactionResponse parseTransactionResponse(String rawResponse) {
        if (rawResponse == null || rawResponse.trim().isEmpty()) {
            throw new IllegalArgumentException("Response is empty.");
        }

        String normalized = normalizeLineEndings(rawResponse).trim();

        int startIndex = normalized.indexOf(START_MARKER);
        int endIndex = normalized.indexOf(END_MARKER);

        if (startIndex < 0 || endIndex < 0 || endIndex <= startIndex) {
            throw new IllegalArgumentException("Response does not contain complete START and END markers.");
        }

        String body = normalized.substring(startIndex + START_MARKER.length(), endIndex).trim();

        String[] lines = body.split("\n");

        if (lines.length == 0 || lines[0].trim().isEmpty()) {
            throw new IllegalArgumentException("Response does not contain a transaction type.");
        }

        String transactionType = lines[0].trim().toUpperCase(Locale.US);

        Map<String, String> fields = new LinkedHashMap<>();

        for (int index = 1; index < lines.length; index++) {
            String line = lines[index].trim();

            if (line.isEmpty()) {
                continue;
            }

            int separatorIndex = line.indexOf('=');

            if (separatorIndex < 0) {
                continue;
            }

            String key = line.substring(0, separatorIndex).trim().toUpperCase(Locale.US);

            String value = line.substring(separatorIndex + 1).trim();
            fields.put(key, value);
        }

        return new LoopTransactionResponse(transactionType, fields, normalized);
    }

    public static boolean isEchoResponse(String response) {
        if (response == null) {
            return false;
        }

        String normalized = response.replace("\r", "").replace("\n", "").trim();

        return normalized.matches("0800\\d{15}");
    }

    /**
     * The integration document says responses are returned in hex format,
     * while its examples show readable text.
     *
     * This helper handles a terminal that sends ASCII text represented as
     * hexadecimal characters, such as:
     *
     * 2D2D2D2D53544152542D2D2D2D...
     */
    public static String decodeHexAsciiIfRequired(String value) {
        if (value == null) {
            return "";
        }

        String compact = value.replace(" ", "").replace("\r", "").replace("\n", "").trim();

        if (compact.length() < 2 || compact.length() % 2 != 0 || !compact.matches("[0-9A-Fa-f]+")) {
            return value;
        }

        byte[] bytes = new byte[compact.length() / 2];

        try {
            for (int index = 0; index < compact.length(); index += 2) {
                bytes[index / 2] = (byte) Integer.parseInt(compact.substring(index, index + 2), 16);
            }

            String decoded = new String(bytes, StandardCharsets.UTF_8);

            if (decoded.contains(START_MARKER) || decoded.contains(END_MARKER) || decoded.startsWith("0800")) {
                return decoded;
            }
        } catch (RuntimeException ignored) {
            // Return the original value below.
        }

        return value;
    }

    private static String normalizeLineEndings(String value) {
        return value.replace("\r\n", "\n").replace('\r', '\n');
    }
}
