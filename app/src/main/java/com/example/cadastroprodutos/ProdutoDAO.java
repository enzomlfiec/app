package com.example.cadastroprodutos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    private final DatabaseHelper helper;

    public ProdutoDAO(Context context) {
        this.helper = new DatabaseHelper(context);
    }

    public long inserir(Produto produto) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nome", produto.getNome());
        values.put("preco", produto.getPreco());
        long id = db.insert("produtos", null, values);
        db.close();
        return id;
    }

    public List<Produto> listar() {
        List<Produto> lista = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, nome, preco FROM produtos", null);

        while (cursor.moveToNext()) {
            long id = cursor.getLong(0);
            String nome = cursor.getString(1);
            double preco = cursor.getDouble(2);
            lista.add(new Produto(id, nome, preco));
        }

        cursor.close();
        db.close();
        return lista;
    }

    public List<Produto> buscarPorNome(String nomeBusca) {
        List<Produto> lista = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        String sql = "SELECT id, nome, preco FROM produtos WHERE nome LIKE ?";
        String[] args = new String[]{"%" + nomeBusca + "%"};
        Cursor cursor = db.rawQuery(sql, args);

        while (cursor.moveToNext()) {
            long id = cursor.getLong(0);
            String nome = cursor.getString(1);
            double preco = cursor.getDouble(2);
            lista.add(new Produto(id, nome, preco));
        }

        cursor.close();
        db.close();
        return lista;
    }

    public Produto buscarPorId(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        String sql = "SELECT id, nome, preco FROM produtos WHERE id = ?";
        String[] args = new String[]{String.valueOf(id)};
        Cursor cursor = db.rawQuery(sql, args);

        Produto produto = null;
        if (cursor.moveToFirst()) {
            produto = new Produto(
                    cursor.getLong(0),
                    cursor.getString(1),
                    cursor.getDouble(2)
            );
        }

        cursor.close();
        db.close();
        return produto;
    }

    public int atualizar(Produto produto) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nome", produto.getNome());
        values.put("preco", produto.getPreco());
        String[] args = new String[]{String.valueOf(produto.getId())};
        int linhas = db.update("produtos", values, "id = ?", args);
        db.close();
        return linhas;
    }

    public int excluir(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        String[] args = new String[]{String.valueOf(id)};
        int linhas = db.delete("produtos", "id = ?", args);
        db.close();
        return linhas;
    }
}
