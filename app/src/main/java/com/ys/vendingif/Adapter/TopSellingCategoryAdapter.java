package com.ys.vendingif.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ys.vendingif.DbModel.CategoryModel;
import com.ys.vendingif.DbModel.Products;
import com.ys.vendingif.Interface.OnProductSelectedListener;
import com.ys.vendingif.R;

import java.util.List;

public class TopSellingCategoryAdapter extends RecyclerView.Adapter<TopSellingCategoryAdapter.ViewHolder> implements OnProductSelectedListener {

    Context context;
    List<CategoryModel> topSellingCatList;
    TopSellingProductsAdapter topSellingProductsAdapter;
    OnProductSelectedListener onProductSelectedListener;
    int animateOnce = 0;
    public TopSellingCategoryAdapter(Context context, List<CategoryModel> productsList,OnProductSelectedListener onProductSelectedListener) {
        this.context = context;
        this.topSellingCatList = productsList;
        this.onProductSelectedListener = onProductSelectedListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.top_selling_cat_rv_item,parent,false);
        return new ViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryModel model = topSellingCatList.get(position);
        holder.name.setText(context.getString(R.string.top_selling_products));

        if (animateOnce == 0){
            animateOnce++;
            LayoutAnimationController controller = AnimationUtils.loadLayoutAnimation(context, R.anim.layout_bubble_fade_for_top_selling);
            holder.rvProd.setLayoutAnimation(controller);
            holder.rvProd.scheduleLayoutAnimation();
        }

        holder.rvProd.setLayoutManager(new LinearLayoutManager(context,RecyclerView.HORIZONTAL,false));
        topSellingProductsAdapter = new TopSellingProductsAdapter(context,model.getProductsList(),this);
        holder.rvProd.setAdapter(topSellingProductsAdapter);
    }


    @Override
    public int getItemCount() {
        return topSellingCatList.size();
    }

    @Override
    public void onQuantity(Products products) {
        onProductSelectedListener.onQuantity(products);
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        RecyclerView rvProd;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.prodNameTxt);
            rvProd = itemView.findViewById(R.id.rvProd);

        }
    }
}
