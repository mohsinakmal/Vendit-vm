package com.ys.vendingif.Helper;


import static com.ys.vendingif.Activities.VenditMainActivity.navController;

import androidx.fragment.app.FragmentManager;
import androidx.navigation.NavOptions;

import com.ys.vendingif.Dialog.SummaryDialogFragment;
import com.ys.vendingif.R;

public class OpenFragment {
    public static void callOpenSummary(FragmentManager fragmentManager){
        SummaryDialogFragment insertionDialogFragment = new SummaryDialogFragment();
        insertionDialogFragment.show(fragmentManager, "summary dialog");
    }
    public static void moveToProducts(boolean isConfig) {

        NavOptions navOptions = new NavOptions.Builder()
                //.setEnterAnim(R.anim.slide_from_right_to_left)
                .setPopEnterAnim(R.anim.slide_from_left_to_right)
                .build();
        if (isConfig){
            navController.navigate(R.id.configFragment, null, navOptions);
        }else {
            navController.navigate(R.id.productFragment, null, navOptions);
        }
    }
}
