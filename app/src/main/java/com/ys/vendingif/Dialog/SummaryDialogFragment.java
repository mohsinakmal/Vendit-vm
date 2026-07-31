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
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.DialogFragment;
import androidx.navigation.NavOptions;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.ys.vendingif.Adapter.Summary.SummaryAdapter;
import com.ys.vendingif.DbModel.Products;
import com.ys.vendingif.Helper.CommonUtils;
import com.ys.vendingif.R;
import com.ys.vendingif.SqlLiteDb.ApplicationDAL;

import java.util.ArrayList;
import java.util.List;

public class SummaryDialogFragment extends  DialogFragment  {

    public SummaryDialogFragment() {
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
            dialog.getWindow().getAttributes().windowAnimations = R.style.cartDialogAnimation;
        }
        return dialog;
    }

    View v;
    ConstraintLayout carContainer;
    List<Products> productsList = new ArrayList<>();
    RecyclerView rvProduct;
    Handler handler;
    Runnable runnable;

    int subtotal;
    private static final int taxPercentage = 7;
    TextView subtotalTxt,taxTxt,totalTxt;
    double total = 0;
    @Nullable
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        v = inflater.inflate(R.layout.summary_dialog, container, false);

        carContainer = v.findViewById(R.id.qr_dialog_container);
        rvProduct = v.findViewById(R.id.recyclerView);

        initView();
        loadItems();
        startProgressAnimation();
        return v;
    }
    private void loadItems(){
        ApplicationDAL applicationDAL = new ApplicationDAL(getContext());
        productsList = applicationDAL.getProductsForCart();
        SummaryAdapter productsAdapter = new SummaryAdapter(getContext(), productsList);
        rvProduct.setLayoutManager(new LinearLayoutManager(getContext()));
        rvProduct.setHasFixedSize(true);
        rvProduct.setAdapter(productsAdapter);
        cartCalculation();
    }
    private void setValues(){

        subtotalTxt.setText(getString(R.string.cart_total_)+" "+"Rs. " + subtotal);

        double tax = (Double.valueOf(subtotal) * taxPercentage) / 100.0;
        taxTxt.setText(getString(R.string.tax_)+" "+"Rs. " + CommonUtils.formatTwoDecimal(tax));

        total = subtotal + tax;
        totalTxt.setText(getString(R.string.total) + " Rs. " + CommonUtils.formatTwoDecimal(total));
    }
    private void cartCalculation(){
        int price = 0;
        subtotal = 0;
        for (Products products1: productsList){
            if (products1.getSelectedQty() > 0){
                price = Integer.parseInt(products1.getSellingPrice()) * products1.getSelectedQty();
                subtotal += price;
            }
        }
        setValues();
    }
    private void initView() {
        handler = new Handler(Looper.getMainLooper());
        runnable = new Runnable() {
            @Override
            public void run() {
                moveToPayment();
            }
        };
        handler.postDelayed(runnable,10000);

        subtotalTxt = v.findViewById(R.id.subTotalTxt);
        taxTxt = v.findViewById(R.id.taxTxt);
        totalTxt = v.findViewById(R.id.totalAmountTxt);
    }
    private void moveToPayment() {
        dismissWithAnimation();
        NavOptions navOptions = new NavOptions.Builder()
                .setEnterAnim(R.anim.slide_from_right_to_left)
                .setPopEnterAnim(R.anim.slide_from_left_to_right)
                .build();

        navController.navigate(R.id.itemDispensingFragment, null, navOptions);
    }
    private void startProgressAnimation() {
        ProgressBar progressBar = v.findViewById(R.id.downloadProgress);

        ObjectAnimator animator = ObjectAnimator.ofInt(progressBar, "progress", 0, 100);
        animator.setDuration(10000); // 5 seconds
        animator.setInterpolator(new LinearInterpolator());
        animator.start();
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        getDialog().getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
        View core_view = getDialog().getWindow().getDecorView();
        core_view.setSystemUiVisibility(CommonUtils.hide_system_bars(core_view));
        getDialog().setCancelable(true);
        getDialog().setCanceledOnTouchOutside(true);

    }
    private void dismissWithAnimation() {
        if (carContainer.getVisibility() == View.VISIBLE) {
            ObjectAnimator animator = ObjectAnimator.ofFloat(carContainer, "translationX", -carContainer.getWidth());
            animator.setDuration(300);
            animator.setInterpolator(new DecelerateInterpolator());
            animator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    carContainer.setVisibility(View.GONE);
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
    @Override
    public void onDismiss(@NonNull DialogInterface dialog) {
        super.onDismiss(dialog);
        handler.removeCallbacks(runnable);
    }
}