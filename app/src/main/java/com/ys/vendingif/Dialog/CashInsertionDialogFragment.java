package com.ys.vendingif.Dialog;


import static com.ys.vendingif.Activities.VenditMainActivity.navController;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.app.Dialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.DialogFragment;
import androidx.navigation.NavOptions;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ys.vendingif.Adapter.Denominations.DenominatorsAdapter;
import com.ys.vendingif.DbModel.DenominatorsModel;
import com.ys.vendingif.Helper.CommonUtils;
import com.ys.vendingif.Helper.DebounceClickHandler;
import com.ys.vendingif.Helper.LocalDataManager;
import com.ys.vendingif.R;

import java.util.ArrayList;
import java.util.List;

public class CashInsertionDialogFragment extends DialogFragment  {

    public CashInsertionDialogFragment() {
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
            dialog.getWindow().getAttributes().windowAnimations = R.style.qrDialogAnimation;
        }
        return dialog;
    }

    View v;
    ConstraintLayout qr_dialog_container;
    List<DenominatorsModel> productsList = new ArrayList<>();
    RecyclerView rvDenomination;
    TextView totalTxt;
    @Nullable
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        v = inflater.inflate(R.layout.cash_insertion_dialog, container, false);

        Button cancelBtn = v.findViewById(R.id.cancelBtn);
        totalTxt = v.findViewById(R.id.totalAmountTxt);
        Button confirmBtn = v.findViewById(R.id.confirmBtn);
        qr_dialog_container = v.findViewById(R.id.qr_dialog_container);
        rvDenomination = v.findViewById(R.id.recyclerView);


        double total = LocalDataManager.getInstance().getDouble("totalAmount");
        totalTxt.setText(getString(R.string.total)+" Rs. "+ CommonUtils.formatTwoDecimal(total));

        cancelBtn.setOnClickListener(view -> {
            if (DebounceClickHandler.getInstance().isAllowed()) {
                dismissWithAnimation();
            }
        });

        confirmBtn.setOnClickListener(view -> {
            dismissWithAnimation();
            moveFragment();
        });
        loadItems();
        getDialog().setCancelable(true);
        return v;
    }
    private void loadItems(){
        productsList.add(new DenominatorsModel(10));
        productsList.add(new DenominatorsModel(50));
        productsList.add(new DenominatorsModel(500));
        productsList.add(new DenominatorsModel(100));
        productsList.add(new DenominatorsModel(1000));
        DenominatorsAdapter productsAdapter = new DenominatorsAdapter(getContext(), productsList);
        rvDenomination.setLayoutManager(new LinearLayoutManager(getContext(),LinearLayoutManager.HORIZONTAL,false));
        rvDenomination.setHasFixedSize(true);

        rvDenomination.setAdapter(productsAdapter);
    }

    private void dismissWithAnimation() {
        if (qr_dialog_container.getVisibility() == View.VISIBLE) {
            // close the container first
            ObjectAnimator animator = ObjectAnimator.ofFloat(qr_dialog_container, "translationX", -qr_dialog_container.getWidth());
            animator.setDuration(300);
            animator.setInterpolator(new DecelerateInterpolator());
            animator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    qr_dialog_container.setVisibility(View.GONE);
                    // now dismiss the dialog with exit animation
                    if (getDialog() != null && getDialog().isShowing()) {
                        dismiss();

                    }
                }
            });
            animator.start();
        } else {
            dismiss();
        }
    }

    private void moveFragment(){
        NavOptions navOptions = new NavOptions.Builder()
                .setEnterAnim(R.anim.slide_from_right_to_left)
                .build();
        navController.navigate(R.id.cashPaymentFragment, null, navOptions);
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        getDialog().getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
        View core_view = getDialog().getWindow().getDecorView();
        core_view.setSystemUiVisibility(CommonUtils.hide_system_bars(core_view));
        getDialog().setCancelable(true);

    }

    @Override
    public void onDismiss(@NonNull DialogInterface dialog) {
        super.onDismiss(dialog);
    }
}