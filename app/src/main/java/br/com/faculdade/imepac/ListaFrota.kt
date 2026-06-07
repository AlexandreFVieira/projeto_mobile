package br.com.faculdade.imepac

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore

class ListaFrota : AppCompatActivity() {

    private lateinit var rvVeiculos: RecyclerView
    private lateinit var progressbarLista: ProgressBar
    private lateinit var tvListaVazia: TextView
    private lateinit var searchView: SearchView
    private lateinit var chipTodos: Button
    private lateinit var chipDisponivel: Button
    private lateinit var chipEmUso: Button
    private lateinit var chipManutencao: Button
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: VeiculoAdapter

    private val listaVeiculos = mutableListOf<Pair<String, Map<String, Any>>>()
    private var lastDocument: DocumentSnapshot? = null
    private var isLoading = false
    private var todasPaginasCarregadas = false
    private var filtroStatusAtual = "Todos"
    private var queryBuscaAtual   = ""

    companion object { private const val PAGE_SIZE = 10L }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista_frota)
        supportActionBar?.hide()
        db = FirebaseFirestore.getInstance()
        IniciarComponentes()
        configurarAdapter()
        configurarBusca()
        configurarFiltros()
        configurarPaginacao()
        carregarPagina()
    }

    private fun IniciarComponentes() {
        rvVeiculos      = findViewById(R.id.rv_veiculos)
        progressbarLista = findViewById(R.id.progressbar_lista)
        tvListaVazia    = findViewById(R.id.tv_lista_vazia)
        searchView      = findViewById(R.id.search_view_frota)
        chipTodos       = findViewById(R.id.chip_todos)
        chipDisponivel  = findViewById(R.id.chip_disponivel)
        chipEmUso       = findViewById(R.id.chip_em_uso)
        chipManutencao  = findViewById(R.id.chip_manutencao)
    }

    private fun configurarAdapter() {
        val layoutManager = LinearLayoutManager(this)
        rvVeiculos.layoutManager = layoutManager
        adapter = VeiculoAdapter(listaVeiculos, db, this)
        rvVeiculos.adapter = adapter
    }

    private fun configurarBusca() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(q: String?) = true.also { aplicarFiltros(q ?: "") }
            override fun onQueryTextChange(q: String?) = true.also { aplicarFiltros(q ?: "") }
        })
    }

    private fun configurarFiltros() {
        fun atualizarChips(selecionado: Button) {
            listOf(chipTodos, chipDisponivel, chipEmUso, chipManutencao).forEach {
                it.setBackgroundResource(R.drawable.card_nav)
                it.setTextColor(getColor(R.color.agro_text_primary))
            }
            selecionado.setBackgroundColor(getColor(R.color.agro_green))
            selecionado.setTextColor(getColor(R.color.white))
        }

        chipTodos.setOnClickListener {
            filtroStatusAtual = "Todos"
            atualizarChips(chipTodos)
            aplicarFiltros(queryBuscaAtual)
        }
        chipDisponivel.setOnClickListener {
            filtroStatusAtual = "Disponível"
            atualizarChips(chipDisponivel)
            aplicarFiltros(queryBuscaAtual)
        }
        chipEmUso.setOnClickListener {
            filtroStatusAtual = "Em Uso"
            atualizarChips(chipEmUso)
            aplicarFiltros(queryBuscaAtual)
        }
        chipManutencao.setOnClickListener {
            filtroStatusAtual = "Em Manutenção"
            atualizarChips(chipManutencao)
            aplicarFiltros(queryBuscaAtual)
        }
    }

    private fun aplicarFiltros(query: String) {
        queryBuscaAtual = query
        adapter.aplicarFiltro(filtroStatusAtual, query)
        tvListaVazia.visibility =
            if (adapter.itemCount == 0) View.VISIBLE else View.GONE
    }

    private fun configurarPaginacao() {
        rvVeiculos.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0) return
                val lm = rv.layoutManager as LinearLayoutManager
                if (!isLoading && !todasPaginasCarregadas &&
                    lm.findLastVisibleItemPosition() >= lm.itemCount - 2) {
                    carregarPagina()
                }
            }
        })
    }

    private fun carregarPagina() {
        if (isLoading || todasPaginasCarregadas) return
        isLoading = true
        progressbarLista.visibility = View.VISIBLE

        var query = db.collection("Veiculos").limit(PAGE_SIZE)
        lastDocument?.let { query = query.startAfter(it!!) }

        query.get()
            .addOnSuccessListener { snapshot ->
                isLoading = false
                progressbarLista.visibility = View.GONE

                if (snapshot.isEmpty && listaVeiculos.isEmpty()) {
                    tvListaVazia.visibility = View.VISIBLE; return@addOnSuccessListener
                }
                if (snapshot.documents.isEmpty()) {
                    todasPaginasCarregadas = true; return@addOnSuccessListener
                }

                lastDocument = snapshot.documents.last()
                if (snapshot.documents.size < PAGE_SIZE) todasPaginasCarregadas = true

                val novos = snapshot.documents.map { doc ->
                    Pair(doc.id, doc.data ?: emptyMap<String, Any>())
                }
                adapter.adicionarItens(novos)
            }
            .addOnFailureListener {
                isLoading = false
                progressbarLista.visibility = View.GONE
            }
    }
}
