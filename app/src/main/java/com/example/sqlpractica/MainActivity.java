package com.example.sqlpractica;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;

public class MainActivity extends AppCompatActivity {

    private EditText etCodigo, etDescripcion, etPrecio;
    private Button btnRegistrar, btnBuscar, btnEditar, btnEliminar, btnLista, btnTomarFoto;
    private ImageView ivProducto;

    private static final int REQUEST_IMAGE_CAPTURE = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etCodigo = findViewById(R.id.txtcodigo);
        etDescripcion = findViewById(R.id.txtdescripcion);
        etPrecio = findViewById(R.id.txtprecio);
        ivProducto = findViewById(R.id.ivproducto);
        btnRegistrar = findViewById(R.id.btnregistrar);
        btnBuscar = findViewById(R.id.btnbuscar);
        btnEditar = findViewById(R.id.btneditar);
        btnEliminar = findViewById(R.id.btneliminar);
        btnLista = findViewById(R.id.btnlistaproducto);
        btnTomarFoto = findViewById(R.id.btncamara);

        accionesBotones();
    }

    private void tomarFoto() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            Bundle extras = data.getExtras();
            Bitmap imageBitmap = (Bitmap) extras.get("data");
            ivProducto.setImageBitmap(imageBitmap);
        }
    }

    private byte[] imageViewToByte(ImageView image) {
        Bitmap bitmap = ((BitmapDrawable) image.getDrawable()).getBitmap();
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        return stream.toByteArray();
    }

    public void RegistrarProducto() {
        AdminSQLiteOpenHelper adminBD = new AdminSQLiteOpenHelper(this, "administracionDB", null, 2);
        SQLiteDatabase baseDeDatos = adminBD.getWritableDatabase();

        String codigo = etCodigo.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();
        String precio = etPrecio.getText().toString().trim();

        if (!codigo.isEmpty() && !descripcion.isEmpty() && !precio.isEmpty()) {
            ContentValues registro = new ContentValues();
            registro.put("codigo", codigo);
            registro.put("descripcion", descripcion);
            registro.put("precio", precio);
            registro.put("imagen", imageViewToByte(ivProducto));

            baseDeDatos.insert("ARTICULOS", null, registro);
            baseDeDatos.close();

            etCodigo.setText("");
            etDescripcion.setText("");
            etPrecio.setText("");
            ivProducto.setImageResource(android.R.color.transparent);

            Toast.makeText(this, "Registro exitoso", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Debes llenar todos los campos", Toast.LENGTH_SHORT).show();
        }
    }

    public void BuscarProducto() {
        AdminSQLiteOpenHelper adminBD = new AdminSQLiteOpenHelper(this, "administracionDB", null, 2);
        SQLiteDatabase baseDeDatos = adminBD.getWritableDatabase();

        String codigo = etCodigo.getText().toString().trim();

        if (!codigo.isEmpty()) {
            Cursor cursor = baseDeDatos.rawQuery(
                    "SELECT descripcion, precio, imagen FROM ARTICULOS WHERE codigo = ?", new String[]{codigo});

            if (cursor.moveToFirst()) {
                etDescripcion.setText(cursor.getString(0));
                etPrecio.setText(cursor.getString(1));

                byte[] imagen = cursor.getBlob(2);
                if (imagen != null) {
                    Bitmap bitmap = BitmapFactory.decodeByteArray(imagen, 0, imagen.length);
                    ivProducto.setImageBitmap(bitmap);
                }

            } else {
                Toast.makeText(this, "No existe un producto con ese código", Toast.LENGTH_SHORT).show();
            }
            cursor.close();
            baseDeDatos.close();
        } else {
            Toast.makeText(this, "Debes ingresar un código", Toast.LENGTH_SHORT).show();
        }
    }

    public void EditarProducto() {
        AdminSQLiteOpenHelper adminBD = new AdminSQLiteOpenHelper(this, "administracionDB", null, 2);
        SQLiteDatabase baseDeDatos = adminBD.getWritableDatabase();

        String codigo = etCodigo.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();
        String precio = etPrecio.getText().toString().trim();

        if (!codigo.isEmpty() && !descripcion.isEmpty() && !precio.isEmpty()) {
            ContentValues registro = new ContentValues();
            registro.put("descripcion", descripcion);
            registro.put("precio", precio);
            registro.put("imagen", imageViewToByte(ivProducto));

            int cantidad = baseDeDatos.update("ARTICULOS", registro, "codigo = ?", new String[]{codigo});
            baseDeDatos.close();

            if (cantidad > 0) {
                Toast.makeText(this, "Registro actualizado", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "El artículo no existe", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Debe tener información en todos los campos", Toast.LENGTH_SHORT).show();
        }
    }

    public void EliminarProducto() {
        AdminSQLiteOpenHelper adminBD = new AdminSQLiteOpenHelper(this, "administracionDB", null, 2);
        SQLiteDatabase baseDeDatos = adminBD.getWritableDatabase();

        String codigo = etCodigo.getText().toString().trim();
        if (!codigo.isEmpty()) {
            int cantidad = baseDeDatos.delete("ARTICULOS", "codigo= ?", new String[]{codigo});
            baseDeDatos.close();

            if (cantidad > 0) {
                etCodigo.setText("");
                etDescripcion.setText("");
                etPrecio.setText("");
                ivProducto.setImageResource(android.R.color.transparent);
                Toast.makeText(this, "Artículo Eliminado Correctamente", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Artículo no Existe", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Debe Ingresar un Código", Toast.LENGTH_SHORT).show();
        }
    }

    public void accionesBotones() {
        btnRegistrar.setOnClickListener(v -> RegistrarProducto());
        btnBuscar.setOnClickListener(v -> BuscarProducto());
        btnEditar.setOnClickListener(v -> EditarProducto());
        btnEliminar.setOnClickListener(v -> EliminarProducto());
        btnLista.setOnClickListener(v -> nextActivity());
        btnTomarFoto.setOnClickListener(v -> tomarFoto());
    }

    public void nextActivity() {
        Intent intent = new Intent(this, ListaDeArticulos.class);
        startActivity(intent);
    }
}
