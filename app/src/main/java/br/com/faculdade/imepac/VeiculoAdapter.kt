package br.com.faculdade.imepac

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class VeiculoAdapter(
    private val listaCompleta: MutableList<Pair<String, Map<String, Any>>>,
    private val db: FirebaseFirestore,
    private val context: Context
) : RecyclerView.Adapter<VeiculoAdapter.VeiculoViewHolder>() {

    // Lista exibida após filtros
    private val listaExibida = mutableListOf<Pair<String, Map<String, Any>>>()
    private var filtroStatusAtual = "Todos"
    private var queryBuscaAtual   = ""

    init { listaExibida.addAll(listaCompleta) }

    inner class VeiculoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvIdentificacao: TextView  = itemView.findViewById(R.id.tv_identificacao)
        val tvMarcaModelo: TextView    = itemView.findViewById(R.id.tv_marca_modelo)
        val tvStatusBadge: TextView    = itemView.findViewById(R.id.tv_status_badge)
        val btnAlterarStatus: Button   = itemView.findViewById(R.id.btn_alterar_status)
        val btnFinalizar: Button       = itemView.findViewById(R.id.btn_finalizar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VeiculoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_veiculo, parent, false)
        return VeiculoViewHolder(view)
    }

    override fun onBindViewHolder(holder: VeiculoViewHolder, position: Int) {
        val (documentId, dados) = listaExibida[position]
        val identificacao = dados["identificacao"] as? String ?: "-"
        val marcaModelo   = dados["marca_modelo"]  as? String ?: "-"
        val status        = dados["status"]         as? String ?: "Disponível"

        holder.tvIdentificacao.text = identificacao
        holder.tvMarcaModelo.text   = marcaModelo
        holder.tvStatusBadge.text   = status

        // Badge de status
        val badgeDrawable = when (status) {
            "Em Uso"        -> ContextCompat.getDrawable(context, R.drawable.badge_em_uso)
            "Em Manutenção" -> ContextCompat.getDrawable(context, R.drawable.badge_manutencao)
            else            -> ContextCompat.getDrawable(context, R.drawable.badge_disponivel)
        }
        holder.tvStatusBadge.background = badgeDrawable

        // Botão Finalizar — só aparece quando não está Disponível
        holder.btnFinalizar.visibility =
            if (status == "Disponível") View.GONE else View.VISIBLE

        // Clique no item → DetalheVeiculo
        holder.itemView.setOnClickListener {
            val intent = Intent(context, DetalheVeiculo::class.java)
            intent.putExtra("documentId", documentId)
            context.startActivity(intent)
        }

        // Alterar Status → dialog
        holder.btnAlterarStatus.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                exibirDialogAlterarStatus(documentId, dados, status, pos)
            }
        }

        // Finalizar → confirmar e setar Disponível
        holder.btnFinalizar.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                AlertDialog.Builder(context)
                    .setTitle("Finalizar uso")
                    .setMessage("Confirma que '$identificacao' foi devolvido e está disponível?")
                    .setPositiveButton("Confirmar") { _, _ ->
                        atualizarStatusFirestore(documentId, "Disponível", "", pos)
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
        }
    }

    override fun getItemCount(): Int = listaExibida.size

    // ─── Dialog de alteração de status ─────────────────────────────────────
    private fun exibirDialogAlterarStatus(
        documentId: String, dados: Map<String, Any>,
        statusAtual: String, posicao: Int
    ) {
        val opcoes = arrayOf("Disponível", "Em Uso", "Em Manutenção")
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_alterar_status, null)
        val spStatus   = dialogView.findViewById<Spinner>(R.id.sp_status_dialog)
        val etOperador = dialogView.findViewById<EditText>(R.id.et_operador_dialog)

        val adapterSp = ArrayAdapter(context, android.R.layout.simple_spinner_item, opcoes)
        adapterSp.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spStatus.adapter = adapterSp
        spStatus.setSelection(opcoes.indexOf(statusAtual).coerceAtLeast(0))

        val usuarioAtual = dados["usuario_atual"] as? String ?: ""
        etOperador.setText(usuarioAtual)

        spStatus.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                etOperador.visibility = if (opcoes[pos] == "Disponível") View.GONE else View.VISIBLE
            }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }

        AlertDialog.Builder(context)
            .setTitle("Alterar status: ${dados["identificacao"]}")
            .setView(dialogView)
            .setPositiveButton("Salvar") { _, _ ->
                val novoStatus  = spStatus.selectedItem.toString()
                val novoOperador = etOperador.text.toString().trim()

                if (novoStatus == "Em Uso" && novoOperador.isEmpty()) {
                    Toast.makeText(context, "Informe o operador para 'Em Uso'.", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                // Regra GLPI — AlertDialog informativo, NÃO executar update com status Manutenção direto
                if (novoStatus == "Em Manutenção") {
                    AlertDialog.Builder(context)
                        .setTitle("🔧 Equipamento em Manutenção")
                        .setMessage(
                            "Este equipamento possui um chamado aberto no GLPI do fornecedor.\n\n" +
                            "NÃO abra um novo chamado.\n\n" +
                            "Acesse o GLPI e atualize o ticket existente com as informações da manutenção."
                        )
                        .setPositiveButton("Entendido") { _, _ ->
                            atualizarStatusFirestore(documentId, novoStatus, novoOperador, posicao)
                        }
                        .setCancelable(false)
                        .show()
                } else {
                    val operadorFinal = if (novoStatus == "Disponível") "" else novoOperador
                    atualizarStatusFirestore(documentId, novoStatus, operadorFinal, posicao)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    // ─── Update Firestore ────────────────────────────────────────────────────
    private fun atualizarStatusFirestore(
        documentId: String, novoStatus: String, novoOperador: String, posicao: Int
    ) {
        db.collection("Veiculos").document(documentId)
            .update(mapOf("status" to novoStatus, "usuario_atual" to novoOperador))
            .addOnSuccessListener {
                // Atualiza o mapa local na listaCompleta
                val idxCompleto = listaCompleta.indexOfFirst { it.first == documentId }
                if (idxCompleto >= 0) {
                    val dadosAtualizados = listaCompleta[idxCompleto].second.toMutableMap()
                    dadosAtualizados["status"]        = novoStatus
                    dadosAtualizados["usuario_atual"] = novoOperador
                    listaCompleta[idxCompleto] = Pair(documentId, dadosAtualizados)
                }
                // Re-aplica filtro e notifica adapter
                aplicarFiltro(filtroStatusAtual, queryBuscaAtual)
                Toast.makeText(context, "Status atualizado!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Erro: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    // ─── Filtro local (status + texto) ──────────────────────────────────────
    fun aplicarFiltro(filtroStatus: String, query: String) {
        filtroStatusAtual = filtroStatus
        queryBuscaAtual   = query
        listaExibida.clear()
        val q = query.lowercase()
        listaCompleta.filter { (_, dados) ->
            val status        = dados["status"] as? String ?: ""
            val identificacao = dados["identificacao"] as? String ?: ""
            val marcaModelo   = dados["marca_modelo"]  as? String ?: ""
            val operador      = dados["usuario_atual"] as? String ?: ""
            val medicao       = dados["medicao_inicial"] as? String
                ?: dados["horimetro_inicial"] as? String ?: ""

            val passaStatus = filtroStatus == "Todos" || status == filtroStatus
            val passaBusca  = q.isEmpty() ||
                identificacao.lowercase().contains(q) ||
                marcaModelo.lowercase().contains(q)   ||
                operador.lowercase().contains(q)      ||
                medicao.lowercase().contains(q)
            passaStatus && passaBusca
        }.also { listaExibida.addAll(it) }
        notifyDataSetChanged()
    }

    // ─── Adicionar itens vindos da paginação ─────────────────────────────────
    fun adicionarItens(novosItens: List<Pair<String, Map<String, Any>>>) {
        listaCompleta.addAll(novosItens)
        aplicarFiltro(filtroStatusAtual, queryBuscaAtual)
    }
}
