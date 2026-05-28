package com.bruno.brunoprojeto2bim

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity

class CadastroActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_cadastro)

        val edtDescricao =
            findViewById<EditText>(R.id.edtDescricao)

        val edtValor =
            findViewById<EditText>(R.id.edtValor)

        val edtCategoria =
            findViewById<AutoCompleteTextView>(R.id.edtCategoria)

        val btnSalvar =
            findViewById<Button>(R.id.btnSalvar)

        val categorias = arrayListOf<String>()

        val repo = GastosRepository()

        val idRecebido =
            intent.getStringExtra("id")

        if (idRecebido != null) {

            edtDescricao.setText(
                intent.getStringExtra("descricao")
            )

            edtValor.setText(
                intent.getStringExtra("valor")
            )

            edtCategoria.setText(
                intent.getStringExtra("categoria")
            )
        }

        repo.listarDespesas { lista ->

            for (gasto in lista) {

                val categoria =
                    gasto["categoria"].toString()

                if (!categorias.contains(categoria)) {

                    categorias.add(categoria)
                }
            }

            val adapter = ArrayAdapter(
                this,
                android.R.layout.simple_dropdown_item_1line,
                categorias
            )

            edtCategoria.setAdapter(adapter)
        }

        btnSalvar.setOnClickListener {

            val descricao =
                edtDescricao.text.toString()

            val valor =
                edtValor.text.toString()
                    .replace(",", ".")
                    .toDoubleOrNull() ?: 0.0

            val categoria =
                edtCategoria.text.toString()

            if (idRecebido != null) {
                repo.editarDespesa(
                    idRecebido,
                    descricao,
                    valor,
                    categoria
                )

            } else {

                repo.salvarDespesa(
                    descricao,
                    valor,
                    categoria
                )
            }

            finish()
        }
    }
}