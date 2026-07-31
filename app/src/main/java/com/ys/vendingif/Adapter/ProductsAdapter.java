package com.ys.vendingif.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.ys.vendingif.DbModel.Products;
import com.ys.vendingif.Interface.OnProductSelectedListener;
import com.ys.vendingif.R;

import java.util.ArrayList;
import java.util.List;

public class ProductsAdapter extends RecyclerView.Adapter<ProductsAdapter.ViewHolder> {

    Context context;
    List<Products> productsList;
    OnProductSelectedListener onProductSelectedListener;
    List<Products> originalList;
    public ProductsAdapter(Context context, List<Products> productsList, OnProductSelectedListener onProductSelectedListener) {
        this.context = context;
        this.productsList = productsList;
        this.originalList = new ArrayList<>(productsList);
        this.onProductSelectedListener = onProductSelectedListener;
    }
    public void updateList(List<Products> newList){
        this.productsList = newList;
        notifyDataSetChanged();
    }
    public Products getItem(int position) {
        if (productsList == null || position < 0 || position >= productsList.size()) {
            return null;
        }
        return productsList.get(position);
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.rv_item_product,parent,false);
        return new ViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Products model = productsList.get(position);
        holder.name.setText(model.getName());
        holder.price.setText("Rs. "+ model.getSellingPrice());

//        holder.price.setText("Rs "+ CommonUtils.formatTwoDecimal(Double.parseDouble(model.getSellingPrice())));
        Glide.with(context)
                .load(model.getImage())
                .into(holder.productImg);
        holder.laneNoTxt.setText(String.valueOf(model.getLane()));

        if (!model.isActive()){
            holder.consIncrement.setVisibility(View.GONE);
            holder.consOutOfStock.setVisibility(View.VISIBLE);
        }else {
            holder.consIncrement.setVisibility(View.VISIBLE);
            holder.consOutOfStock.setVisibility(View.GONE);
        }

        holder.mainCv.setOnClickListener(view -> {
            if (model.getSelectedQty() == 0) {
                showQty(holder.consIncrement);
            }
            incrementVisibleInvisible(holder,true);
            model.setSelectedQty(model.getSelectedQty() + 1);
            holder.qtyTxt.setText(String.valueOf(model.getSelectedQty()));
            notifyItemChanged(position);
            onProductSelectedListener.onQuantity(model);
        });

        holder.incrementImg.setOnClickListener(view -> {
            if (model.getSelectedQty() == 0) {
                showQty(holder.consIncrement);
            }
            incrementVisibleInvisible(holder,true);
            model.setSelectedQty(model.getSelectedQty() + 1);
            holder.qtyTxt.setText(String.valueOf(model.getSelectedQty()));
            notifyItemChanged(position);
            onProductSelectedListener.onQuantity(model);
        });
        holder.decrementImg.setOnClickListener(view -> {
            if (model.getSelectedQty() > 0) {
                model.setSelectedQty(model.getSelectedQty() - 1);
                holder.qtyTxt.setText(String.valueOf(model.getSelectedQty()));
                if (model.getSelectedQty() == 0) {
                    model.setSelectedQty(0);
                    incrementVisibleInvisible(holder,false);
                    hideQty(holder.qtyTxt,holder.decrementImg,holder);
                }
            } else {
                model.setSelectedQty(0);
                incrementVisibleInvisible(holder,false);
                hideQty(holder.qtyTxt,holder.decrementImg,holder);
            }
            notifyItemChanged(position);
            onProductSelectedListener.onQuantity(model);
        });

        if (model.getSelectedQty() > 0){
            holder.qtyTxt.setVisibility(View.VISIBLE);
            holder.decrementImg.setVisibility(View.VISIBLE);
            holder.qtyTxt.setText(String.valueOf(model.getSelectedQty()));
        }else {
            holder.qtyTxt.setVisibility(View.GONE);
            holder.decrementImg.setVisibility(View.GONE);
        }

    }
    @Override
    public int getItemCount() {
        return productsList.size();
    }
    public void search(String keyword) {
        productsList.clear();
        if (keyword.isEmpty()) {
            productsList.addAll(originalList);
        } else {
            for (Products item : originalList) {
                if (item.getName().toLowerCase().contains(keyword.toLowerCase())) {
                    productsList.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }
    private void hideQty(View qtyTxt, View decrementImg,ViewHolder viewHolder) {

        qtyTxt.animate()
                .translationX(100f)
                .alpha(0f)
                .setDuration(200);

        decrementImg.animate()
                .translationX(100f)
                .alpha(0f)
                .setDuration(200)
                .withEndAction(() -> {
                    qtyTxt.setTranslationX(0f);
                    decrementImg.setTranslationX(0f);

                    qtyTxt.setAlpha(1f);
                    decrementImg.setAlpha(1f);

                    incrementVisibleInvisible(viewHolder, false);
                });
    }
    private void showQty(View view) {
        view.setVisibility(View.VISIBLE);

        view.setTranslationX(100f);
        view.setAlpha(0f);

        view.animate()
                .translationX(0f)
                .alpha(1f)
                .setDuration(550)
                .start();
    }
    private void incrementVisibleInvisible(ViewHolder holder,boolean visible){
        if (visible){
            holder.qtyTxt.setVisibility(View.VISIBLE);
            holder.decrementImg.setVisibility(View.VISIBLE);
        }else {
            holder.qtyTxt.setVisibility(View.GONE);
            holder.decrementImg.setVisibility(View.GONE);
        }
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView productImg,incrementImg,decrementImg;
        TextView name,price,qtyTxt, laneNoTxt;
        ConstraintLayout consOutOfStock,consIncrement,productContainer;
        CardView mainCv;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            productImg = itemView.findViewById(R.id.prodImg);
            incrementImg = itemView.findViewById(R.id.incrementImg);
            decrementImg = itemView.findViewById(R.id.decrementImg);
            laneNoTxt = itemView.findViewById(R.id.laneNoTxt);
            name = itemView.findViewById(R.id.prodNameTxt);
            price = itemView.findViewById(R.id.prodPriceTxt);
            qtyTxt = itemView.findViewById(R.id.qtyTxt);
            consOutOfStock = itemView.findViewById(R.id.consOutOfStock);
            consIncrement = itemView.findViewById(R.id.consIncrement);
            productContainer = itemView.findViewById(R.id.productContainer);
            mainCv = itemView.findViewById(R.id.mainCv);
        }
    }
}
