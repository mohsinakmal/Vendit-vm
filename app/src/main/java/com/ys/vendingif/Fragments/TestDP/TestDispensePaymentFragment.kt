package com.ys.vendingif.Fragments.TestDP

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.ys.libvending.YsResultListener
import com.ys.libvending.YsVendingIF
import com.ys.vendingif.Activities.VenditMainActivity.navController
import com.ys.vendingif.DispenseUtils.DispenseConstants
import com.ys.vendingif.Fragments.Base.BaseFragment
import com.ys.vendingif.Helper.UIHelper
import com.ys.vendingif.R
import com.ys.vendingif.Sdk.Dispense.YsAidlConstant
import com.ys.vendingif.Sdk.Payment.KeenuSerialManager
import com.ys.vendingif.Sdk.Payment.ResponseParser
import com.ys.vendingif.constant.YsAidlKey
import com.ys.vendingif.databinding.TestDispenseFragmentBinding
import com.ys.vendingif.databinding.TestDispensePaymentFragmentBinding

class TestDispensePaymentFragment : Fragment() {
    lateinit var binding: TestDispensePaymentFragmentBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = TestDispensePaymentFragmentBinding.inflate(inflater)
        clickedListener()
        return binding.root
    }
    fun clickedListener(){
        binding.backBtn.setOnClickListener{
            navController.popBackStack()
        }
        binding.dispenseBtn.setOnClickListener{
            val slotNo = binding.edtSlotNumber.text.toString()
            val amount = binding.edtAmount.text.toString()
            if (amount.isEmpty()){
                UIHelper.showErrorDialog(context,getString(R.string.error),getString(R.string.please_enter_amount))
                return@setOnClickListener
            }
            if (slotNo.isEmpty()){
            UIHelper.showErrorDialog(context,getString(R.string.error),getString(R.string.please_enter_slot_number))
            return@setOnClickListener
            }
            val slotNoInt = slotNo.toInt()
            val total = amount.toDouble()
            performPayment(total,slotNoInt)
        }
    }
    private fun performPayment(amount: Double,slotNo: Int){
        val manager = KeenuSerialManager()

        Thread {

            try {

                val amountValue = amount.toDouble()

                if (!manager.connect("/dev/ttyS1")) {
                    Log.e("PAY", "Connection Failed")
                    return@Thread
                }

                Log.d("PAY", "Sending ECHO...")

                val echoResponse = manager.echo()

                Log.d("PAY", "Echo Response:\n$echoResponse")

                // According to the document, ECHO should return 0800010000000000000
                if (echoResponse.isBlank()) {
                    Log.e("PAY", "No ECHO response received.")
                    return@Thread
                }

                Log.d("PAY", "Sending SALE...")

                val saleResponse = manager.sale(amountValue)

                Log.d("PAY", "Sale Response:\n$saleResponse")

                if (saleResponse.isBlank()) {
                    Log.e("PAY", "No SALE response received.")
                    return@Thread
                }

                val response = ResponseParser.parse(saleResponse)

                if (response.approved) {

                    Log.d("PAY", "========= PAYMENT APPROVED =========")
                    Log.d("PAY", "Invoice      : ${response.invoice}")
                    Log.d("PAY", "RRN          : ${response.rrn}")
                    Log.d("PAY", "Auth Code    : ${response.auth}")
                    Log.d("PAY", "Amount       : ${response.amount}")
                    Log.d("PAY", "Card         : ${response.cardNo}")
                    Log.d("PAY", "Brand        : ${response.cardBrand}")
                    Log.d("PAY", "TID          : ${response.tid}")
                    Log.d("PAY", "MID          : ${response.mid}")

                } else {

                    Log.d("PAY", "========= PAYMENT FAILED =========")
                    Log.d("PAY", "Response Code : ${response.responseCode}")
                    Log.d("PAY", "Message       : ${response.response}")

                }

            } catch (e: Exception) {

                Log.e("PAY", "Exception", e)

            } finally {

                manager.close()

            }

        }.start()
    }
    private fun dispense(slotNo : Int){
        val mapParams = mutableMapOf<Any,Any>()
        mapParams[YsAidlKey.KEY_MSG_TYPE] = YsAidlConstant.MsgType.MSG_TYPE_SHIP
        mapParams[YsAidlKey.KEY_SLOTNO] = slotNo  //1货道
        mapParams[YsAidlKey.KEY_DROPCHECK] = true  //开启掉货检测
        mapParams[YsAidlKey.KEY_PAYMETHOD] = "A"  //自定义
        mapParams[YsAidlKey.KEY_PAYAMOUNT] = "5.0"  //金额
        mapParams[YsAidlKey.KEY_ORDER] = System.currentTimeMillis().toString()  //订单号 唯一
        mapParams[YsAidlKey.KEY_TRANSID] = System.currentTimeMillis().toString()  //事物号  唯一
        binding.dispenseResponse.setText("")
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
                binding.dispenseResponse.post {
                    binding.dispenseResponse.setText(map.toString())
                }
                println("ys_finch_btn_ship OnResult map: $map")
            }
        })
    }
}