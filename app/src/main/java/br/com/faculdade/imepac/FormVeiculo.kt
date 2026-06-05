package br.com.faculdade.imepac

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.firestore.FirebaseFirestore

class FormVeiculo : AppCompatActivity() {

    private lateinit var edit_marca_modelo: EditText
    private lateinit var edit_identificacao: EditText
    private lateinit var edit_horimetro_inicial: EditText
    private lateinit var spinner_tipo: Spinner
    private lateinit var bt_salvar_veiculo: Button
    private lateinit var progressbar_veiculo: ProgressBar
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form_veiculo)

        supportActionBar?.hide()

        IniciarComponentes()

        db = FirebaseFirestore.getInstance()

        // Preencher o Spinner com os tipos de equipamento
        val tiposEquipamento = listOf("Ligeiro", "Trator", "Colheitadeira", "Implemento")
        val adapterSpinner = ArrayAdapter(this, android.R.layout.simple_spinner_item, tiposEquipamento)
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner_tipo.adapter = adapterSpinner

        bt_salvar_veiculo.setOnClickListener { it: View ->
            val marcaModelo = edit_marca_modelo.text.toString().trim()
            val identificacao = edit_identificacao.text.toString().trim()
            val horimetro = edit_horimetro_inicial.text.toString().trim()

            if (marcaModelo.isEmpty() || identificacao.isEmpty() || horimetro.isEmpty()) {
                Snackbar.make(it, "Preencha todos os campos obrigatórios", Snackbar.LENGTH_LONG).show()
            } else {
                salvarVeiculo(it)
            }
        }
    }

    private fun salvarVeiculo(view: View) {
        val marcaModelo = edit_marca_modelo.text.toString().trim()
        val identificacao = edit_identificacao.text.toString().trim()
        val horimetro = edit_horimetro_inicial.text.toString().trim()
        val tipo = spinner_tipo.selectedItem.toString()

        progressbar_veiculo.visibility = View.VISIBLE
        bt_salvar_veiculo.isEnabled = false

        // Modelo de dados conforme especificação (Insert 2)
        val veiculo = hashMapOf(
            "marca_modelo" to marcaModelo,
            "identificacao" to identificacao,
            "horimetro_inicial" to horimetro,
            "tipo" to tipo,
            "status" to "Disponível",       // Setado automaticamente — sem input do usuário
            "usuario_atual" to ""            // Setado automaticamente — sem input do usuário
        )

        db.collection("Veiculos")
            .add(veiculo)
            .addOnSuccessListener {
                progressbar_veiculo.visibility = View.GONE
                Snackbar.make(view, "Equipamento cadastrado com sucesso!", Snackbar.LENGTH_LONG).show()
                // Aguarda o Snackbar aparecer antes de fechar
                view.postDelayed({ finish() }, 1500)
            }
            .addOnFailureListener { e ->
                progressbar_veiculo.visibility = View.GONE
                bt_salvar_veiculo.isEnabled = true
                Snackbar.make(view, "Erro ao cadastrar: ${e.message}", Snackbar.LENGTH_LONG).show()
            }
    }

    private fun IniciarComponentes() {
        edit_marca_modelo = findViewById(R.id.edit_marca_modelo)
        edit_identificacao = findViewById(R.id.edit_identificacao)
        edit_horimetro_inicial = findViewById(R.id.edit_horimetro_inicial)
        spinner_tipo = findViewById(R.id.spinner_tipo)
        bt_salvar_veiculo = findViewById(R.id.bt_salvar_veiculo)
        progressbar_veiculo = findViewById(R.id.progressbar_veiculo)
    }
}
