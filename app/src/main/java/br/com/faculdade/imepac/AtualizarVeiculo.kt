package br.com.faculdade.imepac

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.firestore.FirebaseFirestore

class AtualizarVeiculo : AppCompatActivity() {

    private lateinit var spinnerStatus: Spinner
    private lateinit var editUsuarioAtual: EditText
    private lateinit var btSalvarOperacao: Button
    private lateinit var progressbarAtualizar: ProgressBar
    private lateinit var db: FirebaseFirestore
    private lateinit var documentId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_atualizar_veiculo)

        supportActionBar?.hide()

        db = FirebaseFirestore.getInstance()

        IniciarComponentes()

        // Recebe o documentId passado por DetalheVeiculo
        documentId = intent.getStringExtra("documentId") ?: run {
            finish()
            return
        }

        // Preencher o Spinner de status
        val statusList = listOf("Disponível", "Em Uso", "Em Manutenção")
        val adapterSpinner = ArrayAdapter(this, android.R.layout.simple_spinner_item, statusList)
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerStatus.adapter = adapterSpinner

        btSalvarOperacao.setOnClickListener { view ->
            val statusSelecionado = spinnerStatus.selectedItem.toString()
            val operador = editUsuarioAtual.text.toString().trim()

            // ============================================================
            // REGRA DE NEGÓCIO CRÍTICA — GLPI
            // Quando status = "Em Manutenção": NÃO executar update.
            // Exibir AlertDialog orientando a atualizar o ticket GLPI
            // já existente do fornecedor responsável.
            // ============================================================
            if (statusSelecionado == "Em Manutenção") {
                AlertDialog.Builder(this)
                    .setTitle("🔧 Equipamento em Manutenção")
                    .setMessage(
                        "Este equipamento já possui um chamado aberto no sistema GLPI do fornecedor responsável.\n\n" +
                        "Não é necessário criar um novo chamado.\n\n" +
                        "Por favor, acesse o GLPI e atualize o ticket existente com as informações mais recentes sobre a manutenção."
                    )
                    .setPositiveButton("Entendido") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .setCancelable(true)
                    .show()
                return@setOnClickListener
            }

            // ============================================================
            // REGRA: "Em Uso" exige operador preenchido
            // ============================================================
            if (statusSelecionado == "Em Uso" && operador.isEmpty()) {
                Snackbar.make(
                    view,
                    "Informe o nome do operador para status \"Em Uso\"",
                    Snackbar.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            // ============================================================
            // REGRA: "Disponível" limpa o operador automaticamente
            // ============================================================
            val operadorFinal = if (statusSelecionado == "Disponível") "" else operador

            atualizarVeiculo(view, statusSelecionado, operadorFinal)
        }
    }

    /**
     * Update Firestore: atualiza apenas os campos status e usuario_atual
     * no documento identificado por documentId.
     */
    private fun atualizarVeiculo(view: View, status: String, usuarioAtual: String) {
        progressbarAtualizar.visibility = View.VISIBLE
        btSalvarOperacao.isEnabled = false

        val atualizacoes = mapOf(
            "status" to status,
            "usuario_atual" to usuarioAtual
        )

        db.collection("Veiculos")
            .document(documentId)
            .update(atualizacoes)
            .addOnSuccessListener {
                progressbarAtualizar.visibility = View.GONE
                Snackbar.make(view, "Operação registrada com sucesso!", Snackbar.LENGTH_LONG).show()
                view.postDelayed({ finish() }, 1500)
            }
            .addOnFailureListener { e ->
                progressbarAtualizar.visibility = View.GONE
                btSalvarOperacao.isEnabled = true
                Snackbar.make(view, "Erro ao salvar: ${e.message}", Snackbar.LENGTH_LONG).show()
            }
    }

    private fun IniciarComponentes() {
        spinnerStatus = findViewById(R.id.spinner_status)
        editUsuarioAtual = findViewById(R.id.edit_usuario_atual)
        btSalvarOperacao = findViewById(R.id.bt_salvar_operacao)
        progressbarAtualizar = findViewById(R.id.progressbar_atualizar)
    }
}
