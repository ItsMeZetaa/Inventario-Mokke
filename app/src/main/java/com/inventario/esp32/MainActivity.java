package com.inventario.esp32;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.inventario.esp32.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private ValueEventListener sensorListener;

    // Variables para detectar conexión (usando conteo de actualizaciones)
    private int contadorActualizaciones = 0;
    private int ultimoContador = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Inicializar Firebase
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // Verificar usuario
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            goToLogin();
            return;
        }

        setupUI(currentUser);
        setupListeners();
        listenToSensorData();

        // Iniciar verificación periódica de conexión
        verificarConexionPeriodica();
    }

    private void setupUI(FirebaseUser user) {
        String displayName = user.getDisplayName();
        if (displayName != null && !displayName.isEmpty()) {
            binding.tvWelcome.setText("Bienvenido, " + displayName);
        } else {
            binding.tvWelcome.setText("Bienvenido");
        }
        binding.tvUserEmail.setText(user.getEmail());
    }

    private void setupListeners() {
        // Botón de cerrar sesión
        binding.btnCerrarSesion.setOnClickListener(v -> {
            mAuth.signOut();
            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
            goToLogin();
        });

        // Botón agregar producto
        binding.btnAgregarProducto.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddProductActivity.class);
            startActivity(intent);
        });

        // Botón ver inventario
        binding.btnVerInventario.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, InventoryActivity.class);
            startActivity(intent);
        });
    }

    private void listenToSensorData() {
        // Escuchar cambios en tiempo real de los datos del sensor
        sensorListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Estado del sensor
                    String estado = snapshot.child("estado").getValue(String.class);

                    // Datos actuales
                    DataSnapshot datosActuales = snapshot.child("datos_actuales");

                    if (datosActuales.exists()) {
                        // Obtener contador de actualizaciones para detectar si sigue conectado
                        Long timestamp = datosActuales.child("timestamp").getValue(Long.class);
                        if (timestamp != null) {
                            contadorActualizaciones++;
                        }
                    }

                    // Mostrar estado
                    if ("online".equals(estado) && datosActuales.exists()) {
                        binding.tvSensorStatus.setText("Online");
                        binding.tvSensorStatus.setTextColor(getColor(android.R.color.holo_green_dark));

                        // Peso
                        Double peso = datosActuales.child("peso").getValue(Double.class);
                        if (peso != null) {
                            binding.tvPeso.setText(String.format("%.1f g", peso));
                        } else {
                            binding.tvPeso.setText("0 g");
                        }

                        // Objeto detectado
                        Boolean objetoPresente = datosActuales.child("objeto_presente").getValue(Boolean.class);
                        if (objetoPresente != null && objetoPresente) {
                            binding.tvObjetoDetectado.setText("Sí");
                            binding.tvObjetoDetectado.setTextColor(getColor(android.R.color.holo_green_dark));
                        } else {
                            binding.tvObjetoDetectado.setText("No");
                            binding.tvObjetoDetectado.setTextColor(getColor(android.R.color.darker_gray));
                        }

                        // Cantidad actual en bandeja
                        Long cantidadActual = datosActuales.child("cantidad_actual").getValue(Long.class);
                        if (cantidadActual != null) {
                            binding.tvContador.setText(String.valueOf(cantidadActual));
                        } else {
                            binding.tvContador.setText("0");
                        }
                    } else {
                        // Si está offline, resetear valores
                        mostrarEstadoOffline();
                    }
                } else {
                    // No hay datos del sensor
                    mostrarEstadoOffline();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this,
                        "Error al leer datos: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
                mostrarEstadoOffline();
            }
        };

        // Adjuntar listener
        mDatabase.child("sensores").addValueEventListener(sensorListener);
    }

    private void verificarConexionPeriodica() {
        // Verificar cada 3 segundos si el ESP32 sigue conectado
        binding.getRoot().postDelayed(new Runnable() {
            @Override
            public void run() {
                // Si el contador no ha cambiado, significa que no hay actualizaciones nuevas
                if (contadorActualizaciones == ultimoContador) {
                    // No hay actualizaciones nuevas -> probablemente offline
                    mostrarEstadoOffline();
                    mDatabase.child("sensores/estado").setValue("offline");
                }

                // Guardar contador actual para la siguiente verificación
                ultimoContador = contadorActualizaciones;

                // Repetir verificación
                if (!isDestroyed()) {
                    binding.getRoot().postDelayed(this, 3000);
                }
            }
        }, 3000);
    }

    private void mostrarEstadoOffline() {
        binding.tvSensorStatus.setText("Offline");
        binding.tvSensorStatus.setTextColor(getColor(android.R.color.holo_red_dark));
        binding.tvPeso.setText("0 g");
        binding.tvObjetoDetectado.setText("No");
        binding.tvObjetoDetectado.setTextColor(getColor(android.R.color.darker_gray));
        binding.tvContador.setText("0");
    }

    private void goToLogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Remover listener cuando la actividad se destruye
        if (sensorListener != null) {
            mDatabase.child("sensores").removeEventListener(sensorListener);
        }
    }
}