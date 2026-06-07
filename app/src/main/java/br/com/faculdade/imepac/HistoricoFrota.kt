package br.com.faculdade.imepac

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class HistoricoFrota : AppCompatActivity() {

    private lateinit var rvHistorico: RecyclerView
    private lateinit var progressbarHistorico: ProgressBar
    private lateinit var tvHistoricoVazio: TextView
    private lateinit var searchViewHistorico: SearchView
    private lateinit var chipTodos: Button
    private lateinit var chipAtivos: Button
    private lateinit var chipInativos: Button
    private lateinit var chipExcluidos: Button
    private lateinit var db: FirebaseFirestore

    private val listaCompleta = mutableListOf<Map<String, Any?>>()
    private val listaExibida  = mutableListOf<Map<String, Any?>>()
    private lateinit var adapter: HistoricoAdapter

    private var filtroAtual  = "Todos"
    private var queryAtual   = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historico_frota)
        supportActionBar?.hide()
        db = FirebaseFirestore.getInstance()
        iniciarComponentes()
        configurarAdapter()
        configurarBusca()
        configurarFiltros()
        carregarHistorico()
    }

    private fun iniciarComponentes() {
        rvHistorico          = findViewById(R.id.rv_historico)
        progressbarHistorico = findViewById(R.id.progressbar_historico)
        tvHistoricoVazio     = findViewById(R.id.tv_historico_vazio)
        searchViewHistorico  = findViewById(R.id.search_view_historico)
        chipTodos            = findViewById(R.id.chip_hist_todos)
        chipAtivos           = findViewById(R.id.chip_hist_ativos)
        chipInativos         = findViewById(R.id.chip_hist_inativos)
        chipExcluidos        = findViewById(R.id.chip_hist_excluidos)
    }

    private fun configurarAdapter() {
        rvHistorico.layoutManager = LinearLayoutManager(this)
        adapter = HistoricoAdapter(listaExibida)
        rvHistorico.adapter = adapter
    }

    private fun configurarBusca() {
        searchViewHistorico.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(q: String?)  = true.also { aplicarFiltros(q ?: "") }
            override fun onQueryTextChange(q: String?)  = true.also { aplicarFiltros(q ?: "") }
        })
    }

    private fun configurarFiltros() {
        fun atualizarChips(selecionado: Button) {
            listOf(chipTodos, chipAtivos, chipInativos, chipExcluidos).forEach {
                it.setBackgroundResource(R.drawable.card_nav)
                it.setTextColor(getColor(R.color.agro_text_primary))
            }
            selecionado.setBackgroundColor(getColor(R.color.agro_green))
            selecionado.setTextColor(getColor(R.color.white))
        }

        chipTodos.setOnClickListener     { filtroAtual = "Todos";     atualizarChips(chipTodos);     aplicarFiltros(queryAtual) }
        chipAtivos.setOnClickListener    { filtroAtual = "Ativo";     atualizarChips(chipAtivos);    aplicarFiltros(queryAtual) }
        chipInativos.setOnClickListener  { filtroAtual = "Inativado"; atualizarChips(chipInativos);  aplicarFiltros(queryAtual) }
        chipExcluidos.setOnClickListener { filtroAtual = "Excluído";  atualizarChips(chipExcluidos); aplicarFiltros(queryAtual) }
    }

    private fun aplicarFiltros(query: String) {
        queryAtual = query
        listaExibida.clear()
        val q = query.lowercase()
        listaCompleta.filter { item ->
            val acao           = item["acao"] as? String ?: "Ativo"
            val identificacao  = item["identificacao"] as? String ?: ""
            val marcaModelo    = item["marca_modelo"]  as? String ?: ""

            val passaFiltro = filtroAtual == "Todos" || acao == filtroAtual
            val passaBusca  = q.isEmpty() ||
                identificacao.lowercase().contains(q) ||
                marcaModelo.lowercase().contains(q)   ||
                acao.lowercase().contains(q)
            passaFiltro && passaBusca
        }.also { listaExibida.addAll(it) }
        adapter.notifyDataSetChanged()
        tvHistoricoVazio.visibility = if (listaExibida.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun carregarHistorico() {
        progressbarHistorico.visibility = View.VISIBLE

        // Busca documentos do histórico (veículos inativados/excluídos)
        db.collection("HistoricoVeiculos")
            .get()
            .addOnSuccessListener { snapshotHistorico ->
                listaCompleta.clear()

                // Adiciona todos os veículos do histórico
                for (doc in snapshotHistorico.documents) {
                    val item = doc.data?.toMutableMap() ?: mutableMapOf()
                    listaCompleta.add(item)
                }

                // Também busca veículos ATIVOS da coleção Veiculos
                db.collection("Veiculos")
                    .get()
                    .addOnSuccessListener { snapshotVeiculos ->
                        val idsHistorico = snapshotHistorico.documents.map { it.id }.toSet()

                        for (doc in snapshotVeiculos.documents) {
                            // Só adiciona veículos que NÃO estão no histórico como inativos/excluídos
                            if (doc.id !in idsHistorico) {
                                val item = doc.data?.toMutableMap() ?: mutableMapOf()
                                item["acao"] = "Ativo"
                                listaCompleta.add(item)
                            }
                        }

                        // Ordena por dataCadastro (mais recentes primeiro)
                        listaCompleta.sortByDescending { item ->
                            (item["dataCadastro"] as? Timestamp)?.seconds ?: 0L
                        }

                        progressbarHistorico.visibility = View.GONE
                        aplicarFiltros(queryAtual)
                    }
                    .addOnFailureListener {
                        progressbarHistorico.visibility = View.GONE
                        aplicarFiltros(queryAtual)
                    }
            }
            .addOnFailureListener {
                progressbarHistorico.visibility = View.GONE
                tvHistoricoVazio.visibility = View.VISIBLE
            }
    }

    // ─── Adapter interno ─────────────────────────────────────────────────────
    inner class HistoricoAdapter(
        private val lista: List<Map<String, Any?>>
    ) : RecyclerView.Adapter<HistoricoAdapter.HistoricoViewHolder>() {

        private val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))

        inner class HistoricoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val tvIdentificacao : TextView  = itemView.findViewById(R.id.tv_hist_identificacao)
            val tvMarcaModelo   : TextView  = itemView.findViewById(R.id.tv_hist_marca_modelo)
            val tvBadgeAcao     : TextView  = itemView.findViewById(R.id.tv_hist_badge_acao)
            val tvDataCadastro  : TextView  = itemView.findViewById(R.id.tv_hist_data_cadastro)
            val llDataAcao      : View      = itemView.findViewById(R.id.ll_hist_data_acao)
            val tvLabelDataAcao : TextView  = itemView.findViewById(R.id.tv_hist_label_data_acao)
            val tvDataAcao      : TextView  = itemView.findViewById(R.id.tv_hist_data_acao)
            val tvComentario    : TextView  = itemView.findViewById(R.id.tv_hist_comentario)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoricoViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_historico_veiculo, parent, false)
            return HistoricoViewHolder(view)
        }

        override fun onBindViewHolder(holder: HistoricoViewHolder, position: Int) {
            val item          = lista[position]
            val identificacao = item["identificacao"] as? String ?: "-"
            val marcaModelo   = item["marca_modelo"]  as? String ?: "-"
            val acao          = item["acao"]          as? String ?: "Ativo"
            val comentario    = item["comentario"]    as? String ?: ""

            holder.tvIdentificacao.text = identificacao
            holder.tvMarcaModelo.text   = marcaModelo
            holder.tvBadgeAcao.text     = acao

            // Cor do badge
            val badgeColor = when (acao) {
                "Inativado" -> 0xFFE65100.toInt()  // laranja escuro
                "Excluído"  -> 0xFFB71C1C.toInt()  // vermelho escuro
                else        -> 0xFF388E3C.toInt()  // verde (Ativo)
            }
            holder.tvBadgeAcao.setBackgroundColor(badgeColor)

            // Data de cadastro
            val dataCadastro = item["dataCadastro"] as? Timestamp
            holder.tvDataCadastro.text = dataCadastro?.let { sdf.format(it.toDate()) } ?: "—"

            // Data da ação (inativação ou exclusão)
            val dataAcao = item["dataAcao"] as? Timestamp
            if (dataAcao != null && acao != "Ativo") {
                holder.llDataAcao.visibility = View.VISIBLE
                holder.tvLabelDataAcao.text = when (acao) {
                    "Inativado" -> "🗓 Inativado em"
                    "Excluído"  -> "🗓 Excluído em"
                    else        -> "🗓 Alterado em"
                }
                holder.tvDataAcao.text = sdf.format(dataAcao.toDate())
            } else {
                holder.llDataAcao.visibility = View.GONE
            }

            // Comentário
            if (comentario.isNotEmpty()) {
                holder.tvComentario.visibility = View.VISIBLE
                holder.tvComentario.text = "💬 $comentario"
            } else {
                holder.tvComentario.visibility = View.GONE
            }
        }

        override fun getItemCount(): Int = lista.size
    }
}
