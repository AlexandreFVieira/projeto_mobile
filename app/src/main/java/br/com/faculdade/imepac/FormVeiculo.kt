package br.com.faculdade.imepac

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.firestore.FirebaseFirestore

class FormVeiculo : AppCompatActivity() {

    private lateinit var spinnerCategoria: Spinner
    private lateinit var spinnerTipo: Spinner
    private lateinit var editMarcaModelo: EditText
    private lateinit var editIdentificacao: EditText
    private lateinit var editMedicaoInicial: EditText
    private lateinit var tvLabelMedicao: TextView
    private lateinit var btSalvarVeiculo: Button
    private lateinit var progressbarVeiculo: ProgressBar
    private lateinit var db: FirebaseFirestore

    private var tipoMedicaoAtual = "Horímetro"   // Padrão inicial

    private val tiposAgricola = listOf(
        "-- Selecione o tipo --", "Trator", "Colheitadeira",
        "Plantadeira", "Pulverizador", "Retroescavadeira", "Implemento Agrícola"
    )
    private val tiposFrota = listOf(
        "-- Selecione o tipo --", "Pick-up / Utilitário", "Caminhão",
        "Van / Kombi", "Carro Passeio", "Ônibus"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form_veiculo)
        supportActionBar?.hide()
        db = FirebaseFirestore.getInstance()
        IniciarComponentes()
        configurarSpinnerCategoria()

        btSalvarVeiculo.setOnClickListener { validarESalvar(it) }
    }

    private fun IniciarComponentes() {
        spinnerCategoria    = findViewById(R.id.spinner_categoria)
        spinnerTipo         = findViewById(R.id.spinner_tipo)
        editMarcaModelo     = findViewById(R.id.edit_marca_modelo)
        editIdentificacao   = findViewById(R.id.edit_identificacao)
        editMedicaoInicial  = findViewById(R.id.edit_medicao_inicial)
        tvLabelMedicao      = findViewById(R.id.tv_label_medicao)
        btSalvarVeiculo     = findViewById(R.id.bt_salvar_veiculo)
        progressbarVeiculo  = findViewById(R.id.progressbar_veiculo)
    }

    private fun configurarSpinnerCategoria() {
        val categorias = listOf("-- Selecione a categoria --", "Máquina Agrícola", "Veículo de Frota")
        val adapterCat = ArrayAdapter(this, android.R.layout.simple_spinner_item, categorias)
        adapterCat.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategoria.adapter = adapterCat

        spinnerCategoria.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                when (pos) {
                    1 -> configurarParaAgricola()
                    2 -> configurarParaFrota()
                    else -> limparSpinnerTipo()
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun configurarParaAgricola() {
        tipoMedicaoAtual = "Horímetro"
        tvLabelMedicao.text = "Horímetro Inicial (h)"
        editMedicaoInicial.hint = "Ex: 1520"
        popularSpinnerTipo(tiposAgricola)
    }

    private fun configurarParaFrota() {
        tipoMedicaoAtual = "Quilometragem"
        tvLabelMedicao.text = "Quilometragem Atual (km)"
        editMedicaoInicial.hint = "Ex: 45000"
        popularSpinnerTipo(tiposFrota)
    }

    private fun limparSpinnerTipo() {
        val placeholder = listOf("-- Selecione primeiro a categoria --")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, placeholder)
        spinnerTipo.adapter = adapter
    }

    private fun popularSpinnerTipo(tipos: List<String>) {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, tipos)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerTipo.adapter = adapter
    }

    private fun validarESalvar(view: View) {
        val posCategoria = spinnerCategoria.selectedItemPosition
        val posTipo      = spinnerTipo.selectedItemPosition
        val marcaModelo  = editMarcaModelo.text.toString().trim()
        val identificacao = editIdentificacao.text.toString().trim()
        val medicao      = editMedicaoInicial.text.toString().trim()

        if (posCategoria == 0) {
            Snackbar.make(view, "Selecione a categoria do equipamento.", Snackbar.LENGTH_LONG).show(); return
        }
        if (posTipo == 0) {
            Snackbar.make(view, "Selecione o tipo do equipamento.", Snackbar.LENGTH_LONG).show(); return
        }
        if (marcaModelo.isEmpty()) {
            Snackbar.make(view, "Informe a marca/modelo.", Snackbar.LENGTH_LONG).show(); return
        }
        if (identificacao.isEmpty()) {
            Snackbar.make(view, "Informe a identificação ou placa.", Snackbar.LENGTH_LONG).show(); return
        }
        if (medicao.isEmpty()) {
            Snackbar.make(view, "Informe o valor de $tipoMedicaoAtual.", Snackbar.LENGTH_LONG).show(); return
        }

        val categoriaTexto = spinnerCategoria.selectedItem.toString()
        val tipoTexto      = spinnerTipo.selectedItem.toString()
        val tipoCompleto   = "$categoriaTexto - $tipoTexto"

        salvarVeiculo(view, marcaModelo, identificacao, tipoCompleto, medicao)
    }

    private fun salvarVeiculo(view: View, marcaModelo: String, identificacao: String,
                               tipo: String, medicao: String) {
        progressbarVeiculo.visibility = View.VISIBLE
        btSalvarVeiculo.isEnabled = false

        val veiculo = hashMapOf(
            "marca_modelo"    to marcaModelo,
            "identificacao"   to identificacao,
            "tipo"            to tipo,
            "tipo_medicao"    to tipoMedicaoAtual,
            "medicao_inicial" to medicao,
            "status"          to "Disponível",
            "usuario_atual"   to ""
        )

        db.collection("Veiculos").add(veiculo)
            .addOnSuccessListener {
                progressbarVeiculo.visibility = View.GONE
                Snackbar.make(view, "Equipamento cadastrado com sucesso!", Snackbar.LENGTH_LONG).show()
                view.postDelayed({ finish() }, 1500)
            }
            .addOnFailureListener { e ->
                progressbarVeiculo.visibility = View.GONE
                btSalvarVeiculo.isEnabled = true
                Snackbar.make(view, "Erro ao cadastrar: ${e.message}", Snackbar.LENGTH_LONG).show()
            }
    }
}
