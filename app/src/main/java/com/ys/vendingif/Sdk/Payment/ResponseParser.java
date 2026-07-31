package com.ys.vendingif.Sdk.Payment;

public class ResponseParser {
    public static PaymentResponse parse(String raw) {

        PaymentResponse payment = new PaymentResponse();

        if (raw == null)
            return payment;

        String[] lines = raw.split("\\r?\\n");

        for (String line : lines) {

            if (!line.contains("="))
                continue;

            String[] pair = line.split("=", 2);

            String key = pair[0].trim();

            String value = pair[1].trim();

            switch (key) {

                case "RESPONSECODE":
                    payment.responseCode = value;
                    payment.approved = "00".equals(value);
                    break;

                case "RESPONSE":
                    payment.response = value;
                    break;

                case "RRNNO":
                    payment.rrn = value;
                    break;

                case "AUTHCODE":
                    payment.auth = value;
                    break;

                case "INVOICENO":
                    payment.invoice = value;
                    break;

                case "CARDNO":
                    payment.cardNo = value;
                    break;

                case "CARDBRAND":
                    payment.cardBrand = value;
                    break;

                case "TXNAMOUNT":
                    payment.amount = value;
                    break;

                case "TID":
                    payment.tid = value;
                    break;

                case "MID":
                    payment.mid = value;
                    break;

            }

        }

        return payment;

    }

}
