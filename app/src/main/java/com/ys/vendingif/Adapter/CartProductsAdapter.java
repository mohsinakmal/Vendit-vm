package com.ys.vendingif.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.ys.vendingif.DbModel.Products;
import com.ys.vendingif.Helper.DebounceClickHandler;
import com.ys.vendingif.Helper.UIHelper;
import com.ys.vendingif.Interface.OnProductSelectedListener;
import com.ys.vendingif.R;

import java.util.List;

public class CartProductsAdapter extends RecyclerView.Adapter<CartProductsAdapter.ViewHolder> {

    Context context;
    List<Products> productsList;
    OnProductSelectedListener onProductSelectedListener;

    public CartProductsAdapter(Context context, List<Products> productsList, OnProductSelectedListener onProductSelectedListener) {
        this.context = context;
        this.productsList = productsList;
        this.onProductSelectedListener = onProductSelectedListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.rv_item_cart,parent,false);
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

        holder.incrementImg.setOnClickListener(view -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;


            model.setSelectedQty(model.getSelectedQty() + 1);
            setQty(holder, model.getSelectedQty());

            notifyItemChanged(pos);
            onProductSelectedListener.onQuantity(model);
        });
        holder.decrementImg.setOnClickListener(view -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

            if (model.getSelectedQty() > 1) {
                model.setSelectedQty(model.getSelectedQty() - 1);
                setQty(holder, model.getSelectedQty());
                notifyItemChanged(pos);
                onProductSelectedListener.onQuantity(model);

            } else if (model.getSelectedQty() == 1) {
                if (productsList.size() == 1) {
                    validateItem(model, pos);
                } else {
                    model.setSelectedQty(0);
                    productsList.remove(pos);
                    notifyItemRemoved(pos);
                    onProductSelectedListener.onItemRemove(model, pos);
                }
            }

            onProductSelectedListener.onQuantity(model);
        });


        setQty(holder,model.getSelectedQty());

        holder.itemRemoveBtn.setOnClickListener(view -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

            if (productsList.size() == 1) {
                validateItem(model, pos);
            } else {
                productsList.remove(pos);
                notifyItemRemoved(pos);
                model.setSelectedQty(0);
                onProductSelectedListener.onItemRemove(model, pos);
            }

        });
    }

    private void validateItem(Products model, int pos){
        if (DebounceClickHandler.getInstance().isAllowed()){
            if (productsList.size() == 1){
                UIHelper.showConfirmationDialog(context, context.getString(R.string.confirmation_removal),
                        context.getString(R.string.are_you_sure_you_want_to_cancel_order),2, new UIHelper.OnDialog() {
                            @Override
                            public void onYes() {
                                UIHelper.dismissWithAnimation();
                                productsList.remove(pos);
                                notifyItemRemoved(pos);
                                model.setSelectedQty(0);
                                onProductSelectedListener.onItemRemove(model, pos);
                            }

                            @Override
                            public void onNo() {
                                UIHelper.dismissWithAnimation();
                            }
                        });
            }else {
                productsList.remove(pos);
                notifyItemRemoved(pos);
            }
        }

    }
    @Override
    public int getItemCount() {
        return productsList.size();
    }

    private void setQty(ViewHolder viewHolder,int qty){
        viewHolder.qtyTxt.setText(context.getString(R.string.qty)+" : " +qty);
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView productImg,incrementImg,decrementImg,itemRemoveBtn;
        TextView name,price,qtyTxt;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            productImg = itemView.findViewById(R.id.prodImg);
            incrementImg = itemView.findViewById(R.id.incrementImg);
            decrementImg = itemView.findViewById(R.id.decrementImg);
            name = itemView.findViewById(R.id.prodNameTxt);
            price = itemView.findViewById(R.id.prodPriceTxt);
            qtyTxt = itemView.findViewById(R.id.qtyTxt);
            itemRemoveBtn = itemView.findViewById(R.id.itemRemoveBtn);
        }
    }
}
