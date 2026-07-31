package com.ys.vendingif.Adapter.Denominations;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ys.vendingif.DbModel.DenominatorsModel;
import com.ys.vendingif.R;

import java.util.List;

public class DenominatorsAdapter extends RecyclerView.Adapter<DenominatorsAdapter.ViewHolder> {

    Context context;
    List<DenominatorsModel> productsList;

    public DenominatorsAdapter(Context context, List<DenominatorsModel> productsList) {
        this.context = context;
        this.productsList = productsList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.denominator_rv_item,parent,false);
        return new ViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DenominatorsModel model = productsList.get(position);
        holder.amountTxt.setText("Rs. "+String.valueOf(model.getAmount()));
    }


    @Override
    public int getItemCount() {
        return productsList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView amountTxt;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            amountTxt = itemView.findViewById(R.id.amountTxt);
        }
    }
}
