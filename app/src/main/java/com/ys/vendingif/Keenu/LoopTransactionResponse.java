package com.ys.vendingif.Keenu;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class LoopTransactionResponse {

    public final String transactionType;
    public final Map<String, String> fields;
    public final String rawResponse;

    String DATE,TIME,TID,MID,BATCHNO,INVOICENO,CARDNO,CARDENTRY,CARDHOLDERNAME,TIPAMOUNT,TXNAMOUNT,
            RESPONSECODE,RESPONSE,RRNNO,AUTHCODE,AID,TC,TVR,TSI,CARDBRAND,VERIFIEDBY,VERSION,RESERVE1,RESERVE2,DEVICETYPE;

    public LoopTransactionResponse(String transactionType, Map<String, String> fields, String rawResponse) {
        this.transactionType = transactionType;
        this.fields = Collections.unmodifiableMap(new LinkedHashMap<>(fields));
        this.rawResponse = rawResponse;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public Map<String, String> getFields() {
        return fields;
    }

    public String getRawResponse() {
        return rawResponse;
    }

    public String getField(String name) {
        if (name == null) {
            return "";
        }

        String value = fields.get(name.toUpperCase());
        return value == null ? "" : value;
    }

    public String getResponseCode() {
        return getField("RESPONSECODE");
    }

    public String getResponseMessage() {
        return getField("RESPONSE");
    }

    public String getInvoiceNumber() {
        return getField("INVOICENO");
    }

    public String getRrn() {
        return getField("RRNNO");
    }

    public String getAuthorizationCode() {
        return getField("AUTHCODE");
    }

    public String getTransactionAmount() {
        return getField("TXNAMOUNT");
    }

    public boolean isApproved() {
        return "00".equals(getResponseCode());
    }

    public boolean isDeclined() {
        return !isApproved();
    }

    public String getDATE() {
        return DATE;
    }

    public void setDATE(String DATE) {
        this.DATE = DATE;
    }

    public String getTIME() {
        return TIME;
    }

    public void setTIME(String TIME) {
        this.TIME = TIME;
    }

    public String getTID() {
        return TID;
    }

    public void setTID(String TID) {
        this.TID = TID;
    }

    public String getMID() {
        return MID;
    }

    public void setMID(String MID) {
        this.MID = MID;
    }

    public String getBATCHNO() {
        return BATCHNO;
    }

    public void setBATCHNO(String BATCHNO) {
        this.BATCHNO = BATCHNO;
    }

    public String getINVOICENO() {
        return INVOICENO;
    }

    public void setINVOICENO(String INVOICENO) {
        this.INVOICENO = INVOICENO;
    }

    public String getCARDNO() {
        return CARDNO;
    }

    public void setCARDNO(String CARDNO) {
        this.CARDNO = CARDNO;
    }

    public String getCARDENTRY() {
        return CARDENTRY;
    }

    public void setCARDENTRY(String CARDENTRY) {
        this.CARDENTRY = CARDENTRY;
    }

    public String getCARDHOLDERNAME() {
        return CARDHOLDERNAME;
    }

    public void setCARDHOLDERNAME(String CARDHOLDERNAME) {
        this.CARDHOLDERNAME = CARDHOLDERNAME;
    }

    public String getTIPAMOUNT() {
        return TIPAMOUNT;
    }

    public void setTIPAMOUNT(String TIPAMOUNT) {
        this.TIPAMOUNT = TIPAMOUNT;
    }

    public String getTXNAMOUNT() {
        return TXNAMOUNT;
    }

    public void setTXNAMOUNT(String TXNAMOUNT) {
        this.TXNAMOUNT = TXNAMOUNT;
    }

    public String getRESPONSECODE() {
        return RESPONSECODE;
    }

    public void setRESPONSECODE(String RESPONSECODE) {
        this.RESPONSECODE = RESPONSECODE;
    }

    public String getRESPONSE() {
        return RESPONSE;
    }

    public void setRESPONSE(String RESPONSE) {
        this.RESPONSE = RESPONSE;
    }

    public String getRRNNO() {
        return RRNNO;
    }

    public void setRRNNO(String RRNNO) {
        this.RRNNO = RRNNO;
    }

    public String getAUTHCODE() {
        return AUTHCODE;
    }

    public void setAUTHCODE(String AUTHCODE) {
        this.AUTHCODE = AUTHCODE;
    }

    public String getAID() {
        return AID;
    }

    public void setAID(String AID) {
        this.AID = AID;
    }

    public String getTC() {
        return TC;
    }

    public void setTC(String TC) {
        this.TC = TC;
    }

    public String getTVR() {
        return TVR;
    }

    public void setTVR(String TVR) {
        this.TVR = TVR;
    }

    public String getTSI() {
        return TSI;
    }

    public void setTSI(String TSI) {
        this.TSI = TSI;
    }

    public String getCARDBRAND() {
        return CARDBRAND;
    }

    public void setCARDBRAND(String CARDBRAND) {
        this.CARDBRAND = CARDBRAND;
    }

    public String getVERIFIEDBY() {
        return VERIFIEDBY;
    }

    public void setVERIFIEDBY(String VERIFIEDBY) {
        this.VERIFIEDBY = VERIFIEDBY;
    }

    public String getVERSION() {
        return VERSION;
    }

    public void setVERSION(String VERSION) {
        this.VERSION = VERSION;
    }

    public String getRESERVE1() {
        return RESERVE1;
    }

    public void setRESERVE1(String RESERVE1) {
        this.RESERVE1 = RESERVE1;
    }

    public String getRESERVE2() {
        return RESERVE2;
    }

    public void setRESERVE2(String RESERVE2) {
        this.RESERVE2 = RESERVE2;
    }

    public String getDEVICETYPE() {
        return DEVICETYPE;
    }

    public void setDEVICETYPE(String DEVICETYPE) {
        this.DEVICETYPE = DEVICETYPE;
    }
}
