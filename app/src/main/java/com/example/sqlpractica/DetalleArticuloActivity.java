package com.example.sqlpractica;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DetalleArticuloActivity extends AppCompatActivity {

    private ImageView ivDetalleImagen;
    private TextView tvDetalleCodigo, tvDetalleDescripcion, tvDetallePrecio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_articulo);

        ivDetalleImagen = findViewById(R.id.ivDetalleImagen);
        tvDetalleCodigo = findViewById(R.id.tvDetalleCodigo);
        tvDetalleDescripcion = findViewById(R.id.tvDetalleDescripcion);
        tvDetallePrecio = findViewById(R.id.tvDetallePrecio);

        Articulo articulo = (Articulo) getIntent().getSerializableExtra("articulo
        ");

        if (articulo != null) {
            tvDetalleCodigo.setText("Código: " + articulo.getCodigo());
            tvDetalleDescripcion.setText("Descripción: " + articulo.getDescripcion());
            tvDetallePrecio.setText("Precio: $" + articulo.getPrecio());

            if (articulo.getImagen() != null) {
                Bitmap bitmap = BitmapFactory.decodeByteArray(articulo.getImagen(), 0, articulo.getImagen().length);
                ivDetalleImagen.setImageBitmap(bitmap);
            } else {
                ivDetalleImagen.setImageResource(R.drawable.ic_launcher_background);
            }
        } else {
            Toast.makeText(this, "Error al cargar el artículo", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
