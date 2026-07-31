package com.ys.vendingif.Fragments.Payment;


import static com.ys.vendingif.Activities.VenditMainActivity.navController;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;

import com.ys.vendingif.DispenseUtils.DispenseConstants;
import com.ys.vendingif.Helper.CommonUtils;
import com.ys.vendingif.Helper.LocalDataManager;
import com.ys.vendingif.Helper.OpenFragment;
import com.ys.vendingif.Sdk.Payment.KeenuSerialManager;
import com.ys.vendingif.databinding.CardPaymentFragmentBinding;


public class CardPaymentFragment extends Fragment {

    public CardPaymentFragment() {
        // Required empty public constructor
    }

    private CardPaymentFragmentBinding binding;
    Handler handler;
    Runnable runnable;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = CardPaymentFragmentBinding.inflate(inflater, container, false);
        initView();
        clickedListener();

        return binding.getRoot();
    }
    private void initView() {
        double total = LocalDataManager.getInstance().getDouble("totalAmount");
        binding.totalAmountTxt.setText("Rs. "+ CommonUtils.formatTwoDecimal(total));

//        KeenuSerialManager keenu = new KeenuSerialManager();
//
//        new Thread(() -> {
//            try {
//                boolean connected = keenu.connect(DispenseConstants.paymentPort);
//
//                if (!connected) {
//                    Log.e("KEENU", "Connection failed");
//                    return;
//                }
//
//                String echoResponse = keenu.sendEcho();
//                Log.d("KEENU_ECHO", echoResponse);
//
//                String paymentResponse = keenu.sendSale(total);
//                Log.d("KEENU_PAYMENT", paymentResponse);
//
//                if (keenu.isPaymentSuccess(paymentResponse)) {
//                    Log.d("KEENU", "Payment Success");
//                } else {
//                    Log.d("KEENU", "Payment Failed / Timeout / Declined");
//                }
//
//            } catch (Exception e) {
//                Log.e("KEENU", "Error: " + e.getMessage());
//            }
//        }).start();

    }
    private void clickedListener() {
        binding.backBtn.setOnClickListener(view -> {
            navController.popBackStack();
        });
        handler = new Handler(Looper.getMainLooper());
        runnable = new Runnable() {
            @Override
            public void run() {
                OpenFragment.callOpenSummary(getParentFragmentManager());
            }
        };
        handler.postDelayed(runnable,5000);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
        handler.removeCallbacks(runnable);
    }
}

