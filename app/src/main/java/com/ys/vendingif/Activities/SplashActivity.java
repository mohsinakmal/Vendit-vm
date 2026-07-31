package com.ys.vendingif.Activities;


import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import com.ys.vendingif.R;

import java.util.Locale;


public class SplashActivity extends AppCompatActivity {

    private View core_view;
    public static final int REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSION = 502;
    private static final int REQUEST_FINE_LOCATION_PERMISSION = 1;
    private static final int REQUEST_CODE_INSTALL_PACKAGES = 1;
    private static final int WRITE_SETTINGS_REQUEST_CODE = 124;

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            core_view.setSystemUiVisibility(hide_system_bars());
        }
    }


    private int hide_system_bars() {
        return View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        core_view = getWindow().getDecorView();
        core_view.setOnSystemUiVisibilityChangeListener(new View.OnSystemUiVisibilityChangeListener() {
            @Override
            public void onSystemUiVisibilityChange(int visibility) {
                if (visibility == 0) {
                    core_view.setSystemUiVisibility(hide_system_bars());
                }
            }
        });

        setBgAndLogo();
    }

    private void setBgAndLogo() {

        ImageView logo = findViewById(R.id.mainLogo);
        ImageView venditText = findViewById(R.id.venditTxtImg);

        venditText.setVisibility(View.INVISIBLE);

        Animation logoAnim = AnimationUtils.loadAnimation(this, R.anim.logo_bounce_fade);
        Animation textAnim = AnimationUtils.loadAnimation(this, R.anim.text_slide_fade);

// Start logo animation
        logo.startAnimation(logoAnim);

        logoAnim.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) { }

            @Override
            public void onAnimationEnd(Animation animation) {
                venditText.setVisibility(View.VISIBLE);
                venditText.startAnimation(textAnim);
            }

            @Override
            public void onAnimationRepeat(Animation animation) { }
        });
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private boolean checkAllPermissions() {
        if (!checkOverlayPermission()) {
            return false;
        }
        if (!checkReadWriteAllFileAccessPermission()) {
            return false;
        }
        if (!checkWriteExternalStoragePermission()) {
            return false;
        }
        if (!checkWriteSettingsPermission()) {
            return false;
        }
        if (!checkDownloadSourcePermission()) {
            return false;
        }
        return true;
    }

    private boolean checkOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, 232);
            return false;
        }
        return true;
    }

    private boolean checkReadWriteAllFileAccessPermission() {
        if (Build.VERSION.SDK_INT >= 30) {
            if (!Environment.isExternalStorageManager()) {
                Intent getPermission = new Intent();
                getPermission.setAction(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                startActivity(getPermission);
                return false;
            }
        }
        return true;
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private boolean checkWriteSettingsPermission() {
        if (!Settings.System.canWrite(this)) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, WRITE_SETTINGS_REQUEST_CODE);
            return false;
        }
        return true;
    }

    private boolean checkWriteExternalStoragePermission() {
        if (Build.VERSION.SDK_INT >= 23) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13 (API level 33) or later
                if (checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.READ_MEDIA_IMAGES}, REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSION);
                    return false;
                }
            } else {
                if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSION);
                    return false;
                }
            }
        }
        return true;
    }

    private void loadScreen() {

        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(SplashActivity.this, VenditMainActivity.class);
                startActivity(intent);
                finish();
            }

        }, 5000);
    }

    private boolean checkDownloadSourcePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (!getPackageManager().canRequestPackageInstalls()) {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES);
                    startActivity(intent);
                    return false;
                } else {
                    return true;
                }
            }
        }
        return true;
    }

    public void loadLocale() {
        SharedPreferences prefs = getSharedPreferences("languageState", Activity.MODE_PRIVATE);
        String language = prefs.getString("isLanguage", "en");
        setLocale(language);
        Log.d("MyApp", "language " + language);
    }

    public void setLocale(String lang) {
        Locale locale = new Locale(lang);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        getBaseContext().getResources().updateConfiguration(config, getBaseContext().getResources().getDisplayMetrics());
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    protected void onResume() {
        super.onResume();
//        if (checkAllPermissions()) {
//
//        }
        loadScreen();
        loadLocale();
    }

}