package com.ys.vendingif.Fragments.Payment;


import static com.ys.vendingif.Activities.VenditMainActivity.navController;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;

import androidx.cardview.widget.CardView;
import androidx.navigation.NavOptions;

import com.ys.vendingif.Dialog.CashInsertionDialogFragment;
import com.ys.vendingif.Dialog.QrPaymentDialogFragment;
import com.ys.vendingif.Fragments.Base.BaseFragment;
import com.ys.vendingif.Helper.DebounceClickHandler;
import com.ys.vendingif.Helper.UIHelper;
import com.ys.vendingif.R;
import com.ys.vendingif.databinding.PaymentMethodFragmentBinding;


public class PaymentMethodFragment extends BaseFragment {

    public PaymentMethodFragment() {
        // Required empty public constructor
    }

    private PaymentMethodFragmentBinding binding;
    RadioButton[] radios;
    CardView[] cardViews;
    private int selectedIndex = -1;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = PaymentMethodFragmentBinding.inflate(inflater, container, false);
        initView();
        clickedListener();

        return binding.getRoot();
    }

    private void initView() {
        radios = new RadioButton[]{binding.cashRadio, binding.cardRadio, binding.raastRadio, binding.easyRadio};
        cardViews = new CardView[]{binding.cashOption, binding.cardOption, binding.raastOption, binding.easypaisaOption};
        for (int i = 0; i < cardViews.length; i++) {
            final int index = i;
            cardViews[i].setOnClickListener(v -> selectOption(index));
            radios[i].setOnClickListener(v -> selectOption(index));
        }
    }

    private void selectOption(int index) {
        if (selectedIndex == index) {
            selectedIndex = -1;
            radios[index].setChecked(false);
        } else {
            selectedIndex = index;
            for (int i = 0; i < radios.length; i++) {
                radios[i].setChecked(i == index);
            }
        }
    }

    private void clickedListener() {
        binding.backBtn.setOnClickListener(view -> {
            navController.popBackStack();
        });

        binding.confirmBtn.setOnClickListener(view -> {
            if (DebounceClickHandler.getInstance().isAllowed()){
                if (selectedIndex == -1) {
                    UIHelper.showErrorDialog(
                            getContext(),
                            getString(R.string.error),
                            getString(R.string.please_select_payment_meth)
                    );
                    return;
                }
                switch (selectedIndex) {
                    case 0:
                        // Cash selected
                        moveFragment(1);
                        break;
                    case 1:
                        // Card selected
                        moveFragment(2);
                        break;
                    case 2:
                        // Raast selected
                        moveFragment(3);
                        break;
                    case 3:
                        // EasyPaisa selected
                        moveFragment(4);
                        break;
                }
            }
        });
    }

    private void moveFragment(int paymentType) {
        NavOptions navOptions = new NavOptions.Builder()
                .setEnterAnim(R.anim.slide_from_right_to_left)
                .setPopEnterAnim(R.anim.slide_from_left_to_right)
                .build();
        if (paymentType == 1) {
            openCashInsertionDialog();
        } else if (paymentType == 2) {
            navController.navigate(R.id.cardPaymentFragment, null, navOptions);
        } else if (paymentType == 3) {
            openQrDialog();
        } else if (paymentType == 4) {
            openQrDialog();
        }
    }

    private void openQrDialog() {
        QrPaymentDialogFragment qrPaymentDialogFragment = new QrPaymentDialogFragment();
        qrPaymentDialogFragment.show(getParentFragmentManager(), "qr dialog");
    }

    private void openCashInsertionDialog() {
        CashInsertionDialogFragment insertionDialogFragment = new CashInsertionDialogFragment();
        insertionDialogFragment.show(getParentFragmentManager(), "cash dialog");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

