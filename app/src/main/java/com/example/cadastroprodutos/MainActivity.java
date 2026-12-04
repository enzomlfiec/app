package com.example.cadastroprodutos;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText editNome;
    private EditText editPreco;
    private CheckBox checkPromocao;
    private EditText editDesconto;
    private EditText editBusca;
    private TextView txtResultado;

    private ProdutoDAO dao;
    private long ultimoId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editNome = findViewById(R.id.editNome);
        editPreco = findViewById(R.id.editPreco);
        checkPromocao = findViewById(R.id.checkPromocao);
        editDesconto = findViewById(R.id.editDesconto);
        editBusca = findViewById(R.id.editBusca);
        txtResultado = findViewById(R.id.txtResultado);

        Button btnBuscar = findViewById(R.id.btnBuscar);
        Button btnVerDetalhe = findViewById(R.id.btnVerDetalhe);

        dao = new ProdutoDAO(this);

        checkPromocao.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                editDesconto.setVisibility(View.VISIBLE);
            } else {
                editDesconto.setVisibility(View.GONE);
                editDesconto.setText("");
            }
        });

        btnBuscar.setOnClickListener(v -> {
            String termo = editBusca.getText().toString().trim();
            List<Produto> encontrados = dao.buscarPorNome(termo);
            exibirLista(encontrados);
        });

        btnVerDetalhe.setOnClickListener(v -> {
            if (ultimoId == -1) {
                Toast.makeText(this, "Cadastre um produto primeiro", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(MainActivity.this, DetalheActivity.class);
            intent.putExtra("id", ultimoId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        List<Produto> todos = dao.listar();
        exibirLista(todos);
        if (!todos.isEmpty()) {
            ultimoId = todos.get(todos.size() - 1).getId();
        } else {
            ultimoId = -1;
        }
    }

    public void cadastrarProduto(View view) {
        String nome = editNome.getText().toString().trim();
        String precoTexto = editPreco.getText().toString().trim();

        if (nome.isEmpty()) {
            editNome.setError("Informe o nome");
            return;
        }

        if (precoTexto.isEmpty()) {
            editPreco.setError("Informe o preço");
            return;
        }

        double preco;
        try {
            preco = Double.parseDouble(precoTexto);
        } catch (NumberFormatException e) {
            editPreco.setError("Preço inválido");
            return;
        }

        if (preco <= 0) {
            editPreco.setError("Preço deve ser maior que zero");
            return;
        }

        if (checkPromocao.isChecked()) {
            String descTexto = editDesconto.getText().toString().trim();
            if (descTexto.isEmpty()) {
                editDesconto.setError("Informe o desconto");
                return;
            }
            double desconto;
            try {
                desconto = Double.parseDouble(descTexto);
            } catch (NumberFormatException e) {
                editDesconto.setError("Desconto inválido");
                return;
            }
            if (desconto <= 0 || desconto >= 100) {
                editDesconto.setError("Desconto deve ser entre 1 e 99");
                return;
            }
            preco = preco - (preco * desconto / 100.0);
        }

        Produto produto = new Produto(nome, preco);
        ultimoId = dao.inserir(produto);

        Toast.makeText(this, "Salvo com ID: " + ultimoId, Toast.LENGTH_SHORT).show();

        editNome.setText("");
        editPreco.setText("");
        checkPromocao.setChecked(false);

        exibirLista(dao.listar());
    }

    private void exibirLista(List<Produto> lista) {
        if (lista.isEmpty()) {
            txtResultado.setText("Nenhum produto encontrado.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Produto p : lista) {
            sb.append(p.getId())
              .append(" - ")
              .append(p.getNome())
              .append(" (R$ ")
              .append(p.getPreco())
              .append(")\n");
        }
        txtResultado.setText(sb.toString());
    }
}
