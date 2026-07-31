package com.ys.vendingif.Sdk.Payment;
import android.serialport.SerialPort;
import android.util.Log;


import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
public class KeenuSerialManager {
    private static final String TAG = "LOOP";

    private static final int BAUD_RATE = 115200;
    private static final int TIMEOUT = 120000;

    private SerialPort serialPort;
    private InputStream inputStream;
    private OutputStream outputStream;

    public KeenuSerialManager() {
    }

    public boolean connect(String serialPath) {
        try {

            serialPort = new SerialPort(
                    new File(serialPath),
                    BAUD_RATE,
                    8,
                    2,
                    1
            );

            inputStream = serialPort.getInputStream();
            outputStream = serialPort.getOutputStream();

            Log.d(TAG, "Connected");

            return true;

        } catch (Exception e) {

            Log.e(TAG, e.getMessage());

            return false;
        }
    }

    public String echo() throws Exception {

        return send("0800000000000000000");

    }
    public String sale(double amount) throws Exception {

        long amountMinor = Math.round(amount * 100);

        String cmd = String.format(
                Locale.US,
                "020000%012d",
                amountMinor
        );

        return send(cmd);

    }

    private String send(String command) throws Exception {

        Log.d(TAG, "TX : " + command);

        outputStream.write(command.getBytes(StandardCharsets.US_ASCII));
        outputStream.flush();

        StringBuilder builder = new StringBuilder();

        byte[] buffer = new byte[512];

        long start = System.currentTimeMillis();

        while (System.currentTimeMillis() - start < TIMEOUT) {

            if (inputStream.available() > 0) {

                int len = inputStream.read(buffer);

                if (len > 0) {

                    String part = new String(
                            buffer,
                            0,
                            len,
                            StandardCharsets.US_ASCII
                    );

                    Log.d(TAG, "RX : " + part);

                    builder.append(part);

                    if (builder.toString().contains("----END----")) {

                        break;

                    }

                }

            }

            Thread.sleep(20);

        }

        return builder.toString();

    }

    public boolean isPaymentSuccess(String response) {
        return response != null && response.contains("RESPONSECODE=00");
    }

    public void close() {
        try {
            if (inputStream != null) inputStream.close();
            if (outputStream != null) outputStream.close();
            if (serialPort != null) serialPort.close();

            inputStream = null;
            outputStream = null;
            serialPort = null;

        } catch (Exception e) {
            Log.e("KEENU", "Serial close error: " + e.getMessage());
        }
    }

}
