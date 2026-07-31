package com.ys.vendingif.Helper;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.ys.vendingif.R;


public class LanguageConversionHelper {

    public interface OnLanguageListener {
        void onLanguage(String language);
    }
    public OnLanguageListener listener;

    public void setListener(OnLanguageListener listener){
        this.listener = listener;
    }
    public void setLanguage(View rootView) {
        TextView engBtn = rootView.findViewById(R.id.txtEng);
        TextView urduBtn = rootView.findViewById(R.id.txtUrd);
        ConstraintLayout languageCv = rootView.findViewById(R.id.languageCv);

        SharedPreferences langSharedPreferences = rootView.getContext().getSharedPreferences("languageState", Context.MODE_PRIVATE);
        SharedPreferences.Editor lanEditor = langSharedPreferences.edit();
        String currentLanguage = langSharedPreferences.getString("isLanguage", "en");
        updateLanguageUI(rootView.getContext(),currentLanguage,engBtn,urduBtn);

        View fullRoot = ((Activity) rootView.getContext()).getWindow().getDecorView().getRootView();

        fullRoot.post(() -> {
            if (currentLanguage.equals("en")) {
                applyFont(fullRoot, "en");
            } else {
                applyFont(fullRoot, "ur");
            }
        });

        languageCv.setOnClickListener(view -> {

            String currentLan = langSharedPreferences.getString("isLanguage", "en");

            if (currentLan.equals("en")){
                urduBtn.setTextColor(ContextCompat.getColor(rootView.getContext(),R.color.red));
                engBtn.setTextColor(ContextCompat.getColor(rootView.getContext(),R.color.l_black));
                onLanguageSelected(rootView.getContext(),engBtn,urduBtn,"ur", lanEditor);
                applyFont(fullRoot, "ur");
            }else {
                urduBtn.setTextColor(ContextCompat.getColor(rootView.getContext(),R.color.l_black));
                engBtn.setTextColor(ContextCompat.getColor(rootView.getContext(),R.color.red));
                onLanguageSelected(rootView.getContext(),engBtn,urduBtn,"en", lanEditor);
                applyFont(fullRoot, "en");
            }
        });



//        engBtn.setOnClickListener(v -> {
//            urduBtn.setTextColor(ContextCompat.getColor(rootView.getContext(),R.color.l_black));
//            engBtn.setTextColor(ContextCompat.getColor(rootView.getContext(),R.color.red));
//            onLanguageSelected(rootView.getContext(),engBtn,urduBtn,"en", lanEditor);
//        });
//        urduBtn.setOnClickListener(v -> {
//            urduBtn.setTextColor(ContextCompat.getColor(rootView.getContext(),R.color.red));
//            engBtn.setTextColor(ContextCompat.getColor(rootView.getContext(),R.color.l_black));
//            onLanguageSelected(rootView.getContext(),engBtn,urduBtn,"ur", lanEditor);
//        });
    }


    public static void applyFont(View rootView, String language) {
        if (rootView instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) rootView;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyFont(group.getChildAt(i), language);
            }
        } else if (rootView instanceof TextView) {
            TextView tv = (TextView) rootView;

            if ("urdu_text".equals(tv.getTag())) {
                Typeface typeface;
                if (language.equals("ur")) {
                    typeface = ResourcesCompat.getFont(rootView.getContext(), R.font.pak_nastaleeq_regular);
                } else {
                    typeface = ResourcesCompat.getFont(rootView.getContext(), R.font.inter_medium);
                }
                tv.setTypeface(typeface);
            }
        }
    }

    public void setLanguageOnProductScreen(View rootView) {
        View fullRoot = ((Activity) rootView.getContext()).getWindow().getDecorView().getRootView();
        TextView languageTxt = rootView.findViewById(R.id.languageTxt);
        SharedPreferences langSharedPreferences = rootView.getContext().getSharedPreferences("languageState", Context.MODE_PRIVATE);
        SharedPreferences.Editor lanEditor = langSharedPreferences.edit();

        String currentLanguage1 = langSharedPreferences.getString("isLanguage", "en");

        fullRoot.post(() -> {
            if (currentLanguage1.equals("en")) {
                applyFont(fullRoot, "en");
            } else {
                applyFont(fullRoot, "ur");
            }
        });

        languageTxt.setOnClickListener(v -> {
            String currentLanguage = langSharedPreferences.getString("isLanguage", "en");
            if (currentLanguage.equals("en")){
                onLanguageSelected("ur", lanEditor);
                applyFont(fullRoot, "ur");
            }else {
                onLanguageSelected("en", lanEditor);
                applyFont(fullRoot, "en");
            }

        });
    }

    public void onLanguageSelected(String language, SharedPreferences.Editor lanEditor) {
        lanEditor.putString("isLanguage", language);
        lanEditor.apply();
        listener.onLanguage(language);
        LocalDataManager.getInstance().putString("languageSelected",language);
    }
    public void onLanguageSelected(Context context,TextView eng_btn,TextView urdu_flag,String language, SharedPreferences.Editor lanEditor) {
        updateLanguageUI(context,language,eng_btn,urdu_flag);
        lanEditor.putString("isLanguage", language);
        lanEditor.apply();
        listener.onLanguage(language);
        LocalDataManager.getInstance().putString("languageSelected",language);
    }
    public static void updateLanguageUI(Context context,String selectedLanguage, TextView eng_btn, TextView urdu_flag) {
        switch (selectedLanguage) {
            case "en":
                eng_btn.setTextColor(ContextCompat.getColor(context,R.color.red));
                urdu_flag.setTextColor(ContextCompat.getColor(context,R.color.l_black));
                break;
            case "ur":
                urdu_flag.setTextColor(ContextCompat.getColor(context,R.color.red));
                eng_btn.setTextColor(ContextCompat.getColor(context,R.color.l_black));
                break;
        }
    }

}
