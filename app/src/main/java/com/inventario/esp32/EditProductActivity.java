package com.inventario.esp32;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.inventario.esp32.databinding.ActivityEditProductBinding;

public class EditProductActivity extends AppCompatActivity {

    private ActivityEditProductBinding binding;
    private DatabaseReference mDatabase;

    private String productoId;
    private String nombreOriginal;
    private String descripcionOriginal;
    private String categoriaOriginal;
    private double pesoOriginal;
    private int cantidadOriginal;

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
        binding = ActivityEditProductBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Inicializar Firebase
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // Obtener datos del producto desde el Intent
        if (getIntent().hasExtra("producto_id")) {
            productoId = getIntent().getStringExtra("producto_id");
            nombreOriginal = getIntent().getStringExtra("producto_nombre");
            descripcionOriginal = getIntent().getStringExtra("producto_descripcion");
            categoriaOriginal = getIntent().getStringExtra("producto_categoria");
            pesoOriginal = getIntent().getDoubleExtra("producto_peso", 0);
            cantidadOriginal = getIntent().getIntExtra("producto_cantidad", 0);

            cargarDatosProducto();
        } else {
            Toast.makeText(this, "Error: No se pudo cargar el producto", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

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

    private void cargarDatosProducto() {
        // Llenar los campos con los datos del producto
        binding.etNombre.setText(nombreOriginal);
        binding.etDescripcion.setText(descripcionOriginal);
        binding.actvCategoria.setText(categoriaOriginal, false);
        binding.etPeso.setText(String.valueOf(pesoOriginal));
        binding.etCantidad.setText(String.valueOf(cantidadOriginal));
    }

    private void setupListeners() {
        binding.btnGuardar.setOnClickListener(v -> guardarCambios());
    }

    private void guardarCambios() {
        // Obtener valores actualizados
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

        // Si no se seleccionó categoría, mantener la original o usar "Otros"
        if (TextUtils.isEmpty(categoria)) {
            categoria = categoriaOriginal != null ? categoriaOriginal : "Otros";
        }

        // Mostrar loading
        showLoading(true);

        // Actualizar en Firebase
        DatabaseReference productoRef = mDatabase.child("inventario").child(productoId);

        productoRef.child("nombre").setValue(nombre);
        productoRef.child("descripcion").setValue(descripcion);
        productoRef.child("categoria").setValue(categoria);
        productoRef.child("peso").setValue(peso);
        productoRef.child("cantidad").setValue(cantidad);
        productoRef.child("timestamp").setValue(System.currentTimeMillis());

        // Esperar un momento para asegurar que se guardó
        binding.getRoot().postDelayed(() -> {
            showLoading(false);
            Toast.makeText(EditProductActivity.this,
                    "Producto actualizado exitosamente",
                    Toast.LENGTH_SHORT).show();
            finish(); // Volver a la pantalla anterior
        }, 1000);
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