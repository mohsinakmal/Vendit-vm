package com.ys.vendingif.Activities;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.NavGraph;
import androidx.navigation.NavInflater;
import androidx.navigation.Navigation;

import com.hoho.android.usbserial.driver.UsbSerialPort;
import com.ys.vendingif.Helper.LocalDataManager;
import com.ys.vendingif.Keenu.LoopSerialManager;
import com.ys.vendingif.Keenu.LoopTransactionResponse;
import com.ys.vendingif.R;
import com.ys.vendingif.SqlLiteDb.ApplicationDAL;
import com.ys.vendingif.databinding.ActivityMainBinding;
import com.ys.vendingif.databinding.ActivityMainVenditBinding;

import java.math.BigDecimal;


public class VenditMainActivity extends BaseActivity {

    public static NavController navController;
    ActivityMainVenditBinding binding;
    ApplicationDAL applicationDAL;

    LoopSerialManager serialManager;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainVenditBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        initNavController();

    }



    private void initNavController() {
        applicationDAL = new ApplicationDAL(VenditMainActivity.this);
        applicationDAL.resetAllProductQty();
        navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_home_page);
        navController.addOnDestinationChangedListener(new NavController.OnDestinationChangedListener() {
            @Override
            public void onDestinationChanged(@NonNull NavController navController, @NonNull NavDestination navDestination, @Nullable Bundle bundle) {
                Log.d("MyApp", navDestination.getLabel().toString());
                String label = navDestination.getLabel().toString();
            }
        });
        boolean isDeviceConfigured = LocalDataManager.getInstance().getBoolean("isDeviceConfigured");
        NavInflater navInflater = navController.getNavInflater();
        NavGraph navGraph = navInflater.inflate(R.navigation.nav_graph);
        if (isDeviceConfigured) {
            int vendingId = LocalDataManager.getInstance().getInt("vendingId");
            if (vendingId == 1) {
                navGraph.setStartDestination(R.id.bannerFragment);
            } else if (vendingId == 2) {
                navGraph.setStartDestination(R.id.videoFragment);
            } else if (vendingId == 3) {
                navGraph.setStartDestination(R.id.bannerVideoFragment);
            }
        } else {
            navGraph.setStartDestination(R.id.configFragment);
        }
        navController.setGraph(navGraph);

    }
}