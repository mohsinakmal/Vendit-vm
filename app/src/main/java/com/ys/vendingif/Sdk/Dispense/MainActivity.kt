package com.ys.vendingif.Sdk.Dispense

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.ys.libvending.YsResultListener
import com.ys.libvending.YsVendingIF
import com.ys.libvending.YsVendingListener
import com.ys.vendingif.R

class MainActivity : AppCompatActivity() {
    private val TAG: String = MainActivity::class.java.simpleName

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
//        TcnAuthSdk.getInstance().init(this.applicationContext).setVendType("7").build()
        //正式出货，正式购买支付的时候用
        //Official shipment，use itWhen paying for official purchases
        val ys_btn_ship = findViewById<Button>(R.id.ys_btn_ship)
        //测试出货，测试用
        //Test shipment，for testing
        val ys_btn_ship_test = findViewById<Button>(R.id.ys_btn_ship_test)
        val ys_btn_clearfault = findViewById<Button>(R.id.ys_btn_clearfault)
        val ys_btn_action = findViewById<Button>(R.id.ys_btn_action)

        ys_btn_ship.postDelayed(Runnable {
            //如果没有授权成功，重启之后可以使用1个小时，过了一个小时则不能使用
            //If the authorization is not successful, it can be used for one hour after restarting, but cannot be used after one hour
            println("isAuthSuccess : ${YsVendingIF.getInstance().isAuthSuccess()}")
        },2000)


        ys_btn_ship.setOnClickListener {

            val mapShip = mutableMapOf<Any,Any>()
            //1:出货命令 ship cmd      2:测试出货 test ship
            //1:Shipping order ship cmd      2:Test shipment test ship
            mapShip.put("MsgType", YsAidlConstant.MsgType.MSG_TYPE_SHIP)
            mapShip.put("SlotNo",1)   //货道号 slotNo
            mapShip.put("DropCheck",true)  //必须为true
            mapShip.put("TransID",System.currentTimeMillis().toString())   //事务号  transaction number
            //以下字段是出货命令字段与测试出货命令字段的区别，测试出货命令不用带下面的字段
            ////The following fields are the difference between the shipping order
            // field and the test shipping order field, and the following fields are not required for the test shipping order
            mapShip.put("PayMethod","255")  //支付方式，自己定义 //payment method，define by yourself
            mapShip.put("PayAmount","2.5")  //支付金额 //payment amount
            //订单号,每次出货必须唯一
            //Order number, must be unique for each shipment
            mapShip.put("Order",System.currentTimeMillis().toString())

            YsVendingIF.getInstance().ship(mapShip,object : YsResultListener(){

                override fun OnResult(map: MutableMap<Any?, Any?>?) {
                    println("${TAG} OnResult ship map:${map}")

                    val transId = map?.get(YsResultKey.DRIVE_RESULT_TRANSID)
                    val status = map?.get(YsResultKey.DRIVE_RESULT_STATUS)
                    val errCode = map?.get(YsResultKey.DRIVE_RESULT_ERRCODE)
                    val errMsg = map?.get(YsResultKey.DRIVE_RESULT_ERRMSG)
                    val slotNo = map?.get(YsResultKey.DRIVE_RESULT_SLOTNO)
                    val order = map?.get(YsResultKey.DRIVE_RESULT_ORDER)
                    val payMethod = map?.get(YsResultKey.DRIVE_RESULT_PAYMETHOD)
                    val amount = map?.get(YsResultKey.DRIVE_RESULT_AMOUNT)

                    println("${TAG} OnResult ship transId:${transId} status:${status} errCode:${errCode} errMsg:${errMsg}" +
                            "slotNo:${slotNo}  order:${order} payMethod:${payMethod} amount:${amount}")
                }

            })
        }

        ys_btn_ship_test.setOnClickListener {
            val mapShipTest = mutableMapOf<Any,Any>()
            mapShipTest.put("MsgType", YsAidlConstant.MsgType.MSG_TYPE_SHIP_TEST)  //1:出货命令 ship cmd      2:测试出货 test ship
            mapShipTest.put("SlotNo",1)   //货道号 slotNo
            mapShipTest.put("DropCheck",true)  //必须为true
            mapShipTest.put("TransID",System.currentTimeMillis().toString())   //事务号
            YsVendingIF.getInstance().ship(mapShipTest,object : YsResultListener(){

                override fun OnResult(map: MutableMap<Any?, Any?>?) {
                    println("${TAG} OnResult ship test map:${map}")
                    val transId = map?.get(YsResultKey.DRIVE_RESULT_TRANSID)
                    //1:shipping    2.ship success  3.ship fail
                    val status = map?.get(YsResultKey.DRIVE_RESULT_STATUS)
                    val errCode = map?.get(YsResultKey.DRIVE_RESULT_ERRCODE)
                    val errMsg = map?.get(YsResultKey.DRIVE_RESULT_ERRMSG)

                    println("${TAG} OnResult ship test transId:${transId} status:${status} errCode:${errCode} errMsg:${errMsg}")
                }
            })
        }

        ys_btn_clearfault.setOnClickListener {
            val mapClearFault = mutableMapOf<Any,Any>()
            mapClearFault.put("MsgType", YsAidlConstant.MsgType.MSG_TYPE_CLEAR_FAULTS)
            mapClearFault.put("CabinetIndex",0)  //清除第几个柜子 -1：所有柜子，0：第一个柜子
            YsVendingIF.getInstance().doSomething(mapClearFault,object :YsResultListener() {
                override fun OnResult(map: MutableMap<Any?, Any?>?) {
                    println("${TAG} clearfault OnResult map:${map}")
                }
            })
        }

        ys_btn_action.setOnClickListener {
            val mapAction = mutableMapOf<Any,Any>()
            //8:打开制冷   9:关闭制冷
            //8:turn on refrigeration   9:turn off cooling
            mapAction.put("MsgType", YsAidlConstant.MsgType.MSG_TYPE_REFRIG_ON)
            mapAction.put("CabinetIndex",0)
            mapAction.put("TargetTemp",4)  //目标温度
            YsVendingIF.getInstance().doSomething(mapAction,object :YsResultListener() {
                override fun OnResult(map: MutableMap<Any?, Any?>?) {
                    println("${TAG} action OnResult map:${map}")
                }
            })
        }

    }


    override fun onResume() {
        super.onResume()
        YsVendingIF.getInstance().registerListener(myVendingListener)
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
        }
    }

}