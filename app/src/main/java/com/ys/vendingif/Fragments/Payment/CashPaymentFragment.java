package com.ys.vendingif.Fragments.Payment;


import static com.ys.vendingif.Activities.VenditMainActivity.navController;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.ys.vendingif.Fragments.Base.BaseFragment;
import com.ys.vendingif.Helper.CommonUtils;
import com.ys.vendingif.Helper.LocalDataManager;
import com.ys.vendingif.Helper.OpenFragment;
import com.ys.vendingif.databinding.CashPaymentFragmentBinding;

public class CashPaymentFragment extends BaseFragment {

    public CashPaymentFragment() {
        // Required empty public constructor
    }

    private CashPaymentFragmentBinding binding;

    Handler handler;
    Runnable runnable;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = CashPaymentFragmentBinding.inflate(inflater, container, false);
        initView();
        clickedListener();

        return binding.getRoot();
    }

    private void initView() {
        double total = LocalDataManager.getInstance().getDouble("totalAmount");
        binding.totalAmountTxt.setText("Rs. "+ CommonUtils.formatTwoDecimal(total));

        handler = new Handler(Looper.getMainLooper());
        runnable = new Runnable() {
            @Override
            public void run() {
                OpenFragment.callOpenSummary(getParentFragmentManager());
            }
        };
        handler.postDelayed(runnable,5000);
    }

    private void clickedListener() {
        binding.backBtn.setOnClickListener(view -> {
            navController.popBackStack();
        });

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
        handler.removeCallbacks(runnable);
    }
}

