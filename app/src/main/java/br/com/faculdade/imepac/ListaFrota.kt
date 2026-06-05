package br.com.faculdade.imepac

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore

class ListaFrota : AppCompatActivity() {

    private lateinit var rvVeiculos: RecyclerView
    private lateinit var progressbarLista: ProgressBar
    private lateinit var tvListaVazia: TextView
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: VeiculoAdapter

    private val listaVeiculos = mutableListOf<Pair<String, Map<String, Any>>>()
    private var lastDocument: DocumentSnapshot? = null
    private var isLoading = false
    private var todasPaginasCarregadas = false

    companion object {
        private const val PAGE_SIZE = 10L
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista_frota)

        supportActionBar?.hide()

        db = FirebaseFirestore.getInstance()

        rvVeiculos = findViewById(R.id.rv_veiculos)
        progressbarLista = findViewById(R.id.progressbar_lista)
        tvListaVazia = findViewById(R.id.tv_lista_vazia)

        // Configurar RecyclerView
        val layoutManager = LinearLayoutManager(this)
        rvVeiculos.layoutManager = layoutManager

        adapter = VeiculoAdapter(listaVeiculos)
        rvVeiculos.adapter = adapter

        // Listener de paginação: detecta quando o usuário chegou ao fim da lista
        rvVeiculos.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (dy <= 0) return // Rolando para cima — ignorar

                val totalItemCount = layoutManager.itemCount
                val lastVisibleItem = layoutManager.findLastVisibleItemPosition()

                // Quando restam 2 itens para o fim, carrega a próxima página
                if (!isLoading && !todasPaginasCarregadas && lastVisibleItem >= totalItemCount - 2) {
                    carregarPagina()
                }
            }
        })

        // Carrega a primeira página
        carregarPagina()
    }

    /**
     * Busca uma página de até PAGE_SIZE documentos na coleção Veiculos.
     * Na primeira chamada, não usa cursor (lastDocument = null).
     * Nas chamadas seguintes, usa .startAfter(lastDocument) — Multi Read + Paginação.
     */
    private fun carregarPagina() {
        if (isLoading || todasPaginasCarregadas) return

        isLoading = true
        progressbarLista.visibility = View.VISIBLE

        var query = db.collection("Veiculos")
            .limit(PAGE_SIZE)

        // Se não for a primeira página, usa o cursor do último documento
        lastDocument?.let { cursor ->
            query = query.startAfter(cursor)
        }

        query.get()
            .addOnSuccessListener { querySnapshot ->
                progressbarLista.visibility = View.GONE
                isLoading = false

                if (querySnapshot.isEmpty && listaVeiculos.isEmpty()) {
                    // Nenhum veículo no banco
                    tvListaVazia.visibility = View.VISIBLE
                    return@addOnSuccessListener
                }

                if (querySnapshot.documents.isEmpty()) {
                    // Não há mais páginas
                    todasPaginasCarregadas = true
                    return@addOnSuccessListener
                }

                // Guarda o último documento como cursor para a próxima página
                lastDocument = querySnapshot.documents.last()

                // Se retornou menos que o limite, chegamos ao fim
                if (querySnapshot.documents.size < PAGE_SIZE) {
                    todasPaginasCarregadas = true
                }

                // Converte os documentos para pares (documentId, dados)
                val novosItens = querySnapshot.documents.map { doc ->
                    Pair(doc.id, doc.data ?: emptyMap())
                }

                adapter.adicionarItens(novosItens)
            }
            .addOnFailureListener { e ->
                progressbarLista.visibility = View.GONE
                isLoading = false
                println("Erro ao buscar veículos: ${e.message}")
            }
    }
}
