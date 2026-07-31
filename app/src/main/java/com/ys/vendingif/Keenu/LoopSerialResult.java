package com.ys.vendingif.Keenu;

public class LoopSerialResult {

    public final String command;
    public final String rawResponse;
    public final LoopTransactionResponse transactionResponse;
    public final boolean echoResponse;


    public LoopSerialResult(String command, String rawResponse, LoopTransactionResponse transactionResponse, boolean echoResponse) {
        this.command = command;
        this.rawResponse = rawResponse;
        this.transactionResponse = transactionResponse;
        this.echoResponse = echoResponse;
    }

    public static LoopSerialResult transaction(String command, String rawResponse, LoopTransactionResponse transactionResponse) {
        return new LoopSerialResult(command, rawResponse, transactionResponse, false);
    }

    public static LoopSerialResult echo(String command, String rawResponse) {
        return new LoopSerialResult(command, rawResponse, null, true);
    }

    public String getCommand() {
        return command;
    }

    public String getRawResponse() {
        return rawResponse;
    }

    public LoopTransactionResponse getTransactionResponse() {
        return transactionResponse;
    }

    public boolean isEchoResponse() {
        return echoResponse;
    }

    public boolean isApproved() {
        return transactionResponse != null && transactionResponse.isApproved();
    }

}
