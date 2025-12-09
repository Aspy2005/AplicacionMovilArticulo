package com.example.sqlpractica;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class ListaDeArticulos extends AppCompatActivity {
    private ListView lvArticulos;
    private ArrayList<Articulo> listaDeArticulos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_de_articulos);

        lvArticulos = findViewById(R.id.listView);
        cargarArticulos();

        lvArticulos.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Articulo articuloSeleccionado = listaDeArticulos.get(position);

                Intent intent = new Intent(ListaDeArticulos.this, DetalleArticuloActivity.class);
                intent.putExtra("articulo", articuloSeleccionado);
                startActivity(intent);
            }
        });
    }

    public void cargarArticulos(){
        AdminSQLiteOpenHelper adminBD = new AdminSQLiteOpenHelper(this, "administracionDB", null, 2);
        SQLiteDatabase baseDeDatos = adminBD.getReadableDatabase();

        listaDeArticulos = new ArrayList<>();

        Cursor cursor = baseDeDatos.rawQuery("SELECT * FROM ARTICULOS", null);

        if(cursor.moveToFirst()) {
            do{
                String codigo = cursor.getString(0);
                String descripcion = cursor.getString(1);
                String precio = cursor.getString(2);
                byte[] imagen = cursor.getBlob(3);
                listaDeArticulos.add(new Articulo(codigo, descripcion, precio, imagen));
            } while(cursor.moveToNext());
        } else {
            Toast.makeText(this, "No hay articulos registrados", Toast.LENGTH_SHORT).show();
        }
        cursor.close();
        baseDeDatos.close();

        ArrayAdapter<Articulo> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaDeArticulos);
        lvArticulos.setAdapter(adapter);
    }
}
