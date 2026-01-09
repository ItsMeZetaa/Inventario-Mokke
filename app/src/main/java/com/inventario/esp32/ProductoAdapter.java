package com.inventario.esp32;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.inventario.esp32.models.Producto;

import java.util.ArrayList;
import java.util.List;

public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    private Context context;
    private List<Producto> productoList;
    private DatabaseReference mDatabase;

    public ProductoAdapter(Context context) {
        this.context = context;
        this.productoList = new ArrayList<>();
        this.mDatabase = FirebaseDatabase.getInstance().getReference();
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_producto, parent, false);
        return new ProductoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto producto = productoList.get(position);

        holder.tvNombre.setText(producto.getNombre());
        holder.tvCategoria.setText(producto.getCategoria());

        // Descripción (mostrar "Sin descripción" si está vacía)
        if (producto.getDescripcion() != null && !producto.getDescripcion().isEmpty()) {
            holder.tvDescripcion.setText(producto.getDescripcion());
        } else {
            holder.tvDescripcion.setText("Sin descripción");
            holder.tvDescripcion.setTextColor(context.getColor(android.R.color.darker_gray));
        }

        holder.tvPeso.setText(String.format("%.1f g", producto.getPeso()));
        holder.tvCantidad.setText(producto.getCantidad() + " unid.");

        // Menú de opciones - CORREGIDO
        holder.btnOpciones.setOnClickListener(v -> {
            try {
                PopupMenu popupMenu = new PopupMenu(context, v);
                popupMenu.getMenuInflater().inflate(R.menu.menu_producto_opciones, popupMenu.getMenu());

                popupMenu.setOnMenuItemClickListener(item -> {
                    int id = item.getItemId();

                    if (id == R.id.action_editar) {
                        // Abrir pantalla de edición
                        Intent intent = new Intent(context, EditProductActivity.class);
                        intent.putExtra("producto_id", producto.getId());
                        intent.putExtra("producto_nombre", producto.getNombre());
                        intent.putExtra("producto_descripcion", producto.getDescripcion());
                        intent.putExtra("producto_categoria", producto.getCategoria());
                        intent.putExtra("producto_peso", producto.getPeso());
                        intent.putExtra("producto_cantidad", producto.getCantidad());
                        context.startActivity(intent);
                        return true;
                    } else if (id == R.id.action_eliminar) {
                        mostrarDialogoEliminar(producto);
                        return true;
                    }
                    return false;
                });

                popupMenu.show();
            } catch (Exception e) {
                Toast.makeText(context, "Error al mostrar menú: " + e.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return productoList.size();
    }

    public void setProductos(List<Producto> productos) {
        this.productoList = productos;
        notifyDataSetChanged();
    }

    private void mostrarDialogoEliminar(Producto producto) {
        new AlertDialog.Builder(context)
                .setTitle("Eliminar producto")
                .setMessage("¿Estás seguro de eliminar \"" + producto.getNombre() + "\"?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    eliminarProducto(producto);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarProducto(Producto producto) {
        if (producto.getId() == null || producto.getId().isEmpty()) {
            Toast.makeText(context, "Error: ID de producto inválido", Toast.LENGTH_SHORT).show();
            return;
        }

        mDatabase.child("inventario").child(producto.getId()).removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Producto eliminado", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Error al eliminar: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    static class ProductoViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvCategoria, tvDescripcion, tvPeso, tvCantidad;
        ImageButton btnOpciones;

        public ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvCategoria = itemView.findViewById(R.id.tvCategoria);
            tvDescripcion = itemView.findViewById(R.id.tvDescripcion);
            tvPeso = itemView.findViewById(R.id.tvPeso);
            tvCantidad = itemView.findViewById(R.id.tvCantidad);
            btnOpciones = itemView.findViewById(R.id.btnOpciones);
        }
    }
}