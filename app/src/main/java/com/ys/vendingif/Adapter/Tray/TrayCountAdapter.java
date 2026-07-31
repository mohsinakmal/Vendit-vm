package com.ys.vendingif.Adapter.Tray;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.ys.vendingif.DbModel.Products;
import com.ys.vendingif.Interface.OnCategoryClicked;
import com.ys.vendingif.R;

import java.util.List;

public class TrayCountAdapter extends RecyclerView.Adapter<TrayCountAdapter.ViewHolder> {

    Context context;
    List<Products> productsList;
    int selectedPosition = 0;
    OnCategoryClicked onCategoryClicked;
    public TrayCountAdapter(Context context, List<Products> productsList,OnCategoryClicked onCategoryClicked) {
        this.context = context;
        this.productsList = productsList;
        this.onCategoryClicked = onCategoryClicked;
    }
    public int getPositionByCatId(String catId){
        for (int i = 0; i < productsList.size(); i++) {
            if (productsList.get(i).getCatId().equals(catId)) {
                return i;
            }
        }
        return -1;
    }

    public void setSelectedPosition(int position){
        int previous = selectedPosition;
        selectedPosition = position;

        notifyItemChanged(previous);
        notifyItemChanged(selectedPosition);
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.tray_count_rv_item,parent,false);
        return new ViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Products model = productsList.get(position);

        holder.name.setText(String.valueOf(model.getProductStatus()));

        boolean isSelected = position == selectedPosition;
        holder.container.setSelected(isSelected);

//        if (position == 0 && selectedPosition == 0) {
//            onCategoryClicked.onCategoryClicked(model.getCatId());
//        }

        holder.name.setTextColor(
                isSelected
                        ? ContextCompat.getColor(context, android.R.color.white)
                        : ContextCompat.getColor(context, R.color.tray_count_txt_color)
        );

        holder.container.setOnClickListener(view -> {
            int pos = holder.getAdapterPosition();

            if (pos == RecyclerView.NO_POSITION) return;

            int previous = selectedPosition;
            selectedPosition = pos;

            if (previous != selectedPosition) {
                onCategoryClicked.onCategoryClicked(model.getCatId());
                notifyItemChanged(previous);
                notifyItemChanged(selectedPosition);
            }
        });

    }


    @Override
    public int getItemCount() {
        return productsList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        ConstraintLayout container;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.prodNameTxt);
            container = itemView.findViewById(R.id.container);
        }
    }
}
