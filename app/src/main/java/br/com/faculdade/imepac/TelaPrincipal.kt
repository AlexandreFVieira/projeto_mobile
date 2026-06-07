package br.com.faculdade.imepac

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class TelaPrincipal : AppCompatActivity() {

    private lateinit var cardListaFrota: LinearLayout
    private lateinit var cardFormVeiculo: LinearLayout
    private lateinit var cardMeuPerfil: LinearLayout
    private lateinit var cardHistoricoFrota: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tela_principal)

        supportActionBar?.hide()

        IniciarComponentes()

        cardListaFrota.setOnClickListener {
            startActivity(Intent(this, ListaFrota::class.java))
        }

        cardFormVeiculo.setOnClickListener {
            startActivity(Intent(this, FormVeiculo::class.java))
        }

        cardMeuPerfil.setOnClickListener {
            startActivity(Intent(this, TelaPerfil::class.java))
        }

        cardHistoricoFrota.setOnClickListener {
            startActivity(Intent(this, HistoricoFrota::class.java))
        }
    }

    private fun IniciarComponentes() {
        cardListaFrota     = findViewById(R.id.card_lista_frota)
        cardFormVeiculo    = findViewById(R.id.card_form_veiculo)
        cardMeuPerfil      = findViewById(R.id.card_meu_perfil)
        cardHistoricoFrota = findViewById(R.id.card_historico_frota)
    }
}