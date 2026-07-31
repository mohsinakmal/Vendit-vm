package com.ys.vendingif.Fragments;



import static com.ys.vendingif.Activities.VenditMainActivity.navController;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.PasswordTransformationMethod;
import android.text.method.SingleLineTransformationMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.navigation.NavOptions;

import com.ys.vendingif.DbModel.CategoryModel;
import com.ys.vendingif.DbModel.Products;
import com.ys.vendingif.Helper.DebounceClickHandler;
import com.ys.vendingif.Helper.LocalDataManager;
import com.ys.vendingif.Helper.UIHelper;
import com.ys.vendingif.R;
import com.ys.vendingif.SqlLiteDb.ApplicationDAL;
import com.ys.vendingif.databinding.ConfigFragmentBinding;

import java.util.ArrayList;
import java.util.List;

public class ConfigFragment extends Fragment {

    public ConfigFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    ConfigFragmentBinding binding;
    int vendingId;
    boolean isVisible = false;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = ConfigFragmentBinding.inflate(inflater, container, false);

        clickListener();
        initView();
        return binding.getRoot();
    }

    private void initView() {

    }

    private void clickListener() {
        binding.mainContainer.setOnClickListener(view -> {
            UIHelper.keyboardHide(view, getContext());
        });
        binding.saveBtn.setOnClickListener(view -> {
            if (DebounceClickHandler.getInstance().isAllowed()) {
                String vendingId = binding.edtVendingId.getText().toString();
                String email = binding.edtEmail.getText().toString();
                String password = binding.edtPassword.getText().toString();

                if (vendingId.isEmpty() || email.isEmpty() || password.isEmpty()) {
                    UIHelper.showErrorDialog(getContext(), getString(R.string.error), getString(R.string.fields_req));
                } else {
                    LocalDataManager.getInstance().putInt("vendingId", Integer.parseInt(vendingId));
                    LocalDataManager.getInstance().putBoolean("isDeviceConfigured", true);
                    moveFragment(Integer.parseInt(vendingId));
                    insertMenu();
                }
            }
        });
        vendingId = LocalDataManager.getInstance().getInt("vendingId");
        if (vendingId != 0) {
            binding.backBtn.setVisibility(View.VISIBLE);
            binding.backBtn.setOnClickListener(view -> {
                moveFragment(vendingId);
            });
        } else {
            binding.backBtn.setVisibility(View.GONE);
        }
        binding.showPassBtn.setOnClickListener(view -> {
            if (binding.edtPassword.getTransformationMethod().getClass().getSimpleName().equals("PasswordTransformationMethod")) {
                binding.edtPassword.setTransformationMethod(new SingleLineTransformationMethod());
                binding.showPassBtn.setBackgroundResource(R.drawable.passhow1);
            } else {
                binding.edtPassword.setTransformationMethod(new PasswordTransformationMethod());
                binding.showPassBtn.setBackgroundResource(R.drawable.passhide1);
            }
            binding.edtPassword.setSelection(binding.edtPassword.getText().length());
        });
        binding.syncProdCons.setOnClickListener(view -> {
            if (DebounceClickHandler.getInstance().isAllowed()) {
                boolean isDeviceConfigured = LocalDataManager.getInstance().getBoolean("isDeviceConfigured");

                if (!isDeviceConfigured) {
                    UIHelper.showErrorDialog(getContext(), getString(R.string.error), getString(R.string.kindly_register));
                } else {
                    UIHelper.showSuccessDialog(getContext(), getString(R.string.products_synced_successfully));
                }
            }
        });
        binding.syncAdsCons.setOnClickListener(view -> {
            if (DebounceClickHandler.getInstance().isAllowed()) {
                boolean isDeviceConfigured = LocalDataManager.getInstance().getBoolean("isDeviceConfigured");

                if (!isDeviceConfigured) {
                    UIHelper.showErrorDialog(getContext(), getString(R.string.error), getString(R.string.kindly_register));
                } else {
                    UIHelper.showSuccessDialog(getContext(), getString(R.string.advertisement_synced_successfully));
                }
            }
        });
        binding.androidSettingId.setOnClickListener(view -> {
            Intent intent = new Intent(android.provider.Settings.ACTION_SETTINGS);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        });
        binding.testDispenseCons.setOnClickListener(view -> {
            moveToTestDispense(1);
        });
        binding.testPaymentCons.setOnClickListener(view -> {
            moveToTestDispense(2);
        });
        binding.voidPaymentCons.setOnClickListener(view -> {
            moveToTestDispense(3);
        });
        binding.testDisPaymentCons.setOnClickListener(view -> {
            moveToTestDispense(4);
        });
        binding.seeMoreBtn.setOnClickListener(view -> {
            if (isVisible){
                isVisible = false;
                binding.moreCons.setVisibility(View.GONE);
                binding.seeMoreTxt.setText(getString(R.string.see_more));
            }else {
                isVisible = true;
                binding.moreCons.setVisibility(View.VISIBLE);
                binding.seeMoreTxt.setText(getString(R.string.see_less));
            }
        });
        if (isVisible){
            isVisible = false;
            binding.moreCons.setVisibility(View.GONE);
            binding.seeMoreTxt.setText(getString(R.string.see_more));
        }
    }

    private void moveFragment(int vending) {
        NavOptions navOptions = new NavOptions.Builder()
                .setEnterAnim(R.anim.slide_from_right_to_left)
                .setPopEnterAnim(R.anim.slide_from_left_to_right)
                .build();
        if (vending == 1) {
            navController.navigate(R.id.bannerFragment, null, navOptions);
        } else if (vending == 2) {
            navController.navigate(R.id.videoFragment, null, navOptions);
        } else if (vending == 3) {
            navController.navigate(R.id.bannerVideoFragment, null, navOptions);
        } else {
            UIHelper.showErrorDialog(getContext(), getString(R.string.error), getString(R.string.please_enter_valid_vending_id_));
        }
    }
    private void moveToTestDispense(int destination) {
        NavOptions navOptions = new NavOptions.Builder()
                .setEnterAnim(R.anim.slide_from_right_to_left)
                .setPopEnterAnim(R.anim.slide_from_left_to_right)
                .build();
        if (destination == 1) {
            navController.navigate(R.id.testDispenseFragment, null, navOptions);
        } else if (destination == 2) {
            navController.navigate(R.id.testPaymentFragment, null, navOptions);
        } else if (destination == 3) {
            navController.navigate(R.id.voidPaymentFragment, null, navOptions);
        } else if (destination == 4) {
            navController.navigate(R.id.testPaymentDispenseFragment, null, navOptions);
        }
    }

    private void insertMenu() {
        ApplicationDAL applicationDAL = new ApplicationDAL(getContext());
        applicationDAL.truncateMenuDbs();
        List<Products> productsList = new ArrayList<>();
        /*productsList.add(new Products("6", "111", "Lay’s Magic Masala", "121", 1, 0, R.drawable.lays_img, true));
        productsList.add(new Products("6", "222", "Nachoz Spicy Cheese", "110", 2, 0, R.drawable.nachos_img, true));*/

        productsList.add(new Products("1", "8", "Lay’s Magic Masala", "200", "1", 0, R.drawable.lays_img, true));
        productsList.add(new Products("1", "9", "Maza Mango Drink", "85", "2", 0, R.drawable.maza_img, true));
        productsList.add(new Products("1", "10", "Nachoz Spicy Cheese", "110", "3", 0, R.drawable.product_img_place_holder, true));
        productsList.add(new Products("1", "11", "Lay’s Magic Masala", "200", "4", 0, R.drawable.lays_img, false));
        productsList.add(new Products("1", "13", "Kitkat bar", "210", "5-6", 0, R.drawable.kitkat, true));
        productsList.add(new Products("1", "14", "Lay’s Magic Masala", "200", "7", 0, R.drawable.lays_img, true));
        productsList.add(new Products("1", "15", "Pringles Red", "85", "8-9", 0, R.drawable.pringles, true));
        productsList.add(new Products("1", "17", "Lay’s Magic Masala", "200", "10", 0, R.drawable.lays_img, true));

        productsList.add(new Products("2", "320", "protein bar", "210", "11-12", 0, R.drawable.protein_bar, true));
        productsList.add(new Products("2", "322", "Lay’s Magic Masala", "200", "13", 0, R.drawable.lays_img, false));
        productsList.add(new Products("2", "323", "Nachoz Spicy Cheese", "110", "14", 0, R.drawable.nachos_img, true));
        productsList.add(new Products("2", "324", "Pringles Red", "85", "15-16", 0, R.drawable.pringles, true));
        productsList.add(new Products("2", "326", "Nachoz Spicy Cheese", "110", "17", 0, R.drawable.nachos_img, true));
        productsList.add(new Products("2", "327", "Maza Mango Drink", "85", "18", 0, R.drawable.maza_img, true));
        productsList.add(new Products("2", "328", "Lay’s Magic Masala", "200", "19", 0, R.drawable.lays_img, true));
        productsList.add(new Products("2", "329", "Nachoz Spicy Cheese", "110", "20", 0, R.drawable.nachos_img, true));

        productsList.add(new Products("3", "421", "Lay’s Magic Masala", "140", "21", 0, R.drawable.lays_img, true));
        productsList.add(new Products("3", "424", "Nachoz Spicy Cheese", "160", "22", 0, R.drawable.nachos_img, true));
        productsList.add(new Products("3", "422", "Oreo", "120", "23-24", 0, R.drawable.oreo, true));
        productsList.add(new Products("3", "425", "Nachoz Spicy Cheese", "160", "25", 0, R.drawable.nachos_img, true));
        productsList.add(new Products("3", "426", "Maza Mango Drink", "140", "26", 0, R.drawable.maza_img, true));
        productsList.add(new Products("3", "427", "Pringles Red", "85", "27-28", 0, R.drawable.pringles, true));
        productsList.add(new Products("3", "429", "Maza Mango Drink", "120", "29", 0, R.drawable.maza_img, true));
        productsList.add(new Products("3", "430", "Lay’s Magic Masala", "140", "30", 0, R.drawable.lays_img, true));

        productsList.add(new Products("4", "441", "Maza Mango Drink", "120", "31", 0, R.drawable.maza_img, true));
        productsList.add(new Products("4", "464", "Nachoz Spicy Cheese", "170", "32", 0, R.drawable.nachos_img, true));
        productsList.add(new Products("4", "465", "Lay’s Magic Masala", "190", "33", 0, R.drawable.lays_img, true));
        productsList.add(new Products("4", "466", "Maza Mango Drink", "120", "34", 0, R.drawable.maza_img, true));
        productsList.add(new Products("4", "467", "Nachoz Spicy Cheese", "170", "35", 0, R.drawable.nachos_img, true));
        productsList.add(new Products("4", "468", "Lay’s Magic Masala", "190", "36", 0, R.drawable.lays_img, true));
        productsList.add(new Products("4", "469", "Kitkat", "210", "37-38", 0, R.drawable.kitkat, true));
        productsList.add(new Products("4", "471", "Lay’s Magic Masala", "190", "39", 0, R.drawable.lays_img, true));
        productsList.add(new Products("4", "472", "Maza Mango Drink", "120", "40", 0, R.drawable.maza_img, true));

        productsList.add(new Products("5", "549", "Nachoz Spicy Cheese", "125", "41", 0, R.drawable.nachos_img, true));
        productsList.add(new Products("5", "550", "Lay’s Magic Masala", "174", "42", 0, R.drawable.lays_img, true));
        productsList.add(new Products("5", "552", "Oreo", "120", "43-44", 0, R.drawable.oreo, true));
        productsList.add(new Products("5", "553", "Lay’s Magic Masala", "174", "45", 0, R.drawable.lays_img, true));
        productsList.add(new Products("5", "554", "Maza Mango Drink", "110", "46", 0, R.drawable.maza_img, true));
        productsList.add(new Products("5", "555", "Nachoz Spicy Cheese", "125", "47", 0, R.drawable.nachos_img, true));
        productsList.add(new Products("5", "556", "Lay’s Magic Masala", "174", "48", 0, R.drawable.lays_img, true));
        productsList.add(new Products("5", "557", "Kitkat", "210", "49-50", 0, R.drawable.kitkat, true));

        productsList.add(new Products("6", "601", "Lay’s Magic Masala", "200", "51", 0, R.drawable.lays_img, true));
        productsList.add(new Products("6", "602", "Maza Mango Drink", "85", "52", 0, R.drawable.maza_img, true));
        productsList.add(new Products("6", "604", "Pringles Red", "85", "53-54", 0, R.drawable.pringles, true));
        productsList.add(new Products("6", "605", "Maza Mango Drink", "85", "55", 0, R.drawable.maza_img, true));
        productsList.add(new Products("6", "606", "Kitkat bar", "210", "56-57", 0, R.drawable.kitkat, true));
        productsList.add(new Products("6", "608", "Maza Mango Drink", "85", "58", 0, R.drawable.maza_img, true));
        productsList.add(new Products("6", "609", "Nachoz Spicy Cheese", "110", "59", 0, R.drawable.nachos_img, true));
        productsList.add(new Products("6", "610", "Lay’s Magic Masala", "200", "60", 0, R.drawable.lays_img, true));

        /*productsList.add(new Products("555", "1010", "Maza Mango Drink", "85", 3, 0, R.drawable.maza_img, true));
        productsList.add(new Products("555", "1111", "Nachoz Spicy Cheese", "110", 1, 0, R.drawable.product_img_place_holder, true));
        productsList.add(new Products("555", "1212", "Lay’s Magic Masala", "200", 2, 0, R.drawable.lays_img, true));
        productsList.add(new Products("555", "1313", "Nachoz Spicy Cheese", "110", 4, 0, R.drawable.nachos_img, false));
        productsList.add(new Products("555", "1414", "Lay’s Magic Masala", "200", 5, 0, R.drawable.lays_img, true));
        productsList.add(new Products("555", "1515", "Maza Mango Drink", "85", 6, 0, R.drawable.maza_img, true));
        productsList.add(new Products("555", "1616", "Nachoz Spicy Cheese", "110", 7, 0, R.drawable.nachos_img, true));*/
        for (Products products : productsList) {
            applicationDAL.insertProducts(products);
        }
        applicationDAL.insertCategory(new CategoryModel("555", "Top Selling Products"));
    }

}

