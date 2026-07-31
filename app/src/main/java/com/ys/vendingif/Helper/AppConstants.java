package com.ys.vendingif.Helper;

public class AppConstants {
    public static String LOG_DISPENSE = "dispense log";
    public static String LOG_PAYMENT = "payment log";
    public static String pinText = "9856";
    public static String API_ERROR_MSG = "Server error. Please try again later.";

    //*****************************tags***********************************************************
    public static String TAG_CONFIG = "get config: ";
    public static String TAG_LOGIN = "login vm: ";
    public static String TAG_ADD_ORDER = "add order: ";
    public static String TAG_ADD_TRANS = "add trans: ";
    public static String TAG_UPDATE_DISPENSE = "update dispense: ";
    public static String TAG_DISPENSE_PAYMENT = "dispense / payment: ";
    public static String TAG_UPLOAD_LOGS = "UploadLogs";
    public static String TAG_SOCKET = "vending machine socket: ";
    //*****************************tags***********************************************************

    //***********************dispense and payment fields*******************************************************
    public static int DISPENSE_FAIL = 0;
    public static int DISPENSE_SUCCESS = 1;
    public static String PAYMENT_SUCCESS = "3";
    public static int DISPENSED = 1;
    public static int DISPENSED_FAIL = 2;
    public static int DISPENSED_PARTIAL = 3;
    public static int TRANS_SUCCESS = 1;
    public static int TRANS_FAIL = 0;
    public static int TRANS_TIME_OUT = 2;
    //***********************dispense and payment fields*******************************************************

    //**************************ans statuses*****************************************************
    public static int ANS_DEFAULT_STATE = 1;
    public static int ANS_CURRENT_STATE = 2;
    public static int ANS_RIGHT = 3;
    public static int ANS_WRONG = 4;
    //**************************ans statuses*****************************************************

    //******************flows management***********************************************************
    public static int FLOW_ONE_DIRECT_BUY = 1;
    public static int FLOW_TWO_QUIZ_DIRECT_BUY = 2;
    public static int FLOW_THREE_DIRECT_QUIZ = 3;
    public static int FLOW_FOUR_SURVEY_WITH_DIRECT_BUY = 4;
    public static int FLOW_FIVE_DIRECT_SURVEY = 5;
    //******************flows management***********************************************************
    public static String LANGUAGE_EN = "en";
    public static String LANGUAGE_DE = "de";

    //***************************error msg logs******************************
    public static String DISPENSE_ERROR = "Dispense failed from lane no: ";
    public static String PAYMENT_ERROR = "Payment failed at terminal result code: ";
    //***************************error msg logs******************************
    public static String SOCKET_HIT_ACTION = "com.tcn.sdk.liftdemo.SOCKET_HIT_ACTION";
    public static String SOCKET_EVENT_ACTION = "com.tcn.sdk.liftdemo.SOCKET_EVENT_ACTION";

//    *****************************Products status*********************************
    public static int PRODUCT_STATUS_ACTIVE = 0;
    public static int PRODUCT_STATUS_FAULTY = 1;
    public static int PRODUCT_STATUS_OOS = 2;
//    *****************************Products status*********************************
}
