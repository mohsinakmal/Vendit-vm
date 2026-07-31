package com.ys.vendingif.Keenu;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public class LoopCommandBuilder {

    private static final String DEFAULT_PPP = "000";
    private static final int COMMAND_LENGTH = 19;

    private LoopCommandBuilder() {
    }

    /**
     * SALE format:
     * MTI(0200) + PPP(3) + AMOUNT_MINOR(12)
     *
     * Example:
     * PKR 90.00 -> 0200000000000009000
     */
    public static String buildSale(BigDecimal amount) {
        return buildSale(DEFAULT_PPP, amount);
    }

    public static String buildSale(String ppp, BigDecimal amount) {
        validatePpp(ppp);

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Sale amount must be greater than zero.");
        }

        BigDecimal minorUnitsDecimal = amount.setScale(2, RoundingMode.HALF_UP).movePointRight(2);

        long minorUnits;

        try {
            minorUnits = minorUnitsDecimal.longValueExact();
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Sale amount is too large or has an invalid decimal value.", exception);
        }

        String amountField = String.format(Locale.US, "%012d", minorUnits);

        if (amountField.length() > 12) {
            throw new IllegalArgumentException("Sale amount exceeds the supported 12-digit minor-unit field.");
        }

        return validateCommand("0200" + ppp + amountField);
    }

    /**
     * VOID format:
     * MTI(0400) + PPP(3) + INVOICE(6) + FILLER(000000)
     */
    public static String buildVoid(String invoiceNumber) {
        return buildVoid(DEFAULT_PPP, invoiceNumber);
    }

    public static String buildVoid(String ppp, String invoiceNumber) {
        validatePpp(ppp);

        if (invoiceNumber == null || !invoiceNumber.matches("\\d{1,6}")) {
            throw new IllegalArgumentException("Invoice number must contain between 1 and 6 numeric digits.");
        }

        long invoiceValue = Long.parseLong(invoiceNumber);
        String invoiceField = String.format(Locale.US, "%06d", invoiceValue);

        return validateCommand("0400" + ppp + invoiceField + "000000");
    }

    /**
     * ECHO format:
     * MTI(0800) + PPP(3) + COUNTER(12)
     */
    public static String buildEcho(long counter) {
        return buildEcho(DEFAULT_PPP, counter);
    }

    public static String buildEcho(String ppp, long counter) {
        validatePpp(ppp);

        if (counter < 0 || counter > 999_999_999_999L) {
            throw new IllegalArgumentException("Echo counter must be between 0 and 999999999999.");
        }

        String counterField = String.format(Locale.US, "%012d", counter);
        return validateCommand("0800" + ppp + counterField);
    }

    private static void validatePpp(String ppp) {
        if (ppp == null || !ppp.matches("\\d{3}")) {
            throw new IllegalArgumentException("Payment Processing Profile must contain exactly 3 digits.");
        }
    }

    private static String validateCommand(String command) {
        if (command.length() != COMMAND_LENGTH) {
            throw new IllegalStateException("Loop command must contain exactly 19 characters. Actual length: " + command.length());
        }

        if (!command.matches("\\d{19}")) {
            throw new IllegalStateException("Loop command must contain numeric characters only.");
        }

        return command;
    }
}
