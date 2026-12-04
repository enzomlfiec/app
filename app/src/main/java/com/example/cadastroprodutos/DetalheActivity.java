package com.example.cadastroprodutos;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DetalheActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalhe);

        TextView txtDetalheId = findViewById(R.id.txtDetalheId);
        TextView txtDetalheInfo = findViewById(R.id.txtDetalheInfo);
        Button btnExcluir = findViewById(R.id.btnExcluir);
        Button btnVoltar = findViewById(R.id.btnVoltar);

        long id = getIntent().getLongExtra("id", -1);
        txtDetalheId.setText("ID recebido: " + id);

        ProdutoDAO dao = new ProdutoDAO(this);
        Produto produto = dao.buscarPorId(id);

        if (produto != null) {
            txtDetalheInfo.setText(produto.getNome() + " - R$ " + produto.getPreco());
        } else {
            txtDetalheInfo.setText("Produto não encontrado.");
            btnExcluir.setEnabled(false);
        }

        btnExcluir.setOnClickListener(v -> {
            dao.excluir(id);
            Toast.makeText(this, "Produto excluído", Toast.LENGTH_SHORT).show();
            finish();
        });

        btnVoltar.setOnClickListener(v -> finish());
    }
}
