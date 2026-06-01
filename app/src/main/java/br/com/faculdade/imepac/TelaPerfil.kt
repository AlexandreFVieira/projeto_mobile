package br.com.faculdade.imepac

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class TelaPerfil : AppCompatActivity() {

    // Declarando as variáveis (Slides 7 do Logout e 3 da Consulta)
    private lateinit var mailUser: EditText
    private lateinit var usuarioUser: EditText
    private lateinit var bt_sair: Button
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tela_perfil)

        supportActionBar?.hide()

        // Chama a função que vincula os IDs
        IniciarComponentes()

        // Inicia a ligação ao banco de dados Firestore
        db = FirebaseFirestore.getInstance()

        fetchAllNames()

        // Configuração do botão de Logout (Slide 9 do material de Logout)
        bt_sair.setOnClickListener { it: View ->
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this@TelaPerfil, FormLogin::class.java)
            startActivity(intent)
            finish()
        }
    }

    // A função onStart roda automaticamente quando a tela é aberta (Slide 5 da Consulta)
    override fun onStart() {
        super.onStart()
        // Pega o e-mail de quem acabou de fazer o login
        val userEmail = FirebaseAuth.getInstance().currentUser?.email

        // Já coloca o e-mail no campo de texto
        mailUser.setText(userEmail)

        // Se encontrou um e-mail, vai buscar o Nome associado a ele no banco de dados
        if (userEmail != null) {
            buscarNomeDoEmail(userEmail)
        }
    }

    // Função que faz a pesquisa lá na nuvem (Slide 6 e 10 da Consulta)
    private fun buscarNomeDoEmail(email: String) {
        val usuariosRef = db.collection("Usuarios")

        // Cria a regra: Procure alguém onde o campo "email" seja igual ao e-mail logado
        val query = usuariosRef.whereEqualTo("email", email)

        query.get()
            .addOnSuccessListener { querySnapshot ->
                if (!querySnapshot.isEmpty) {
                    // O documento foi encontrado
                    val documento = querySnapshot.documents[0]
                    val nome = documento.getString("nome")

                    if (nome != null) {
                        usuarioUser.setText(nome) // Escreve o nome na tela!
                    } else {
                        println("Nome não encontrado para o e-mail $email")
                    }
                } else {
                    println("Nenhum documento encontrado para o e-mail $email")
                }
            }
            .addOnFailureListener { e ->
                println("Erro ao buscar documento: $e")
            }
    }

    // Função de vinculo dos IDs
    private fun IniciarComponentes() {
        mailUser = findViewById(R.id.textEmailUser)
        usuarioUser = findViewById(R.id.textNomeUser)
        bt_sair = findViewById(R.id.bt_sair)
    }
    // Função "Brinde" para buscar todos os nomes cadastrados
    private fun fetchAllNames() {
        val db = FirebaseFirestore.getInstance()
        // Certifique-se de que "Usuarios" está com U maiúsculo para bater com o seu banco!
        val usuariosRef = db.collection("Usuarios")

        usuariosRef.get()
            .addOnSuccessListener { querySnapshot ->
                // O 'for' vai passar de documento em documento no banco de dados
                for (document in querySnapshot.documents) {
                    val nome = document.getString("nome")
                    println("Nome: $nome") // Imprime o nome no painel Logcat
                }
            }
            .addOnFailureListener { exception ->
                println("Erro ao buscar os nomes: ${exception.message}")
            }
    }
}