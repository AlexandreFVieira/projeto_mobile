package br.com.faculdade.imepac

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.firestore.FirebaseFirestore

class DetalheVeiculo : AppCompatActivity() {

    private lateinit var progressbarDetalhe: ProgressBar
    private lateinit var containerDados: LinearLayout
    private lateinit var tvDetIdentificacao: TextView
    private lateinit var tvDetMarcaModelo: TextView
    private lateinit var tvDetTipo: TextView
    private lateinit var tvDetHorimetro: TextView
    private lateinit var tvDetStatus: TextView
    private lateinit var tvDetUsuarioAtual: TextView
    private lateinit var btRegistrarOperacao: Button
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalhe_veiculo)

        supportActionBar?.hide()

        db = FirebaseFirestore.getInstance()

        IniciarComponentes()

        // Recebe o documentId enviado pelo VeiculoAdapter via Intent
        val documentId = intent.getStringExtra("documentId")

        if (documentId.isNullOrEmpty()) {
            finish()
            return
        }

        buscarVeiculo(documentId)

        btRegistrarOperacao.setOnClickListener {
            val intent = Intent(this, AtualizarVeiculo::class.java)
            intent.putExtra("documentId", documentId)
            startActivity(intent)
        }
    }

    /**
     * Single Read: busca o documento pelo documentId diretamente,
     * sem filtros — equivalente a .document(id).get()
     */
    private fun buscarVeiculo(documentId: String) {
        progressbarDetalhe.visibility = View.VISIBLE

        db.collection("Veiculos")
            .document(documentId)
            .get()
            .addOnSuccessListener { document ->
                progressbarDetalhe.visibility = View.GONE

                if (document != null && document.exists()) {
                    val identificacao = document.getString("identificacao") ?: "-"
                    val marcaModelo = document.getString("marca_modelo") ?: "-"
                    val tipo = document.getString("tipo") ?: "-"
                    val medicao     = document.getString("medicao_inicial")
                                      ?: document.getString("horimetro_inicial") ?: "-"
                    val tipoMedicao = document.getString("tipo_medicao") ?: "Horímetro"
                    val status = document.getString("status") ?: "Disponível"
                    val usuarioAtual = document.getString("usuario_atual")
                        .let { if (it.isNullOrEmpty()) "Nenhum" else it }

                    tvDetIdentificacao.text = identificacao
                    tvDetMarcaModelo.text = marcaModelo
                    tvDetTipo.text = tipo
                    tvDetHorimetro.text = "$medicao $tipoMedicao"
                    tvDetStatus.text = status
                    tvDetUsuarioAtual.text = usuarioAtual

                    // Badge colorido no campo status
                    val badgeDrawable = when (status) {
                        "Em Uso" -> ContextCompat.getDrawable(this, R.drawable.badge_em_uso)
                        "Em Manutenção" -> ContextCompat.getDrawable(this, R.drawable.badge_manutencao)
                        else -> ContextCompat.getDrawable(this, R.drawable.badge_disponivel)
                    }
                    tvDetStatus.background = badgeDrawable

                    // Exibir card e botão após carregar
                    containerDados.visibility = View.VISIBLE
                    btRegistrarOperacao.visibility = View.VISIBLE
                } else {
                    println("Documento não encontrado: $documentId")
                    finish()
                }
            }
            .addOnFailureListener { e ->
                progressbarDetalhe.visibility = View.GONE
                println("Erro ao buscar detalhe: ${e.message}")
                finish()
            }
    }

    private fun IniciarComponentes() {
        progressbarDetalhe = findViewById(R.id.progressbar_detalhe)
        containerDados = findViewById(R.id.container_dados)
        tvDetIdentificacao = findViewById(R.id.tv_det_identificacao)
        tvDetMarcaModelo = findViewById(R.id.tv_det_marca_modelo)
        tvDetTipo = findViewById(R.id.tv_det_tipo)
        tvDetHorimetro = findViewById(R.id.tv_det_horimetro)
        tvDetStatus = findViewById(R.id.tv_det_status)
        tvDetUsuarioAtual = findViewById(R.id.tv_det_usuario_atual)
        btRegistrarOperacao = findViewById(R.id.bt_registrar_operacao)
    }
}
