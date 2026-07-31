package com.ys.vendingif.Adapter.Summary;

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
import com.ys.vendingif.Interface.OnProductSelectedListener;
import com.ys.vendingif.R;

import java.util.List;

public class SummaryAdapter extends RecyclerView.Adapter<SummaryAdapter.ViewHolder> {

    Context context;
    List<Products> productsList;
    OnProductSelectedListener onProductSelectedListener;

    public SummaryAdapter(Context context, List<Products> productsList) {
        this.context = context;
        this.productsList = productsList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.summary_rv_item,parent,false);
        return new ViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Products model = productsList.get(position);
        holder.name.setText(""+model.getSelectedQty()+"x "+model.getName());
        holder.price.setText("Rs. "+ model.getSellingPrice());
//        holder.price.setText("Rs "+ CommonUtils.formatTwoDecimal(Double.parseDouble(model.getSellingPrice())));
        Glide.with(context)
                .load(model.getImage())
                .into(holder.productImg);

    }


    @Override
    public int getItemCount() {
        return productsList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView productImg;
        TextView name,price,qtyTxt;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            productImg = itemView.findViewById(R.id.prodImg);
            name = itemView.findViewById(R.id.prodNameTxt);
            price = itemView.findViewById(R.id.prodPriceTxt);
            qtyTxt = itemView.findViewById(R.id.qtyTxt);

        }
    }
}
