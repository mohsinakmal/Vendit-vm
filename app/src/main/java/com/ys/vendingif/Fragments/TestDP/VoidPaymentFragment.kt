package com.ys.vendingif.Fragments.TestDP

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.hoho.android.usbserial.driver.UsbSerialPort
import com.ys.vendingif.Activities.VenditMainActivity.navController
import com.ys.vendingif.Helper.UIHelper
import com.ys.vendingif.Keenu.LoopSerialManager
import com.ys.vendingif.Keenu.LoopSerialManager.ConnectionListener
import com.ys.vendingif.R
import com.ys.vendingif.Sdk.Payment.KeenuSerialManager
import com.ys.vendingif.Sdk.Payment.ResponseParser
import com.ys.vendingif.databinding.VoidPaymentFragmentBinding
import java.math.BigDecimal


class VoidPaymentFragment : Fragment() {
    lateinit var binding: VoidPaymentFragmentBinding

    var serialManager: LoopSerialManager? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = VoidPaymentFragmentBinding.inflate(inflater)
        clickedListener()
        return binding.root
    }
    fun clickedListener(){
        connectSerialCommunication()
        binding.backBtn.setOnClickListener{
            navController.popBackStack()
        }
        binding.voidBtn.setOnClickListener{
            val invoiceNo = binding.edtInvoiceNo.text.toString()
            if (invoiceNo.isEmpty()){
                UIHelper.showErrorDialog(context,getString(R.string.error), getString(R.string.please_enter_amount))
                return@setOnClickListener
            }
            binding.voidBtn.isEnabled = false
            runVoid(invoiceNo)
        }
    }

    private fun connectSerialCommunication() {

        serialManager = LoopSerialManager(requireContext())

        serialManager?.setConnectionListener(object : ConnectionListener {

            override fun onConnected() {
                requireActivity().runOnUiThread {
                    Toast.makeText(
                        requireContext(),
                        "Loop terminal connected",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onDisconnected() {
                requireActivity().runOnUiThread {
                    Toast.makeText(
                        requireContext(),
                        "Loop terminal disconnected",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onConnectionError(throwable: Throwable) {

                Log.e("Loop", "Serial connection error", throwable)

                requireActivity().runOnUiThread {
                    Toast.makeText(
                        requireContext(),
                        throwable.message ?: "Connection Error",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        })

        serialManager?.connect(
            9600,
            8,
            UsbSerialPort.STOPBITS_1,
            UsbSerialPort.PARITY_NONE
        )
    }
    private fun runVoid(invoiceNumber: String) {

        serialManager?.sendVoid(invoiceNumber, 60)
            ?.whenComplete { result, throwable ->

                requireActivity().runOnUiThread {

                    if (throwable != null) {
                        showError(throwable)
                        return@runOnUiThread
                    }

                    val response = result.transactionResponse

                    val message = if (response.isApproved) {
                        UIHelper.showSuccessDialog(context, getString(R.string.payment_approved))
                        "Void Approved"
                        Log.d("PAY", "========= PAYMENT APPROVED =========")
                        Log.d("PAY", "Response      : ${response.response}")
                        Log.d("PAY", "Invoice      : ${response.invoiceNumber}")
                        Log.d("PAY", "RRN          : ${response.rrn}")
                        Log.d("PAY", "Auth Code    : ${response.authcode}")
                        Log.d("PAY", "Amount       : ${response.txnamount}")
                        Log.d("PAY", "Card         : ${response.cardno}")
                        Log.d("PAY", "Brand        : ${response.cardbrand}")
                        Log.d("PAY", "TID          : ${response.tid}")
                        Log.d("PAY", "MID          : ${response.mid}")
                    } else {

                        UIHelper.showErrorDialog(context,getString(R.string.error), "Void Declined : ${response.responseMessage}")
                    }



                }
            }
    }

    private fun showError(throwable: Throwable) {
        val actual = throwable.cause ?: throwable

        Log.e("LOOP", "Terminal Error", actual)

        Toast.makeText(
            requireContext(),
            actual.message ?: "Unknown Error",
            Toast.LENGTH_LONG
        ).show()
    }


    private fun performPayment(amount: String){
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
}