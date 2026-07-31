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

import java.util.List;

public class TopSellingProductsAdapter extends RecyclerView.Adapter<TopSellingProductsAdapter.ViewHolder> {

    Context context;
    List<Products> productsList;
    OnProductSelectedListener onProductSelectedListener;

    public TopSellingProductsAdapter(Context context, List<Products> productsList, OnProductSelectedListener onProductSelectedListener) {
        this.context = context;
        this.productsList = productsList;
        this.onProductSelectedListener = onProductSelectedListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.top_selling_prod_rv_item,parent,false);
        return new ViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Products model = productsList.get(position);
        holder.name.setText(model.getName());
        holder.price.setText("Rs. "+ model.getSellingPrice());
        Glide.with(context)
                .load(model.getImage())
                .into(holder.productImg);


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

    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView productImg,incrementImg,decrementImg;
        TextView name,price,qtyTxt;
        ConstraintLayout consIncrement;
        CardView mainCv;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            productImg = itemView.findViewById(R.id.prodImg);
            incrementImg = itemView.findViewById(R.id.incrementImg);
            decrementImg = itemView.findViewById(R.id.decrementImg);
            name = itemView.findViewById(R.id.prodNameTxt);
            price = itemView.findViewById(R.id.prodPriceTxt);
            qtyTxt = itemView.findViewById(R.id.qtyTxt);
            consIncrement = itemView.findViewById(R.id.consIncrement);
            mainCv = itemView.findViewById(R.id.mainCv);
        }
    }
    private void hideQty(View qtyTxt, View decrementImg, ViewHolder viewHolder) {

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
    private void incrementVisibleInvisible(ViewHolder holder, boolean visible){
        if (visible){
            holder.qtyTxt.setVisibility(View.VISIBLE);
            holder.decrementImg.setVisibility(View.VISIBLE);
        }else {
            holder.qtyTxt.setVisibility(View.GONE);
            holder.decrementImg.setVisibility(View.GONE);
        }
    }

}
