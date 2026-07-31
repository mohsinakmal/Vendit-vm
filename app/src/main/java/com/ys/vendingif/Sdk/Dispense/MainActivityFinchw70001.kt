package com.ys.vendingif.Sdk.Dispense

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.ys.libvending.YsResultListener
import com.ys.libvending.YsVendingIF
import com.ys.libvending.YsVendingListener
import com.ys.vendingif.R
import com.ys.vendingif.constant.YsAidlKey

/*
  * 五寸屏主板作外设的sdk
 */
class MainActivityFinchw70001 : FinchBaseActivity() {
    private val TAG: String = MainActivityFinchw70001::class.java.simpleName

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_finchw70001)
        val ys_finch_txv_result = findViewById<TextView>(R.id.ys_finch_txv_result)
        val ys_finch_btn_ship = findViewById<Button>(R.id.ys_finch_btn_ship)
        val ys_finch_slot_edt = findViewById<EditText>(R.id.slotEdt)

        ys_finch_btn_ship.setOnClickListener {
            val slotStr = ys_finch_slot_edt.text.toString()
            if (slotStr.isEmpty()){
                Toast.makeText(this, "Enter slot number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val mapParams = mutableMapOf<Any,Any>()
            mapParams[YsAidlKey.KEY_MSG_TYPE] = YsAidlConstant.MsgType.MSG_TYPE_SHIP
            val slotInt = slotStr.toInt()
            mapParams[YsAidlKey.KEY_SLOTNO] = slotInt  //1货道
            mapParams[YsAidlKey.KEY_DROPCHECK] = true  //开启掉货检测
            mapParams[YsAidlKey.KEY_PAYMETHOD] = "A"  //自定义
            mapParams[YsAidlKey.KEY_PAYAMOUNT] = "5.0"  //金额
            mapParams[YsAidlKey.KEY_ORDER] = System.currentTimeMillis().toString()  //订单号 唯一
            mapParams[YsAidlKey.KEY_TRANSID] = System.currentTimeMillis().toString()  //事物号  唯一
            ys_finch_txv_result.setText("")
            YsVendingIF.getInstance().ship(mapParams,object : YsResultListener() {
                override fun OnResult(map: MutableMap<Any?, Any?>?) {
                    super.OnResult(map)
                    /*
                     {SlotNo=1, CmdType=2, PayMethod=A, Order=1690365193028, ErrCode=64, Amount=5.0, CardId=,
                     ResultCode=4, InputParamsMap={SlotNo=1, PayMethod=A, MsgType=1, PayAmount=5.0, Order=1690365193028,
                      Amount=5.0, ShipCheck=true, TransId=1690365193028, DropCheck=true}, TransId=1690365193028, Status=3, ErrMsg=busy}

                     */
                   // Status: YsResult.ShipStatus.SHIP_STATUS_FAIL
                   //ResultCode: YsResult.DoResult.DO_RESULT_FAIL
                    ys_finch_txv_result.post {
                        ys_finch_txv_result.setText(map.toString())
                    }
                    println("ys_finch_btn_ship OnResult map: $map")
                }
            })
        }
        val ys_finch_btn_ship_test = findViewById<Button>(R.id.ys_finch_btn_ship_test)
        ys_finch_btn_ship_test.setOnClickListener {
            val mapParams = mutableMapOf<Any,Any>()
            mapParams[YsAidlKey.KEY_MSG_TYPE] = YsAidlConstant.MsgType.MSG_TYPE_SHIP_TEST
            mapParams[YsAidlKey.KEY_SLOTNO] = 1  //1货道
            mapParams[YsAidlKey.KEY_DROPCHECK] = false  //关闭掉货检测
            mapParams[YsAidlKey.KEY_TRANSID] = System.currentTimeMillis().toString()  //事物号  唯一
            ys_finch_txv_result.setText("")
            YsVendingIF.getInstance().ship(mapParams,object : YsResultListener() {
                override fun OnResult(map: MutableMap<Any?, Any?>?) {
                    super.OnResult(map)
                    /*
                    {SlotNo=1, CmdType=3, ErrCode=64, ResultCode=4, InputParamsMap={SlotNo=1, ShipCheck=false}, TransId=1690365037123, Status=3, ErrMsg=busy}
                    // Status: YsResult.ShipStatus.SHIP_STATUS_FAIL
                   //ResultCode: YsResult.DoResult.DO_RESULT_FAIL
                     */
                    ys_finch_txv_result.post {
                        ys_finch_txv_result.setText(map.toString())
                    }
                    println("ys_finch_btn_ship_test OnResult map: $map")
                }
            })
        }
        val ys_finch_btn_refund = findViewById<Button>(R.id.ys_finch_btn_refund)
        ys_finch_btn_refund.setOnClickListener {
            val mapParams = mutableMapOf<Any,Any>()
            mapParams["CabinetIndex"] = 0
            mapParams["MsgType"] = YsAidlConstant.MsgType.MSG_TYPE_DO_SOMETHING
            mapParams["CmdType"] = YsCmdType.Drives.CMD_PAYOUT_AMOUNT
            val order = System.currentTimeMillis().toString()
            mapParams["TransId"] = order //事物号，唯一

            mapParams["Order"] = order
            mapParams["amount"] = "1" //退一块钱

            println("onClick standjs_refund send mapParams: $mapParams")

            ys_finch_txv_result.setText("")

            YsVendingIF.getInstance().doSomething(mapParams, object : YsResultListener() {
                override fun OnResult(map: MutableMap<Any?, Any?>?) {
                    super.OnResult(map)
                    /*
                    ErrCode:   "0" normal  字符串类型
                    YsBalance： 购买商品投入的余额
                    YsTemporaryBs： 纸币暂存箱暂存的钱币
                    YsCanGiveBalance： 可找零余额
                    {
                        TransId=20230713152646985, CmdType=80, Status=0, ErrCode=0, ErrMsg=,
                        Data={"YsBalance":0,"YsTemporaryBs":0,"YsCanGiveBalance":0}, InputParamsMap={}
                     }

                     ResultCode值对应YsResult.DoResult
                     {CmdType=80, Data={"YsTemporaryBs":0,"YsBalance":0,"YsCanGiveBalance":0}, ErrCode=S112, ResultCode=4, InputParamsMap={CmdType=80, amount=1, CabinetIndex=0, TransId=1689342840063, MsgType=20, Order=1689342840063}, TransId=1689342840063, Status=255, ErrMsg=board not ready}
                    */
                    ys_finch_txv_result.post {
                        ys_finch_txv_result.setText(map.toString())
                    }
                    println("onClick standjs_refund OnResult map: $map")
                }
            })
        }
        val ys_finch_btn_enable_billandcoin = findViewById<Button>(R.id.ys_finch_btn_enable_billandcoin)
        ys_finch_btn_enable_billandcoin.setOnClickListener {
            val mapParams = mutableMapOf<Any,Any>()
            mapParams["CabinetIndex"] = 0
            mapParams["MsgType"] = YsAidlConstant.MsgType.MSG_TYPE_DO_SOMETHING
            mapParams["CmdType"] = YsCmdType.Drives.CMD_ENABLE_BILL_AND_COIN
            mapParams["TransId"] = System.currentTimeMillis().toString()
            mapParams["enableHexData"] = "FFFF"
            ys_finch_txv_result.setText("")
            YsVendingIF.getInstance().doSomething(mapParams, object : YsResultListener() {
                override fun OnResult(map: MutableMap<Any?, Any?>?) {
                    super.OnResult(map)
                    /*
                    /*
                    {
                        TransId=20230713152646983, CmdType=81, Status=0, ErrCode=0, ErrMsg=,
                        Data={}, InputParamsMap={}
                     }
                     */
                    */
                    ys_finch_txv_result.post {
                        ys_finch_txv_result.setText(map.toString())
                    }
                    println("onClick ys_finch_btn_enable_billandcoin OnResult map: $map")
                }
            })
        }
        val ys_finch_btn_disable_billandcoin = findViewById<Button>(R.id.ys_finch_btn_disable_billandcoin)
        ys_finch_btn_disable_billandcoin.setOnClickListener {
            val mapParams = mutableMapOf<Any,Any>()
            mapParams["CabinetIndex"] = 0
            mapParams["MsgType"] = YsAidlConstant.MsgType.MSG_TYPE_DO_SOMETHING
            mapParams["CmdType"] = YsCmdType.Drives.CMD_DISABLE_BILL_AND_COIN
            mapParams["TransId"] = System.currentTimeMillis().toString()
            mapParams["enableHexData"] = "0000"
            ys_finch_txv_result.setText("")
            YsVendingIF.getInstance().doSomething(mapParams, object : YsResultListener() {
                override fun OnResult(map: MutableMap<Any?, Any?>?) {
                    super.OnResult(map)
                    /*
                    {
                        TransId=20230713152646982, CmdType=82, Status=0, ErrCode=0, ErrMsg=,
                        Data={}, InputParamsMap={}
                     }
                    */
                    ys_finch_txv_result.post {
                        ys_finch_txv_result.setText(map.toString())
                    }
                    println("onClick ys_finch_btn_disable_billandcoin OnResult map: $map")
                }
            })
        }
        val ys_finch_btn_bill_escrow_in = findViewById<Button>(R.id.ys_finch_btn_bill_escrow_in)
        ys_finch_btn_bill_escrow_in.setOnClickListener {
            val mapParams = mutableMapOf<Any,Any>()
            mapParams["CabinetIndex"] = 0
            mapParams["MsgType"] = YsAidlConstant.MsgType.MSG_TYPE_DO_SOMETHING
            mapParams["CmdType"] = YsCmdType.Drives.CMD_BILL_TEMPORARY_IN
            mapParams["TransId"] = System.currentTimeMillis().toString()
            ys_finch_txv_result.setText("")
            YsVendingIF.getInstance().doSomething(mapParams, object : YsResultListener() {
                override fun OnResult(map: MutableMap<Any?, Any?>?) {
                    super.OnResult(map)
                    ys_finch_txv_result.post {
                        ys_finch_txv_result.setText(map.toString())
                    }
                    println("onClick ys_finch_btn_bill_escrow_in OnResult map: $map")
                }
            })
        }
        val ys_finch_btn_bill_escrow_out = findViewById<Button>(R.id.ys_finch_btn_bill_escrow_out)
        ys_finch_btn_bill_escrow_out.setOnClickListener {
            val mapParams = mutableMapOf<Any,Any>()
            mapParams["CabinetIndex"] = 0
            mapParams["MsgType"] = YsAidlConstant.MsgType.MSG_TYPE_DO_SOMETHING
            mapParams["CmdType"] = YsCmdType.Drives.CMD_BILL_TEMPORARY_OUT
            mapParams["TransId"] = System.currentTimeMillis().toString()
            ys_finch_txv_result.setText("")
            YsVendingIF.getInstance().doSomething(mapParams, object : YsResultListener() {
                override fun OnResult(map: MutableMap<Any?, Any?>?) {
                    super.OnResult(map)
                    ys_finch_txv_result.post {
                        ys_finch_txv_result.setText(map.toString())
                    }

                    println("onClick ys_finch_btn_bill_escrow_out OnResult map: $map")
                }
            })
        }
        val ys_finch_btn_req_pay = findViewById<Button>(R.id.ys_finch_btn_req_pay)
        ys_finch_btn_req_pay.setOnClickListener {
            val mapParams = mutableMapOf<Any,Any>()
            mapParams["CabinetIndex"] = 0
            mapParams["MsgType"] = YsAidlConstant.MsgType.MSG_TYPE_DO_SOMETHING
            mapParams["CmdType"] = YsCmdType.Drives.CMD_START_CARD_PAY
            mapParams["TransId"] = System.currentTimeMillis().toString()
            mapParams["slotNo"] = 1 //1货道

            mapParams["amount"] = "1" //一块钱

            mapParams["secPayTimeOut"] = 60 //超时时间
            ys_finch_txv_result.setText("")
            YsVendingIF.getInstance().doSomething(mapParams, object : YsResultListener() {
                override fun OnResult(map: MutableMap<Any?, Any?>?) {
                    super.OnResult(map)
                    /*
                    * Status:状态空闲
                      * "CARD"
                              0: 空闲态
                              1:已刷卡
                              2:请求交易
                              3:交易完成
                              4:交易异常
                      * {TransId=20230713152646385, CmdType=20, Status=0, Data={"CARD":3}, InputParamsMap={}}
                    */
                    ys_finch_txv_result.post {
                        ys_finch_txv_result.setText(map.toString())
                    }

                    println("onClick ys_finch_btn_req_pay OnResult map: $map")
                }
            })

        }
        val ys_finch_btn_req_cancel_pay = findViewById<Button>(R.id.ys_finch_btn_req_cancel_pay)
        ys_finch_btn_req_cancel_pay.setOnClickListener {
            val mapParams = mutableMapOf<Any,Any>()
            mapParams["CabinetIndex"] = 0
            mapParams["MsgType"] = YsAidlConstant.MsgType.MSG_TYPE_DO_SOMETHING
            mapParams["CmdType"] = YsCmdType.Drives.CMD_CANCEL_CARD_PAY
            mapParams["TransId"] = System.currentTimeMillis().toString()
            ys_finch_txv_result.setText("")
            YsVendingIF.getInstance().doSomething(mapParams, object : YsResultListener() {
                override fun OnResult(map: MutableMap<Any?, Any?>?) {
                    super.OnResult(map)
                    /*
                    * {TransId=20230713152642385, CmdType=22, Status=0, Data={"OPTSTA":0,"OPT":4}, InputParamsMap={}}
                    */
                    ys_finch_txv_result.post {
                        ys_finch_txv_result.setText(map.toString())
                    }

                    println("onClick ys_finch_btn_req_cancel_pay OnResult map: $map")
                }
            })
        }
        val ys_finch_btn_req_query_status = findViewById<Button>(R.id.ys_finch_btn_req_query_status)
        ys_finch_btn_req_query_status.setOnClickListener {
            val mapParams = mutableMapOf<Any,Any>()
            mapParams["CabinetIndex"] = 0
            mapParams["MsgType"] = YsAidlConstant.MsgType.MSG_TYPE_QUERY_STATUS
            mapParams["CmdType"] = YsCmdType.Drives.CMD_QUERY_STATUS
            mapParams["TransId"] = System.currentTimeMillis().toString()
            //mapParams["DeviceType"] = 70001
            mapParams["QueryType"] = 0
            ys_finch_txv_result.setText("")
            YsVendingIF.getInstance().doSomething(mapParams, object : YsResultListener() {
                override fun OnResult(map: MutableMap<Any?, Any?>?) {
                    super.OnResult(map)
                    /*
                     *
                     * {TransId=20230713152642385, CmdType=22, Status=0, Data={"OPTSTA":0,"OPT":4}, InputParamsMap={}}
                     */
                    ys_finch_txv_result.post {
                        ys_finch_txv_result.setText(map.toString())
                    }

                    println("onClick ys_finch_btn_req_query_status OnResult map: $map")
                }
            })
        }

    }

    override fun onResume() {
        super.onResume()
        YsVendingIF.getInstance().registerListener(myVendingListener)
        val map = mutableMapOf<Any,Any>()
        map["VarInfo"] = "CashBalanceInfo"
        val resultMap = YsVendingIF.getInstance().get(map)
        //{"PayBalance@s":"1","CanGiveBalance@s":"2","TemporaryBs@s":"3"}
        //PayBalance@s:Balance   CanGiveBalance@s:Give Balance
        //{"PayBalance@s":"1","CanGiveBalance@s":"2","TemporaryBs@s":"3"}
        //PayBalance@s:Balance   CanGiveBalance@s:Give Balance
        println("onResume CashBalanceInfo resultMap: $resultMap")
    }

    override fun onPause() {
        super.onPause()
        YsVendingIF.getInstance().unregisterListener(myVendingListener)
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    //此处监听的消息，是监听sdk里面发生的一些事件上报
    //The news to be monitored here is to monitor and report some events that occurred in the sdk
    private val myVendingListener = MyVendingListener()
    inner class MyVendingListener : YsVendingListener() {
        override fun OnResult(map: MutableMap<Any?, Any?>?) {
            println("${TAG} OnResult MyVendingListener map:${map}")
            val CmdType = map?.get(YsResultKey.DRIVE_RESULT_CMDTYPE) as Int
            when(CmdType) {
                YsCmdType.Drives.CMD_RECIVE_COIN_MONEY,  //接收硬币
                //接收纸币
                YsCmdType.Drives.CMD_RECIVE_PAPER_MONEY -> {
                   // {"C":"1","B":"2"}   "C":硬币   B：纸币
                }

                YsCmdType.Drives.CMD_RECIVE_CAN_CHANGE_BALANCE -> //可找零余额
                {
                    val CmdType = map?.get(YsResultKey.DRIVE_RESULT_CAN_CHANGE_BALANCE) as Int
                }
                YsCmdType.Drives.CMD_RECIVE_TEMPORARY_BILL,//暂存箱里面的纸币,只发送一次
                YsCmdType.Drives.CMD_TEMPORARY_BILL_QUERY,//暂存箱里面的纸币
                YsCmdType.Drives.CMD_TEMPORARY_BILL_CHANGE ->//暂存箱里面的纸币金额有变动
                {
                    // {"BS":"2"}   "BS":纸币暂存器暂存金额
                }
                YsCmdType.Drives.CMD_DEVICE_COIN_INFO,  //硬币器信息
                YsCmdType.Drives.CMD_DEVICE_BILL_INFO,  //纸币器信息
                YsCmdType.Drives.CMD_DEVICE_CASHLESS_INFO, //非现金设备信息
                YsCmdType.Drives.CMD_DEVICE_AGEVERIFY_INFO, //年龄验证设备信息
                YsCmdType.Drives.CMD_QUERY_KEY_ENTER,   //按确认按键
                YsCmdType.Drives.CMD_QUERY_KEY_CANCEL,   //按取消按键
                YsCmdType.Drives.CMD_QUERY_KEY_BACK,
                YsCmdType.Drives.CMD_QUERY_KEY_NUMBER,
                YsCmdType.Drives.CMD_QUERY_KEY_REFUND,
                //此处是没有按确认或者取消键，发送的所有按键数据
                YsCmdType.Drives.CMD_QUERY_KEY_NUMBER_ALL ->{

                }
            }
        }
    }
}