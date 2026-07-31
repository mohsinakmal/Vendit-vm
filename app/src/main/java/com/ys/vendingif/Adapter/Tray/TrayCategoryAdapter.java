package com.ys.vendingif.Adapter.Tray;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ys.vendingif.DbModel.CategoryModel;
import com.ys.vendingif.Interface.OnCategoryClicked;
import com.ys.vendingif.R;

import java.util.List;

public class TrayCategoryAdapter extends RecyclerView.Adapter<TrayCategoryAdapter.ViewHolder> {

    Context context;
    List<CategoryModel> topSellingCatList;
    TrayCountAdapter trayCountAdapter;
    OnCategoryClicked onCategoryClicked;
    public TrayCategoryAdapter(Context context, List<CategoryModel> productsList,OnCategoryClicked onCategoryClicked) {
        this.context = context;
        this.topSellingCatList = productsList;
        this.onCategoryClicked = onCategoryClicked;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.tray_cat_rv_item,parent,false);
        return new ViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryModel model = topSellingCatList.get(position);
        holder.name.setText(model.getTitle());
        holder.rvTray.setLayoutManager(new LinearLayoutManager(context,RecyclerView.HORIZONTAL,false));
        trayCountAdapter = new TrayCountAdapter(context, model.getProductsList(), catId -> onCategoryClicked.onCategoryClicked(catId));
        holder.rvTray.setAdapter(trayCountAdapter);
    }


    @Override
    public int getItemCount() {
        return topSellingCatList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        RecyclerView rvTray;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.prodNameTxt);
            rvTray = itemView.findViewById(R.id.rvTray);

        }
    }
}
