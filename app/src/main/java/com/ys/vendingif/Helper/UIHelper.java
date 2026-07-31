package com.ys.vendingif.Helper;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.ys.vendingif.R;

import cn.pedant.SweetAlert.SweetAlertDialog;

public class UIHelper {
    public static Dialog processDialog;

    public interface OnDialog {
        void onYes();

        void onNo();
    }
    public static void showErrorDialog(Context context,String title, String content, int type) {

        final SweetAlertDialog sd = new SweetAlertDialog(context, type)
                .setTitleText(title)
                .setContentText(content);
        sd.show();
    }
    public static void showErrorDialog(Context context, String title, String content) {

        processDialog = new Dialog(context);
        processDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        processDialog.setContentView(R.layout.error_type_dialog);
        processDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        Button btnContinue = processDialog.findViewById(R.id.button7);
        TextView contentTextView = processDialog.findViewById(R.id.pass);
        TextView titleTextView = processDialog.findViewById(R.id.textView32);

        titleTextView.setText("" + title);
        contentTextView.setText("" + content);

        btnContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismissWithAnimation();
            }
        });
        processDialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        processDialog.getWindow().getAttributes().windowAnimations = R.style.cartDialogAnimation;
        processDialog.setCancelable(false);
        processDialog.show();

    }
    /*public static void showSuccessDialog(Context context,String title, String content, int type) {

        final SweetAlertDialog sd = new SweetAlertDialog(context, type)
                .setTitleText(title)
                .setContentText(content);
        sd.show();
    }*/

    public static Toast showLongToast(Context context, String message) {
        Toast toast = Toast.makeText(context, message, Toast.LENGTH_LONG);
        toast.show();
        return toast;
    }
    public static void showConfirmationDialog(Context context, String title, String content, int type,OnDialog onDialog) {
        dismissProcessDialog();
        processDialog = new Dialog(context);
        processDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        processDialog.setContentView(R.layout.confirmation_dialog);
        processDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        Button btnYes = processDialog.findViewById(R.id.yesBtn);
        Button btnNo = processDialog.findViewById(R.id.noBtn);
        TextView contentTextView = processDialog.findViewById(R.id.pass);
        TextView tvTitle = processDialog.findViewById(R.id.textView32);

        if (type == 1){
            btnYes.setText(context.getString(R.string.confirm));
        }else {
            btnYes.setText(context.getString(R.string.yes_remove));
        }

        contentTextView.setText("" + content);
        tvTitle.setText("" + title);

        btnYes.setOnClickListener(view -> {
            if (DebounceClickHandler.getInstance().isAllowed()){
                if (onDialog != null) {
                    onDialog.onYes();
                }
            }
        });
        btnNo.setOnClickListener(view -> {
            if (DebounceClickHandler.getInstance().isAllowed()){
                if (onDialog != null) {
                    onDialog.onNo();
                }
            }
        });


        View core_view = processDialog.getWindow().getDecorView();
        core_view.setSystemUiVisibility(CommonUtils.hide_system_bars(core_view));
        processDialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
        processDialog.getWindow().getAttributes().windowAnimations = R.style.cartDialogAnimation;
        processDialog.setCancelable(false);

        processDialog.show();
    }

    public static void dismissProcessDialog(){
        if (processDialog != null && processDialog.isShowing()){
            processDialog.dismiss();
        }
    }
    public static void dismissWithAnimation() {
        if (processDialog.findViewById(R.id.comCons).getVisibility() == View.VISIBLE) {
            ObjectAnimator animator = ObjectAnimator.ofFloat(processDialog.findViewById(R.id.comCons), "translationX", -processDialog.findViewById(R.id.comCons).getWidth());
            animator.setDuration(300);
            animator.setInterpolator(new DecelerateInterpolator());
            animator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    processDialog.findViewById(R.id.comCons).setVisibility(View.GONE);
                    // now dismiss the dialog with exit animation
                    if (processDialog != null && processDialog.isShowing()) {
                        dismissProcessDialog();

                    }
                }
            });
            animator.start();
        } else {
            dismissProcessDialog();
        }
    }
    public static void keyboardHide(View view, Context context) {
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
    public static void showSuccessDialog(Context context, String title) {

        processDialog = new Dialog(context);
        processDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        processDialog.setContentView(R.layout.success_type_dialog);
        processDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        Button btnContinue = processDialog.findViewById(R.id.button7);
        TextView contentTextView = processDialog.findViewById(R.id.pass);
        TextView titleTextView = processDialog.findViewById(R.id.textView32);

        titleTextView.setText("" + title);

        btnContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismissWithAnimation();
            }
        });
        processDialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        processDialog.getWindow().getAttributes().windowAnimations = R.style.cartDialogAnimation;
        processDialog.setCancelable(false);
        processDialog.show();

    }
}
