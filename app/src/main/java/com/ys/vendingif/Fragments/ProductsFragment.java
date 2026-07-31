package com.ys.vendingif.Fragments;


import static com.ys.vendingif.Activities.VenditMainActivity.navController;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ys.vendingif.Adapter.ProductsAdapter;
import com.ys.vendingif.Adapter.TopSellingCategoryAdapter;
import com.ys.vendingif.Adapter.Tray.TrayCategoryAdapter;
import com.ys.vendingif.Adapter.Tray.TrayCountAdapter;
import com.ys.vendingif.DbModel.CategoryModel;
import com.ys.vendingif.DbModel.Products;
import com.ys.vendingif.Dialog.CartDialogFragment;
import com.ys.vendingif.Fragments.Base.BaseFragment;
import com.ys.vendingif.Helper.CommonUtils;
import com.ys.vendingif.Helper.DebounceClickHandler;
import com.ys.vendingif.Helper.LanguageConversionHelper;
import com.ys.vendingif.Helper.UIHelper;
import com.ys.vendingif.Interface.OnProductSelectedListener;
import com.ys.vendingif.R;
import com.ys.vendingif.SqlLiteDb.ApplicationDAL;
import com.ys.vendingif.databinding.ProductsFragmentBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductsFragment extends BaseFragment implements OnProductSelectedListener, LanguageConversionHelper.OnLanguageListener{

    public ProductsFragment() {
        // Required empty public constructor
    }

    ProductsFragmentBinding binding;
    ProductsAdapter productsAdapter;
    List<Products> TopSellingProductsList;
    List<Products> trayCuntList;
    List<CategoryModel> topSellingCatList;
    List<CategoryModel> trayCatList;
    TopSellingCategoryAdapter topSellingCategoryAdapter;
    TrayCategoryAdapter trayCategoryAdapter;
    int total;
    String selectedCatId = "";
    ApplicationDAL applicationDAL;
    int animateOnceProducts = 0;
    private static final int taxPercentage = 7;
    TrayCountAdapter trayCountAdapter;
    boolean isManualSelection = false;
    List<Products> productsList = new ArrayList<>();
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = ProductsFragmentBinding.inflate(inflater, container, false);
        initView();
        clickedListener();

        loadTopSellingProd();
        loadTray();
        initLanguage();
        return binding.getRoot();
    }

    private void initView() {
        applicationDAL = new ApplicationDAL(getContext());
        SharedPreferences prefs = getContext().getSharedPreferences("languageState", Activity.MODE_PRIVATE);
        String language = prefs.getString("isLanguage", "en");
        if (language.equals("en")){
            binding.languageTxt.setText("اردو");
        }else {
            binding.languageTxt.setText("Eng");
        }
        binding.languageTxtContainer.setOnClickListener(view -> {});
    }
    private void initLanguage(){
        LanguageConversionHelper languageConversionHelper = new LanguageConversionHelper();
        languageConversionHelper.setLanguageOnProductScreen(binding.getRoot());
        languageConversionHelper.setListener(this);
    }

    private void clickedListener() {
        binding.productMainContainer.setOnClickListener(view -> {
            UIHelper.keyboardHide(view, getContext());
        });
        binding.backBtn.setOnClickListener(view -> {
            if (DebounceClickHandler.getInstance().isAllowed()) {
                int count = applicationDAL.getItemCount();
                if (count > 0) {
                    UIHelper.showConfirmationDialog(getContext(), getContext().getString(R.string.confirm),
                            getContext().getString(R.string.are_you_sure_you_want_to_go_back), 1, new UIHelper.OnDialog() {
                                @Override
                                public void onYes() {
                                    UIHelper.dismissWithAnimation();
                                    applicationDAL.resetAllProductQty();
                                    navController.popBackStack();
                                }

                                @Override
                                public void onNo() {
                                    UIHelper.dismissWithAnimation();
                                }
                            });
                } else {
                    navController.popBackStack();
                }
            }
        });
        binding.viewCartCons.setOnClickListener(view -> {
            if (DebounceClickHandler.getInstance().isAllowed()) {
                openPanelDialog();
            }
        });

        binding.searchIcon.setOnClickListener(view -> {
            String searchQuery = binding.searchEdt.getText().toString();
            searchProduct(searchQuery);
            UIHelper.keyboardHide(view, getContext());
        });
        binding.clearIcon.setOnClickListener(view -> {
            binding.searchEdt.setText("");

            // hide keyboard
            InputMethodManager imm = (InputMethodManager)
                    requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);

            if (imm != null) {
                imm.hideSoftInputFromWindow(binding.searchEdt.getWindowToken(), 0);
            }

        });

        binding.searchEdt.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    String searchQuery = binding.searchEdt.getText().toString();
                    searchProduct(searchQuery);
                    UIHelper.keyboardHide(v, getContext());
                    return true;
                }
                return false;
            }
        });
        binding.searchEdt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                if (charSequence.length() > 0) {
                    binding.clearIcon.setVisibility(View.VISIBLE);
                    binding.searchIcon.setVisibility(View.GONE);
                } else {
                    binding.clearIcon.setVisibility(View.GONE);
                    binding.searchIcon.setVisibility(View.VISIBLE);
                }

                if (productsAdapter != null) {
                    productsAdapter.search(charSequence.toString());
                }

                /*if (charSequence.toString().isEmpty()) {
                    productsAdapter.search("");
                }*/
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
    }
    private void searchProduct(String query){
        if (!query.isEmpty()){
            productsAdapter.search(query);
        }
    }
    private void loadTopSellingProd(){
        TopSellingProductsList = new ArrayList<>();
        topSellingCatList = new ArrayList<>();
        CategoryModel categoryModel = new CategoryModel();
        categoryModel = applicationDAL.getCategory();
        TopSellingProductsList = applicationDAL.getTopSellingProducts();

        topSellingCatList.add(new CategoryModel(categoryModel.getTitle(),TopSellingProductsList));

        setTopSellingAdapter(topSellingCatList);
    }

    private void setTopSellingAdapter(List<CategoryModel> topSellingCatList){
        topSellingCategoryAdapter = new TopSellingCategoryAdapter(getContext(), topSellingCatList, products -> {
            applicationDAL.updateProductQty(products.getId(),products.getSelectedQty());
            setValues();
        });
        binding.rvTopSellProd.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvTopSellProd.setHasFixedSize(true);

        binding.rvTopSellProd.setAdapter(topSellingCategoryAdapter);
    }

    private void loadProduct(String catId){
        productsList = applicationDAL.getProductsByCategoryId(catId);
        sortProducts(productsList);
    }
    private void sortProducts(List<Products> sortedList){
        if (animateOnceProducts == 0){
            animateOnceProducts++;
            LayoutAnimationController controller = AnimationUtils.loadLayoutAnimation(getContext(), R.anim.layout_bubble_fade);
            binding.rvProduct.setLayoutAnimation(controller);
            binding.rvProduct.scheduleLayoutAnimation();
        }

        productsAdapter = new ProductsAdapter(getContext(), sortedList,this);
        binding.rvProduct.setHasFixedSize(true);

        GridLayoutManager layoutManager = new GridLayoutManager(getContext(), 3);
        binding.rvProduct.setLayoutManager(layoutManager);

        binding.rvProduct.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (isManualSelection){
                    return;
                }

                int firstVisible = layoutManager.findFirstVisibleItemPosition();

                if (firstVisible != RecyclerView.NO_POSITION && productsAdapter != null) {

                    Products product = productsAdapter.getItem(firstVisible);
                    String catId = product.getCatId();

                    updateTraySelection(catId);
                }
            }
        });

        binding.rvProduct.setAdapter(productsAdapter);
    }

    private void loadTray(){
        trayCuntList = new ArrayList<>();
        trayCatList = new ArrayList<>();
        trayCuntList.add(new Products("1",1));
        trayCuntList.add(new Products("2",2));
        trayCuntList.add(new Products("3",3));
        trayCuntList.add(new Products("4",4));
        trayCuntList.add(new Products("5",5));
        trayCuntList.add(new Products("6",6));
        binding.rvTray.setLayoutManager(new LinearLayoutManager(getContext(), RecyclerView.VERTICAL,false));
        trayCountAdapter = new TrayCountAdapter(getContext(), trayCuntList, catId -> {
            isManualSelection = true;
            selectedCatId = catId;
            loadProduct(catId);

            int position = getPositionByCategory(catId);
            binding.rvProduct.scrollToPosition(position);

            binding.rvProduct.postDelayed(() -> {
                isManualSelection = false;
            }, 200);
        });
        binding.rvTray.setHasFixedSize(true);
        binding.rvTray.setAdapter(trayCountAdapter);
    }
    private int getPositionByCategory(String catId) {
        for (int i = 0; i < productsList.size(); i++) {
            if (productsList.get(i).getCatId().equals(catId)) {
                return i;
            }
        }
        return 0;
    }
    private void updateTraySelection(String catId) {
        int position = trayCountAdapter.getPositionByCatId(catId);

        if (position != -1) {
            trayCountAdapter.setSelectedPosition(position);

            binding.rvTray.smoothScrollToPosition(position);
        }
    }
    private void openPanelDialog() {
        CartDialogFragment cartDialogFragment = new CartDialogFragment(total, products -> {
            loadTopSellingProd();
            loadProduct(selectedCatId);
            setValues();
        });
        cartDialogFragment.show(getParentFragmentManager(), "cart dialog");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onQuantity(Products products) {
        applicationDAL.updateProductQty(products.getId(),products.getSelectedQty());
        setValues();
    }
    private void setValues(){
        int total = applicationDAL.getTotalPriceManual();
        int count = applicationDAL.getItemQtyCount();
        binding.viewCartCons.setVisibility(count == 0 ? View.GONE : View.VISIBLE);
        double tax = (Double.valueOf(total) * taxPercentage) / 100.0;
        double gTotal = total + tax;

        binding.prodPriceTxt.setText("Rs. "+ CommonUtils.formatTwoDecimal(gTotal));
        binding.qtyTxt.setText(String.valueOf(count));
    }

    @Override
    public void onResume() {
        super.onResume();
        loadTopSellingProd();
//        loadProduct(selectedCatId);
        binding.rvTray.post(() -> {
            if (!trayCuntList.isEmpty()) {
                selectedCatId = trayCuntList.get(0).getCatId();
                loadProduct(selectedCatId);
            }
        });
        setValues();
    }

    @Override
    public void onLanguage(String language) {
        Locale locale = new Locale(language);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        getActivity().getBaseContext().getResources().updateConfiguration(config, getActivity().getBaseContext().getResources().getDisplayMetrics());
        if (language.equals("en")){
            binding.languageTxt.setText("اردو");
            binding.searchEdt.setText("");
            binding.searchEdt.setHint("Search Product");
        }else {
            binding.searchEdt.setText("");
            binding.searchEdt.setHint("پروڈکٹ تلاش کریں");
            binding.languageTxt.setText("Eng");
        }
        loadTopSellingProd();

        binding.searchEdt.setHintTextColor(ContextCompat.getColor(getContext(),R.color.product_nam_color));
        binding.viewCartTxt.setText(getContext().getString(R.string.view_your_cart));
        binding.prodNameTxt.setText(getContext().getString(R.string.tray));
    }
}

