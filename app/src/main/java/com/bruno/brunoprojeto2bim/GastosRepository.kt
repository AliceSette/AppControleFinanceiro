package com.bruno.brunoprojeto2bim

import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class GastosRepository {

    private val database = FirebaseDatabase.getInstance()

    fun salvarDespesa(
        descricao: String,
        valor: Double,
        categoria: String
    ) {

        val uid = "teste"

        val despesaId = database
            .getReference("despesas")
            .child(uid)
            .push()
            .key ?: return

        val despesa = mapOf(
            "id" to despesaId,
            "descricao" to descricao,
            "valor" to valor,
            "categoria" to categoria,
            "data" to System.currentTimeMillis()
        )

        database
            .getReference("despesas")
            .child(uid)
            .child(despesaId)
            .setValue(despesa)
    }

    fun editarDespesa(
        id: String,
        descricao: String,
        valor: Double,
        categoria: String
    ) {

        val uid = "teste"

        val despesa = mapOf(
            "id" to id,
            "descricao" to descricao,
            "valor" to valor,
            "categoria" to categoria,
            "data" to System.currentTimeMillis()
        )

        database
            .getReference("despesas")
            .child(uid)
            .child(id)
            .setValue(despesa)
    }

    fun excluirDespesa(id: String) {

        val uid = "teste"

        database
            .getReference("despesas")
            .child(uid)
            .child(id)
            .removeValue()
    }

    fun listarDespesas(
        callback: (List<Map<String, Any>>) -> Unit
    ) {

        val uid = "teste"

        database
            .getReference("despesas")
            .child(uid)
            .addValueEventListener(

                object : ValueEventListener {

                    override fun onDataChange(snapshot: DataSnapshot) {

                        val lista =
                            mutableListOf<Map<String, Any>>()

                        for (item in snapshot.children) {

                            val despesa =
                                item.value as? Map<String, Any>

                            if (despesa != null) {

                                lista.add(despesa)
                            }
                        }

                        callback(lista)
                    }

                    override fun onCancelled(error: DatabaseError) {
                    }
                }
            )
    }

}