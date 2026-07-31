package com.ys.vendingif.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.ys.vendingif.Activities.VenditMainActivity;
import com.ys.vendingif.Fragments.Base.BaseFragment;
import com.ys.vendingif.databinding.ThankUFragmentBinding;


public class ThankYouFragment extends BaseFragment {

    public ThankYouFragment() {
        // Required empty public constructor
    }

    private ThankUFragmentBinding binding;

    Handler handler;
    Runnable runnable;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = ThankUFragmentBinding.inflate(inflater, container, false);
        initView();
        clickedListener();

        return binding.getRoot();
    }

    private void initView() {

        handler = new Handler(Looper.getMainLooper());
        runnable = new Runnable() {
            @Override
            public void run() {
                moveToMain();
            }
        };
        handler.postDelayed(runnable,20000);
    }

    private void clickedListener() {
        binding.btnDone.setOnClickListener(view -> {
            moveToMain();
        });
    }
    private void moveToMain(){
        Intent intent = new Intent(requireContext(), VenditMainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacks(runnable);
        binding = null;
    }
}

