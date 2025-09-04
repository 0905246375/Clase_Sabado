package com.example.clase_sabado.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.clase_sabado.R;
import com.example.clase_sabado.model.ShoppingItem;
import java.util.List;

public class ShoppingListAdapter extends RecyclerView.Adapter<ShoppingListAdapter.ViewHolder> {
    private List<ShoppingItem> shoppingItems;
    private Context context;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(ShoppingItem item);
        void onItemDelete(ShoppingItem item);
        void onStatusChange(ShoppingItem item);
    }

    public ShoppingListAdapter(Context context, List<ShoppingItem> shoppingItems) {
        this.context = context;
        this.shoppingItems = shoppingItems;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_shopping, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ShoppingItem item = shoppingItems.get(position);

        holder.textProductName.setText(item.getProductName());
        holder.textDate.setText(item.getDate());
        holder.checkBoxStatus.setChecked(item.isPurchased());

        // Update status text and style based on purchase status
        if (item.isPurchased()) {
            holder.textStatus.setText("Comprado");
            holder.textProductName.setAlpha(0.6f);
            holder.textStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
        } else {
            holder.textStatus.setText("Pendiente");
            holder.textProductName.setAlpha(1.0f);
            holder.textStatus.setTextColor(context.getResources().getColor(android.R.color.holo_orange_dark));
        }

        // Set click listeners
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });

        holder.imageDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemDelete(item);
            }
        });

        holder.checkBoxStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) {
                item.setStatus(isChecked ? ShoppingItem.STATUS_PURCHASED : ShoppingItem.STATUS_PENDING);
                listener.onStatusChange(item);
                notifyItemChanged(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return shoppingItems.size();
    }

    public void updateItems(List<ShoppingItem> newItems) {
        this.shoppingItems = newItems;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textProductName, textStatus, textDate;
        CheckBox checkBoxStatus;
        ImageView imageDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textProductName = itemView.findViewById(R.id.textProductName);
            textStatus = itemView.findViewById(R.id.textStatus);
            textDate = itemView.findViewById(R.id.textDate);
            checkBoxStatus = itemView.findViewById(R.id.checkBoxStatus);
            imageDelete = itemView.findViewById(R.id.imageDelete);
        }
    }
}
