package com.ys.vendingif.Fragments.TestDP

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.ys.libvending.YsResultListener
import com.ys.libvending.YsVendingIF
import com.ys.vendingif.Activities.VenditMainActivity.navController
import com.ys.vendingif.Fragments.Base.BaseFragment
import com.ys.vendingif.Helper.UIHelper
import com.ys.vendingif.R
import com.ys.vendingif.Sdk.Dispense.YsAidlConstant
import com.ys.vendingif.constant.YsAidlKey
import com.ys.vendingif.databinding.TestDispenseFragmentBinding

class TestDispenseFragment : Fragment() {
    lateinit var binding: TestDispenseFragmentBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = TestDispenseFragmentBinding.inflate(inflater)
        clickedListener()
        return binding.root
    }
    fun clickedListener(){
        binding.backBtn.setOnClickListener{
            navController.popBackStack()
        }
        binding.dispenseBtn.setOnClickListener{
            val slotNo = binding.edtSlotNumber.text.toString()
            if (slotNo.isEmpty()){
                UIHelper.showErrorDialog(context,getString(R.string.error),getString(R.string.please_enter_slot_number))
                return@setOnClickListener
            }
            val mapParams = mutableMapOf<Any,Any>()
            mapParams[YsAidlKey.KEY_MSG_TYPE] = YsAidlConstant.MsgType.MSG_TYPE_SHIP
            val slotInt = slotNo.toInt()
            mapParams[YsAidlKey.KEY_SLOTNO] = slotInt  //1货道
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
}