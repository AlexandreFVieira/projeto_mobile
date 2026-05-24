package br.com.faculdade.imepac

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class FormLogin : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form_login)

        // Comando para esconder o Toolbar
        supportActionBar?.hide()

        val linkFormCadastro = findViewById<TextView>(R.id.text_tela_cadastro)
        // Define o que acontece ao clicar
        linkFormCadastro.setOnClickListener {
            // Cria a intenção de navegar para a FormCadastro
            val telaCadastro = Intent(this, FormCadastro::class.java)
            startActivity(telaCadastro)
        }
    }
}