package com.bruno.brunoprojeto2bim

import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

import com.google.android.material.floatingactionbutton.FloatingActionButton

import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        val btnNovoGasto =
            findViewById<FloatingActionButton>(
                R.id.btnNovoGasto
            )

        val txtTotal =
            findViewById<TextView>(R.id.txtTotal)

        val txtQuantidade =
            findViewById<TextView>(R.id.txtQuantidade)

        val txtSemGastos =
            findViewById<TextView>(
                R.id.txtSemGastos
            )

        val listaGastos =
            findViewById<ListView>(R.id.listaGastos)

        val spinnerCategoria =
            findViewById<Spinner>(
                R.id.spinnerCategoria
            )

        val grafico =
            findViewById<PieChart>(
                R.id.graficoPizza
            )

        btnNovoGasto.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    CadastroActivity::class.java
                )
            )
        }

        val repo = GastosRepository()

        repo.listarDespesas { lista ->

            var total = 0.0

            val categorias =
                mutableMapOf<String, Float>()

            val categoriasFiltro =
                mutableListOf("Todas")

            val listaOrdenada =
                lista.sortedByDescending {

                    it["data"].toString().toLong()
                }

            for (gasto in listaOrdenada) {

                val valor =
                    gasto["valor"]
                        .toString()
                        .replace(",", ".")
                        .toDouble()

                val categoria =
                    gasto["categoria"]
                        .toString()

                if (
                    !categoriasFiltro.contains(categoria)
                ) {

                    categoriasFiltro.add(categoria)
                }

                val dataGasto =
                    Date(
                        gasto["data"]
                            .toString()
                            .toLong()
                    )

                val hoje = Date()

                val formatoMes =
                    SimpleDateFormat(
                        "MM/yyyy",
                        Locale.getDefault()
                    )

                if (
                    formatoMes.format(dataGasto)
                    ==
                    formatoMes.format(hoje)
                ) {

                    total += valor

                    categorias[categoria] =
                        (categorias[categoria] ?: 0f) +
                                valor.toFloat()
                }
            }

            txtTotal.text =
                "R$ %.2f".format(total)
                    .replace(".", ",")

            txtQuantidade.text =
                lista.size.toString()

            val spinnerAdapter =
                ArrayAdapter(
                    this,
                    android.R.layout.simple_spinner_item,
                    categoriasFiltro
                )

            spinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )

            spinnerCategoria.adapter =
                spinnerAdapter

            if (lista.isEmpty()) {

                txtSemGastos.visibility =
                    View.VISIBLE

                listaGastos.visibility =
                    View.GONE

            } else {

                txtSemGastos.visibility =
                    View.GONE

                listaGastos.visibility =
                    View.VISIBLE
            }

            val entradas =
                arrayListOf<PieEntry>()

            for ((categoria, valor) in categorias) {

                entradas.add(
                    PieEntry(
                        valor,
                        categoria
                    )
                )
            }

            val dataSet =
                PieDataSet(
                    entradas,
                    ""
                )

            dataSet.colors = listOf(

                android.graphics.Color.parseColor("#D3C2CD"),
                android.graphics.Color.parseColor("#849E15"),
                android.graphics.Color.parseColor("#92A2A6"),
                android.graphics.Color.parseColor("#B28622"),
                android.graphics.Color.parseColor("#F8CABA"),
                android.graphics.Color.parseColor("#D8560E"),
                android.graphics.Color.parseColor("#EFCE7B"),
                android.graphics.Color.parseColor("#E1903E"),
                android.graphics.Color.parseColor("#6777B6"),
                android.graphics.Color.parseColor("#2B2B23"),
                android.graphics.Color.parseColor("#D17089"),
                android.graphics.Color.parseColor("#CBD183")
            )

            val data =
                PieData(dataSet)

            data.setValueTextSize(14f)

            data.setValueFormatter(
                object : com.github.mikephil.charting.formatter.ValueFormatter() {

                    override fun getPieLabel(
                        value: Float,
                        pieEntry: PieEntry?
                    ): String {

                        return "R$ ${value.toInt()}"
                    }
                }
            )

            grafico.data = data

            grafico.description.isEnabled = false

            grafico.centerText =
                "Gastos"

            grafico.animateY(1000)

            grafico.legend.textSize = 11f

            grafico.setExtraOffsets(
                10f,
                10f,
                10f,
                8f
            )

            grafico.holeRadius = 50f

            grafico.transparentCircleRadius = 40f

            grafico.setUsePercentValues(false)

            grafico.setDrawEntryLabels(false)

            grafico.invalidate()

            fun atualizarLista() {

                val categoriaSelecionada =
                    spinnerCategoria.selectedItem?.toString()
                        ?: "Todas"

                val listaFiltrada =

                    if (
                        categoriaSelecionada == "Todas"
                    ) {

                        listaOrdenada

                    } else {

                        listaOrdenada.filter {

                            it["categoria"]
                                .toString() ==
                                    categoriaSelecionada
                        }
                    }

                val adapter =
                    object : ArrayAdapter<Map<String, Any>>(
                        this,
                        R.layout.item_gasto,
                        listaFiltrada
                    ) {

                        override fun getView(
                            position: Int,
                            convertView: View?,
                            parent: ViewGroup
                        ): View {

                            val view =
                                convertView ?: LayoutInflater
                                    .from(context)
                                    .inflate(
                                        R.layout.item_gasto,
                                        parent,
                                        false
                                    )

                            val gasto =
                                listaFiltrada[position]

                            val txtInfo =
                                view.findViewById<TextView>(
                                    R.id.txtInfo
                                )

                            val btnExcluir =
                                view.findViewById<ImageButton>(
                                    R.id.btnExcluir
                                )

                            val btnEditar =
                                view.findViewById<ImageButton>(
                                    R.id.btnEditar
                                )

                            val descricao =
                                gasto["descricao"].toString()

                            val categoria =
                                gasto["categoria"].toString()

                            val valor =
                                gasto["valor"].toString()

                            val dataGasto =
                                gasto["data"]
                                    .toString()
                                    .toLong()

                            val dataFormatada =
                                SimpleDateFormat(
                                    "dd/MM/yyyy HH:mm",
                                    Locale.getDefault()
                                ).format(Date(dataGasto))

                            txtInfo.text =

                                "$descricao\n" +
                                        "$categoria\n" +
                                        "R$ $valor\n" +
                                        dataFormatada

                            btnExcluir.setOnClickListener {

                                AlertDialog.Builder(context)
                                    .setTitle("Excluir")
                                    .setMessage(
                                        "Deseja mesmo excluir?"
                                    )
                                    .setPositiveButton("Sim") {
                                            _, _ ->

                                        repo.excluirDespesa(
                                            gasto["id"].toString()
                                        )
                                    }
                                    .setNegativeButton(
                                        "Não",
                                        null
                                    )
                                    .show()
                            }

                            btnEditar.setOnClickListener {

                                AlertDialog.Builder(context)
                                    .setTitle("Editar")
                                    .setMessage(
                                        "Deseja mesmo editar?"
                                    )
                                    .setPositiveButton("Sim") {
                                            _, _ ->

                                        val intent =
                                            Intent(
                                                context,
                                                CadastroActivity::class.java
                                            )

                                        intent.putExtra(
                                            "id",
                                            gasto["id"].toString()
                                        )

                                        intent.putExtra(
                                            "descricao",
                                            descricao
                                        )

                                        intent.putExtra(
                                            "valor",
                                            valor
                                        )

                                        intent.putExtra(
                                            "categoria",
                                            categoria
                                        )

                                        context.startActivity(intent)
                                    }
                                    .setNegativeButton(
                                        "Não",
                                        null
                                    )
                                    .show()
                            }

                            return view
                        }
                    }

                listaGastos.adapter = adapter
            }

            spinnerCategoria.onItemSelectedListener =

                object : AdapterView.OnItemSelectedListener {

                    override fun onItemSelected(
                        parent: AdapterView<*>?,
                        view: View?,
                        position: Int,
                        id: Long
                    ) {

                        atualizarLista()
                    }

                    override fun onNothingSelected(
                        parent: AdapterView<*>?
                    ) {
                    }
                }

            atualizarLista()
        }
    }
}