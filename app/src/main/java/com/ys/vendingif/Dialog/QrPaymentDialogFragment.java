package com.ys.vendingif.Dialog;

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
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.DialogFragment;

import com.ys.vendingif.Helper.CommonUtils;
import com.ys.vendingif.Helper.DebounceClickHandler;
import com.ys.vendingif.Helper.OpenFragment;
import com.ys.vendingif.R;

public class QrPaymentDialogFragment extends DialogFragment  {

    public QrPaymentDialogFragment() {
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
    Handler handler;
    Runnable runnable;
    @Nullable
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        v = inflater.inflate(R.layout.qr_payment_dialog, container, false);

        ImageView backBtn = v.findViewById(R.id.backBtn);
        qr_dialog_container = v.findViewById(R.id.qr_dialog_container);


        backBtn.setOnClickListener(view -> {
            if (DebounceClickHandler.getInstance().isAllowed()) {
                dismissWithAnimation();
            }
        });
        handler = new Handler(Looper.getMainLooper());
        runnable = new Runnable() {
            @Override
            public void run() {
                dismissWithAnimation();
                OpenFragment.callOpenSummary(getParentFragmentManager());
            }
        };
        handler.postDelayed(runnable,5000);
        getDialog().setCancelable(true);
        return v;
    }
    private void dismissWithAnimation() {
        if (qr_dialog_container.getVisibility() == View.VISIBLE) {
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
        handler.removeCallbacks(runnable);
    }
}