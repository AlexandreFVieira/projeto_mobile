package br.com.faculdade.imepac

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth

class FormLogin : AppCompatActivity() {

    // Declarando as variáveis que receberão os elementos do XML[cite: 5]
    private lateinit var edit_email: EditText
    private lateinit var edit_senha: EditText
    private lateinit var bt_entrada: Button
    private lateinit var progressbar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form_login)

        // Esconder a barra de navegação no topo (Toolbar)[cite: 5]
        supportActionBar?.hide()

        // Chama a função que conecta as variáveis aos IDs da tela[cite: 5]
        IniciarComponentes()

        val linkFormCadastro = findViewById<TextView>(R.id.text_tela_cadastro)

        linkFormCadastro.setOnClickListener {
            val intent = Intent(this, FormCadastro::class.java)
            startActivity(intent)
        }

        // Configurando o clique do botão de Entrar[cite: 5]
        bt_entrada.setOnClickListener { it: View ->
            val email = edit_email.text.toString()
            val senha = edit_senha.text.toString()

            if (email.isEmpty() || senha.isEmpty()) {
                val mensagemErro = "Campos não preenchidos, tente novamente"
                val snackbar = Snackbar.make(it, mensagemErro, Snackbar.LENGTH_LONG)
                snackbar.show()
            } else {
                AutenticarUsuario()
            }
        }
    }

    // Função que faz a autenticação no Firebase[cite: 5]
    private fun AutenticarUsuario() {
        val email = edit_email.text.toString()
        val senha = edit_senha.text.toString()

        FirebaseAuth.getInstance().signInWithEmailAndPassword(email, senha)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // Autenticação bem-sucedida: esconde barra de progresso e vai para TelaPrincipal[cite: 5]
                    progressbar.visibility = View.GONE
                    val intent = Intent(this@FormLogin, TelaPrincipal::class.java)
                    startActivity(intent)
                    finish() // Finaliza a tela de login para o usuário não voltar a ela clicando em "Voltar"[cite: 5]
                } else {
                    // Autenticação falhou: exibe o erro[cite: 5]
                    val mensagemErro = task.exception?.message
                    Snackbar.make(
                        findViewById(android.R.id.content),
                        "Erro ao autenticar usuário: $mensagemErro",
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
    }

    // Função que busca os elementos pelo ID[cite: 5]
    private fun IniciarComponentes() {
        edit_email = findViewById(R.id.edit_email_login)
        edit_senha = findViewById(R.id.edit_senha_login)
        bt_entrada = findViewById(R.id.bt_entrada)
        progressbar = findViewById(R.id.progressbar)
    }
}