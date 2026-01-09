package com.inventario.esp32;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.inventario.esp32.databinding.ActivityAddProductBinding;
import com.inventario.esp32.models.Producto;

public class AddProductActivity extends AppCompatActivity {

    private ActivityAddProductBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    // Categorías predefinidas
    private final String[] categorias = {
            "Electrónica",
            "Alimentos",
            "Ropa",
            "Herramientas",
            "Juguetes",
            "Libros",
            "Deportes",
            "Hogar",
            "Oficina",
            "Otros"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddProductBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Inicializar Firebase
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        setupToolbar();
        setupCategoryDropdown();
        setupListeners();
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupCategoryDropdown() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                categorias
        );
        binding.actvCategoria.setAdapter(adapter);
    }

    private void setupListeners() {
        binding.btnGuardar.setOnClickListener(v -> guardarProducto());
    }

    private void guardarProducto() {
        // Obtener valores
        String nombre = binding.etNombre.getText().toString().trim();
        String descripcion = binding.etDescripcion.getText().toString().trim();
        String categoria = binding.actvCategoria.getText().toString().trim();
        String pesoStr = binding.etPeso.getText().toString().trim();
        String cantidadStr = binding.etCantidad.getText().toString().trim();

        // Validaciones
        if (TextUtils.isEmpty(nombre)) {
            binding.tilNombre.setError("Ingresa el nombre del producto");
            return;
        }
        binding.tilNombre.setError(null);

        if (TextUtils.isEmpty(pesoStr)) {
            binding.tilPeso.setError("Ingresa el peso");
            return;
        }
        binding.tilPeso.setError(null);

        if (TextUtils.isEmpty(cantidadStr)) {
            binding.tilCantidad.setError("Ingresa la cantidad");
            return;
        }
        binding.tilCantidad.setError(null);

        double peso;
        int cantidad;

        try {
            peso = Double.parseDouble(pesoStr);
            if (peso <= 0) {
                binding.tilPeso.setError("El peso debe ser mayor a 0");
                return;
            }
        } catch (NumberFormatException e) {
            binding.tilPeso.setError("Peso inválido");
            return;
        }

        try {
            cantidad = Integer.parseInt(cantidadStr);
            if (cantidad <= 0) {
                binding.tilCantidad.setError("La cantidad debe ser mayor a 0");
                return;
            }
        } catch (NumberFormatException e) {
            binding.tilCantidad.setError("Cantidad inválida");
            return;
        }

        // Si no se seleccionó categoría, usar "Otros"
        if (TextUtils.isEmpty(categoria)) {
            categoria = "Otros";
        }

        // Mostrar loading
        showLoading(true);

        // Crear ID único para el producto
        String productoId = mDatabase.child("inventario").push().getKey();

        if (productoId == null) {
            showLoading(false);
            Toast.makeText(this, "Error al generar ID", Toast.LENGTH_SHORT).show();
            return;
        }

        // Crear objeto Producto
        Producto producto = new Producto(
                productoId,
                nombre,
                descripcion,
                peso,
                cantidad,
                categoria,
                System.currentTimeMillis(),
                mAuth.getCurrentUser().getUid()
        );

        // Guardar en Firebase
        mDatabase.child("inventario").child(productoId).setValue(producto)
                .addOnSuccessListener(aVoid -> {
                    showLoading(false);
                    Toast.makeText(AddProductActivity.this,
                            "Producto guardado exitosamente",
                            Toast.LENGTH_SHORT).show();
                    finish(); // Volver a la pantalla anterior
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(AddProductActivity.this,
                            "Error al guardar: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void showLoading(boolean show) {
        if (show) {
            binding.progressBar.setVisibility(View.VISIBLE);
            binding.btnGuardar.setEnabled(false);
        } else {
            binding.progressBar.setVisibility(View.GONE);
            binding.btnGuardar.setEnabled(true);
        }
    }
}