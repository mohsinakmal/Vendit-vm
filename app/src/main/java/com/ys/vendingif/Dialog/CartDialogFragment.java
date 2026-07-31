package com.ys.vendingif.Dialog;


import static com.ys.vendingif.Activities.VenditMainActivity.navController;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LayoutAnimationController;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.DialogFragment;
import androidx.navigation.NavOptions;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ys.vendingif.Adapter.CartProductsAdapter;
import com.ys.vendingif.DbModel.Products;
import com.ys.vendingif.Helper.CommonUtils;
import com.ys.vendingif.Helper.DebounceClickHandler;
import com.ys.vendingif.Helper.LocalDataManager;
import com.ys.vendingif.Interface.OnCartProductListener;
import com.ys.vendingif.Interface.OnProductSelectedListener;
import com.ys.vendingif.R;
import com.ys.vendingif.SqlLiteDb.ApplicationDAL;

import java.util.ArrayList;
import java.util.List;

public class CartDialogFragment extends  DialogFragment implements OnProductSelectedListener {

    public CartDialogFragment() {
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

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        getDialog().getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
        View core_view = getDialog().getWindow().getDecorView();
        core_view.setSystemUiVisibility(CommonUtils.hide_system_bars(core_view));
        getDialog().setCancelable(true);

    }
    View v;
    ConstraintLayout carContainer;
    List<Products> productsList = new ArrayList<>();
    RecyclerView rvProduct;
    Button btnPayNow;
    int subtotal;
    TextView subtotalTxt,taxTxt,totalTxt;
    private static final int taxPercentage = 7;
    double total;
    OnCartProductListener onCartProductListener;
    ApplicationDAL applicationDAL;
    public CartDialogFragment(int subtotal,OnCartProductListener onCartProductListener) {
        this.subtotal = subtotal;
        this.onCartProductListener = onCartProductListener;
    }

    @Nullable
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        v = inflater.inflate(R.layout.cart_panel_dialog, container, false);

        ImageView backBtn = v.findViewById(R.id.backBtn);
        ConstraintLayout btnClose = v.findViewById(R.id.button10);
        carContainer = v.findViewById(R.id.carContainer);
        rvProduct = v.findViewById(R.id.rvProduct);
        btnPayNow = v.findViewById(R.id.btnPayNow);
        subtotalTxt = v.findViewById(R.id.subTotalTxt);
        taxTxt = v.findViewById(R.id.taxTxt);
        totalTxt = v.findViewById(R.id.totalPrice);

        applicationDAL = new ApplicationDAL(getContext());

        btnClose.setOnClickListener(view -> {
            if (DebounceClickHandler.getInstance().isAllowed()) {
                dismissWithAnimation();
            }
        });
        backBtn.setOnClickListener(view -> {
            if (DebounceClickHandler.getInstance().isAllowed()) {
                dismissWithAnimation();
            }
        });
        btnPayNow.setOnClickListener(view -> {
            moveToPayment();
        });
        loadItems();
        getDialog().setCancelable(true);
        return v;
    }
    private void loadItems(){
        setValues();

        LayoutAnimationController controller = AnimationUtils.loadLayoutAnimation(getContext(), R.anim.layout_bubble_slide_down);
        rvProduct.setLayoutAnimation(controller);
        rvProduct.scheduleLayoutAnimation();

        productsList = applicationDAL.getProductsForCart();
        CartProductsAdapter productsAdapter = new CartProductsAdapter(getContext(), productsList,this);
        rvProduct.setLayoutManager(new LinearLayoutManager(getContext()));
        rvProduct.setHasFixedSize(true);

        rvProduct.setAdapter(productsAdapter);
    }
    private void dismissWithAnimation() {
        if (carContainer.getVisibility() == View.VISIBLE) {
            // close the container first
            ObjectAnimator animator = ObjectAnimator.ofFloat(carContainer, "translationX", carContainer.getWidth());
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

    private void moveToPayment() {
        LocalDataManager.getInstance().putList("cartList",productsList);
        LocalDataManager.getInstance().putDouble("totalAmount",total);
        dismissWithAnimation();
        NavOptions navOptions = new NavOptions.Builder()
                //.setEnterAnim(R.anim.slide_from_right_to_left)
                //.setPopEnterAnim(R.anim.slide_from_left_to_right)
                .build();

        navController.navigate(R.id.paymentFragment, null, navOptions);
    }
    private void setValues(){
        subtotal = applicationDAL.getTotalPriceManual();
        subtotalTxt.setText("Rs. " + subtotal);

        double tax = (Double.valueOf(subtotal) * taxPercentage) / 100.0;
        taxTxt.setText("Rs. " + CommonUtils.formatTwoDecimal(tax)); // shows 2 decimals

        total = subtotal + tax;
        totalTxt.setText(getString(R.string.total) + " Rs. " +  CommonUtils.formatTwoDecimal(total));
    }
    private void cartCalculation(){
        int price = 0;
        subtotal = 0;
        total = 0;
        for (Products products1: productsList){
            if (products1.getSelectedQty() > 0){
                price = Integer.parseInt(products1.getSellingPrice()) * products1.getSelectedQty();
                subtotal += price;

            }
        }
        setValues();
    }
    @Override
    public void onQuantity(Products products) {
        applicationDAL.updateProductQty(products.getId(),products.getSelectedQty());
        cartCalculation();
        onCartProductListener.onProductUpdate(products);
    }

    @Override
    public void onItemRemove(Products products,int pos) {
        applicationDAL.updateProductQty(products.getId(),products.getSelectedQty());
        cartCalculation();
        onCartProductListener.onProductUpdate(products);
        int count = applicationDAL.getItemCount();
        if (count == 0){
           dismiss();
        }
    }
}