package com.ys.vendingif.Helper;

import android.os.Build;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.RequiresApi;

import java.io.DataOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Random;

public class CommonUtils {

    @RequiresApi(api = Build.VERSION_CODES.O)
    public static String getDateISO() {
        ZonedDateTime utcDateTime = ZonedDateTime.now(ZoneOffset.UTC);
        DateTimeFormatter formatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
        Log.d("umar lis ", " ISO format " + utcDateTime.format(formatter).toString());
        return utcDateTime.format(formatter);
    }

    public static String getDate() {
        DateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        String date = df.format(Calendar.getInstance().getTime());
        return date;
    }

    public static String getTodayDate() {
        DateFormat df = new SimpleDateFormat("EEE, d MMM yyyy");
        String date = df.format(Calendar.getInstance().getTime());
        return date;
    }

    public static String getTodayTime() {
        DateFormat df = new SimpleDateFormat("hh:mm a");
        String date = df.format(Calendar.getInstance().getTime());
        return date;
    }

    public static String getDateForProducts(){
        DateFormat df = new SimpleDateFormat("HH:mm:SS");
        String date = df.format(Calendar.getInstance().getTime());
        return date;
    }

    public static String getDateTransaction() {
        DateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
        String date = df.format(Calendar.getInstance().getTime());
        return date;
    }

    public static String getDateToday() {
        DateFormat df = new SimpleDateFormat("EEE, d MMM yyyy HH:mm:ss aaa");
        String date = df.format(Calendar.getInstance().getTime());
        return date;
    }

//    public static String formatTwoDecimal(double value) {
//        return String.format("%,.2f", value);
//    }

    public static String formatTwoDecimal(double value) {
//        return String.format("%,.2f", value);
        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(2, RoundingMode.DOWN); //truncate don't round
        return  bd.toPlainString();
    }

    public static String formatWithoutDecimal(double value) {
        return String.format("%,.0f", value);
    }

    public static void appendToPinTextForLoyalty(String value, TextView textView) {
        // Get current text
        Log.d("MyApp","value "+value);
        String currentText = textView.getText().toString();

        // Strip current text of non-numeric characters to get the raw number
        String rawNumber = currentText.replaceAll("[^\\d]", "");

        // Add the new value to the raw number
        rawNumber += value;

        // Ensure we keep it limited to 11 digits (+1 and 10 digits of phone number)
        if (rawNumber.length() > 11) {
            rawNumber = rawNumber.substring(0, 11);
        }

        // Now, format the number
        String formattedNumber = formatPhoneNumber(rawNumber);

        // Set the formatted number back to the TextView
        textView.setText(formattedNumber);
    }


    public static String formatPhoneNumber(String rawNumber) {
        // Only add "1" if the rawNumber doesn't start with "1" and has less than 10 digits
        if (!rawNumber.startsWith("1") && rawNumber.length() <= 10) {
            rawNumber = "1" + rawNumber;
        }

        StringBuilder formatted = new StringBuilder("+");

        // Add the country code
        formatted.append(rawNumber.substring(0, 1));

        // Format for 3-3-4 digits
        if (rawNumber.length() >= 2) {
            formatted.append("-").append(rawNumber.substring(1, Math.min(4, rawNumber.length())));
        }

        if (rawNumber.length() >= 5) {
            formatted.append("-").append(rawNumber.substring(4, Math.min(7, rawNumber.length())));
        }

        if (rawNumber.length() >= 8) {
            formatted.append("-").append(rawNumber.substring(7, Math.min(11, rawNumber.length())));
        }

        return formatted.toString();
    }
    public static int hide_system_bars(View view) {
        return view.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | view.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | view.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | view.SYSTEM_UI_FLAG_FULLSCREEN
                | view.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
    }

    public static String getErrorMessageForStatusCode(int statusCode) {
        switch (statusCode) {
            case 400:
                return "Invalid request. Please check your input.";
            case 401:
                return "Unauthorized. Please log in again.";
            case 403:
                return "You don’t have permission to perform this action.";
            case 404:
                return "Requested resource not found.";
            case 500:
                return "Server error. Please try again later.";
            default:
                return "An unexpected error occurred.";
        }
    }

    public static String getSequenceNo(){
        long sequenceNo = 0;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            sequenceNo = Instant.now().toEpochMilli();
        }
        return String.valueOf(sequenceNo);
    }

    public static void appendToPinTextForVerifyAge(String value, TextView textView, StringBuilder pinInput) {
        if (value.equals("C")) {
            if (pinInput.length() > 0) {
                pinInput.deleteCharAt(pinInput.length() - 1);
            }
        } else {
            if (pinInput.length() == 2 || pinInput.length() == 5) {
                pinInput.append("/");
            }
            pinInput.append(value);
        }
        if (pinInput.length() > 2 && pinInput.charAt(2) != '-') {
            pinInput.insert(2, '/');
        }
        if (pinInput.length() > 5 && pinInput.charAt(5) != '-') {
            pinInput.insert(5, '/');
        }
        textView.setText(pinInput.toString());
    }


    public static String getInvoiceNo(){
        int randomSuffix1 = new Random().nextInt(9000) + 1000; // Generates number from 1000 to 9999
        int randomSuffix2 = new Random().nextInt(900000) + 100000;
        String finalInvoiceNo = randomSuffix1 + "-" + randomSuffix2;
        return finalInvoiceNo;
    }

    public static void restartVM() {
        try {
            Process process = Runtime.getRuntime().exec("su");
            DataOutputStream os = new DataOutputStream(process.getOutputStream());
            os.writeBytes("reboot\n");
            os.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}
