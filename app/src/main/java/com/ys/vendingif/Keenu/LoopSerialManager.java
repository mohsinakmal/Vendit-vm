package com.ys.vendingif.Keenu;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbManager;
import android.os.Build;

import com.hoho.android.usbserial.driver.UsbSerialDriver;
import com.hoho.android.usbserial.driver.UsbSerialPort;
import com.hoho.android.usbserial.driver.UsbSerialProber;
import com.hoho.android.usbserial.util.SerialInputOutputManager;

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;

public class LoopSerialManager implements SerialInputOutputManager.Listener, Closeable {

    public static final String ACTION_USB_PERMISSION =
            "com.ys.vendingif.Keenu.USB_PERMISSION";

    public static final int WRITE_TIMEOUT_MS = 3_000;

    public final Context context;
    public final UsbManager usbManager;

    public final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    public final Object requestLock = new Object();
    public final ByteArrayOutputStream responseBuffer =
            new ByteArrayOutputStream();

    public UsbSerialPort serialPort;
    public UsbDeviceConnection connection;
    public SerialInputOutputManager ioManager;

    public CompletableFuture<LoopSerialResult> pendingRequest;
    public String pendingCommand;

    public final AtomicBoolean receiverRegistered =
            new AtomicBoolean(false);

    public ConnectionListener connectionListener;

    public LoopSerialManager(Context context) {
        this.context = context.getApplicationContext();
        this.usbManager = (UsbManager) this.context.getSystemService(
                Context.USB_SERVICE
        );
    }

    public interface ConnectionListener {
        void onConnected();

        void onDisconnected();

        void onConnectionError(Throwable throwable);
    }

    public void setConnectionListener(ConnectionListener listener) {
        this.connectionListener = listener;
    }

    public boolean isConnected() {
        return serialPort != null && serialPort.isOpen();
    }

    /**
     * Find the first supported USB serial device.
     *
     * If permission is already granted, the port is opened immediately.
     * Otherwise Android displays the USB permission dialog.
     */
    public void connect(int baudRate, int dataBits, int stopBits, int parity) {
        registerPermissionReceiver();

        List<UsbSerialDriver> drivers = UsbSerialProber.getDefaultProber()
                        .findAllDrivers(usbManager);

        if (drivers.isEmpty()) {
            notifyConnectionError(new IllegalStateException("No supported USB serial device was found."));
            return;
        }

        UsbSerialDriver driver = drivers.get(0);
        UsbDevice device = driver.getDevice();

        if (!usbManager.hasPermission(device)) {
            PendingIntent permissionIntent = PendingIntent.getBroadcast(context, 0, new Intent(ACTION_USB_PERMISSION), Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? PendingIntent.FLAG_MUTABLE : 0);
            usbManager.requestPermission(device, permissionIntent);
            return;
        }

        openDriver(driver, baudRate, dataBits, stopBits, parity);
    }

    private void openDriver(UsbSerialDriver driver, int baudRate, int dataBits, int stopBits, int parity) {
        try {
            disconnectInternal(false);

            connection = usbManager.openDevice(driver.getDevice());

            if (connection == null) {
                throw new IOException("Unable to open the USB device connection.");
            }

            if (driver.getPorts().isEmpty()) {
                throw new IOException("The USB serial device does not expose a serial port.");
            }

            serialPort = driver.getPorts().get(0);
            serialPort.open(connection);

            serialPort.setParameters(baudRate, dataBits, stopBits, parity);

            ioManager = new SerialInputOutputManager(serialPort, this);

            ioManager.start();

            if (connectionListener != null) {
                connectionListener.onConnected();
            }
        } catch (Throwable throwable) {
            disconnectInternal(false);
            notifyConnectionError(throwable);
        }
    }

    /**
     * Sends one command and completes when its matching terminal response
     * has been received.
     *
     * Only one financial request is allowed at a time.
     */
    public CompletableFuture<LoopSerialResult> sendCommandAndWait(String command, long timeout, TimeUnit timeoutUnit) {
        validateCommand(command);

        synchronized (requestLock) {
            if (!isConnected()) {
                return failedFuture(new IllegalStateException("Serial port is not connected."));
            }

            if (pendingRequest != null && !pendingRequest.isDone()) {
                return failedFuture(new IllegalStateException("Another terminal transaction is already in progress."));
            }

            responseBuffer.reset();
            pendingCommand = command;
            pendingRequest = new CompletableFuture<>();

            CompletableFuture<LoopSerialResult> request = pendingRequest;

            scheduler.schedule(() -> timeoutRequest(command, request), timeout, timeoutUnit);

            try {
                /*
                 * The guide defines the command as exactly 19 numeric
                 * characters and does not define CR, LF, STX or ETX framing.
                 *
                 * Therefore the command is sent as raw ASCII bytes.
                 */
                byte[] commandBytes = command.getBytes(StandardCharsets.US_ASCII);
                serialPort.write(commandBytes, WRITE_TIMEOUT_MS);

            } catch (Throwable throwable) {
                clearPendingRequest();
                request.completeExceptionally(throwable);
            }

            return request;
        }
    }

    public CompletableFuture<LoopSerialResult> sendSale(java.math.BigDecimal amount, long timeoutSeconds) {
        return sendCommandAndWait(LoopCommandBuilder.buildSale(amount), timeoutSeconds, TimeUnit.SECONDS);
    }

    public CompletableFuture<LoopSerialResult> sendVoid(String invoiceNumber, long timeoutSeconds) {
        return sendCommandAndWait(LoopCommandBuilder.buildVoid(invoiceNumber), timeoutSeconds, TimeUnit.SECONDS);
    }

    public CompletableFuture<LoopSerialResult> sendEcho(long counter, long timeoutSeconds) {
        return sendCommandAndWait(LoopCommandBuilder.buildEcho(counter), timeoutSeconds, TimeUnit.SECONDS);
    }

    @Override
    public void onNewData(byte[] data) {
        synchronized (requestLock) {
            if (pendingRequest == null || pendingRequest.isDone()) {
                return;
            }

            try {
                responseBuffer.write(data);

                String rawValue = new String(responseBuffer.toByteArray(), StandardCharsets.UTF_8);

                String decodedValue = LoopResponseParser.decodeHexAsciiIfRequired(rawValue);

                if (isEchoComplete(decodedValue)) {
                    CompletableFuture<LoopSerialResult> request = pendingRequest;

                    String command = pendingCommand;

                    clearPendingRequest();
                    request.complete(LoopSerialResult.echo(command, decodedValue.trim()));

                    return;
                }

                if (isTransactionComplete(decodedValue)) {
                    LoopTransactionResponse parsed = LoopResponseParser.parseTransactionResponse(decodedValue);

                    CompletableFuture<LoopSerialResult> request = pendingRequest;

                    String command = pendingCommand;

                    clearPendingRequest();

                    request.complete(LoopSerialResult.transaction(command, decodedValue, parsed));
                }
            } catch (Throwable throwable) {
                CompletableFuture<LoopSerialResult> request = pendingRequest;

                clearPendingRequest();

                if (request != null) {
                    request.completeExceptionally(throwable);
                }
            }
        }
    }

    @Override
    public void onRunError(Exception exception) {
        synchronized (requestLock) {
            CompletableFuture<LoopSerialResult> request =
                    pendingRequest;

            clearPendingRequest();

            if (request != null) {
                request.completeExceptionally(exception);
            }
        }

        disconnectInternal(true);
        notifyConnectionError(exception);
    }

    private boolean isTransactionComplete(String value) {
        return value.contains("----START----")
                && value.contains("----END----");
    }

    private boolean isEchoComplete(String value) {
        String compact = value
                .replace("\r", "")
                .replace("\n", "")
                .trim();

        return compact.matches("0800\\d{15}");
    }

    private void timeoutRequest(String command, CompletableFuture<LoopSerialResult> request) {
        synchronized (requestLock) {
            if (pendingRequest != request || request.isDone()) {
                return;
            }

            String partialResponse = new String(responseBuffer.toByteArray(), StandardCharsets.UTF_8);
            clearPendingRequest();

            request.completeExceptionally(new TimeoutException("Timed out waiting for terminal response. " + "Command: " + command + ", Partial response: " + partialResponse));
        }
    }

    private void clearPendingRequest() {
        pendingRequest = null;
        pendingCommand = null;
        responseBuffer.reset();
    }

    private void validateCommand(String command) {
        if (command == null || !command.matches("\\d{19}")) {
            throw new IllegalArgumentException(
                    "Command must contain exactly 19 numeric characters."
            );
        }
    }

    private void registerPermissionReceiver() {
        if (!receiverRegistered.compareAndSet(false, true)) {
            return;
        }

        IntentFilter filter = new IntentFilter(
                ACTION_USB_PERMISSION
        );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(usbPermissionReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            context.registerReceiver(usbPermissionReceiver, filter);
        }
    }

    private final BroadcastReceiver usbPermissionReceiver =
            new BroadcastReceiver() {
                @Override
                public void onReceive(Context receiverContext, Intent intent) {
                    if (!ACTION_USB_PERMISSION.equals(intent.getAction())) {
                        return;
                    }

                    UsbDevice device;

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        device = intent.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice.class);
                    } else {
                        device = intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
                    }

                    boolean permissionGranted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false);

                    if (!permissionGranted || device == null) {
                        notifyConnectionError(new SecurityException("USB permission was denied."));
                        return;
                    }

                    UsbSerialDriver selectedDriver = null;

                    List<UsbSerialDriver> drivers = UsbSerialProber.getDefaultProber().findAllDrivers(usbManager);

                    for (UsbSerialDriver driver : drivers) {
                        if (driver.getDevice().getDeviceId() == device.getDeviceId()) {
                            selectedDriver = driver;
                            break;
                        }
                    }

                    if (selectedDriver == null) {
                        notifyConnectionError(new IllegalStateException("USB device is not supported by the serial driver."));
                        return;
                    }

                    /*
                     * Replace these defaults with the exact Loop terminal
                     * serial settings.
                     */
                    openDriver(selectedDriver, 9600, 8, UsbSerialPort.STOPBITS_1, UsbSerialPort.PARITY_NONE);
                }
            };

    public void disconnect() {
        disconnectInternal(true);
    }

    private void disconnectInternal(boolean notifyListener) {
        synchronized (requestLock) {
            if (pendingRequest != null && !pendingRequest.isDone()) {
                pendingRequest.completeExceptionally(new IOException("Serial connection was closed."));
            }

            clearPendingRequest();
        }

        if (ioManager != null) {
            ioManager.stop();
            ioManager = null;
        }

        if (serialPort != null) {
            try {
                serialPort.close();
            } catch (IOException ignored) {
            }

            serialPort = null;
        }

        if (connection != null) {
            connection.close();
            connection = null;
        }

        if (notifyListener && connectionListener != null) {
            connectionListener.onDisconnected();
        }
    }

    private void notifyConnectionError(Throwable throwable) {
        if (connectionListener != null) {
            connectionListener.onConnectionError(throwable);
        }
    }

    private static <T> CompletableFuture<T> failedFuture(Throwable throwable) {
        CompletableFuture<T> future = new CompletableFuture<>();

        future.completeExceptionally(throwable);
        return future;
    }

    @Override
    public void close() {
        disconnectInternal(false);

        scheduler.shutdownNow();

        if (receiverRegistered.compareAndSet(true, false)) {
            try {
                context.unregisterReceiver(usbPermissionReceiver);
            } catch (IllegalArgumentException ignored) {
            }
        }
    }
}
