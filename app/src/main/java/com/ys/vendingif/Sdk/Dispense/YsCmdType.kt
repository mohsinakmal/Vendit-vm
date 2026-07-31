package com.ys.vendingif.Sdk.Dispense

class YsCmdType {
    internal interface Drives {
        companion object {
            const val CMD_QUERY_STATUS             =   1
            const val CMD_SHIP                     =   2
            const val CMD_SHIP_TEST                     =   3
            const val CMD_CLEAN_FAULTS             = 5
            const val CMD_QUERY_PARAMETERS             = 8
            const val CMD_SET_PARAMETERS            = 9
            const val CMD_READ_CURRENT_TEMP_AND_DOOR = 10
            const val CMD_ACTION_DO = 10
            const val CMD_REFRIG_ON = 11
            const val CMD_HEAT_ON = 12
            const val CMD_REFRIG_AND_HEAT_OFF = 13
            const val CMD_QUERY_SHIP_REPORT             =   14
            const val CMD_QUERY_SHIPTEST_REPORT             =   15
            const val CMD_START_CARD_PAY = 20
            const val CMD_VERIFY_AGE_STATUS = 20
            const val CMD_CANCEL_CARD_PAY = 22
            const val CMD_DISPLAY_CONCENT = 30

            const val CMD_TEMP_READ     =   50
            const val CMD_DOOR_STATUS_READ     =   51

            const val CMD_QUERY_KEY_ENTER = 60
            const val CMD_QUERY_KEY_BACK = 61
            const val CMD_QUERY_KEY_CANCEL = 62
            const val CMD_QUERY_KEY_NUMBER_ALL = 63
            const val CMD_QUERY_KEY_NUMBER = 64
            const val CMD_QUERY_KEY_REFUND = 65

            const val CMD_RECIVE_COIN_MONEY = 70 //硬币
            const val CMD_RECIVE_PAPER_MONEY = 71 // 纸币
            const val CMD_RECIVE_CAN_CHANGE_BALANCE = 72 //可找零余额
            const val CMD_TEMPORARY_BILL_CHANGE = 73
            const val CMD_RECIVE_TEMPORARY_BILL = 74
            const val CMD_TEMPORARY_BILL_QUERY = 75
            const val CMD_DEVICE_COIN_INFO   = 76
            const val CMD_DEVICE_BILL_INFO   = 77
            const val CMD_DEVICE_CASHLESS_INFO   = 78
            const val CMD_DEVICE_AGEVERIFY_INFO   = 79
            const val CMD_PAYOUT_AMOUNT = 80
            const val CMD_ENABLE_BILL_AND_COIN = 81
            const val CMD_DISABLE_BILL_AND_COIN = 82
            const val CMD_BILL_TEMPORARY_IN = 83
            const val CMD_BILL_TEMPORARY_OUT = 84
            const val CMD_UPLOAD_MDB_CASH_PAY = 85
            const val CMD_UPLOAD_MDB_CARD_PAY = 86

            const val CMD_TASK_NEXT_TRANSID  = 100
            const val CMD_INIT_DELAY_1S = 200
            const val CMD_CHECK_CONFIG = 201
            const val CMD_SET_CONFIG = 205
            const val CMD_SIGN_IN = 206

            const val CMD_PROMPT_ERR_MSG     =   500
            const val CMD_NOT_SUPPORT     =   501
        }
        //省略部分代码....
    }
}