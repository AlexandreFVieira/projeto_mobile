package br.com.faculdade.imepac

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

/**
 * Adapter para a lista de veículos da frota.
 * Cada item exibe: identificação (título), marca/modelo (subtítulo) e badge colorido de status.
 *
 * @param veiculos  Lista de pares (documentId, Map de campos do Firestore)
 */
class VeiculoAdapter(
    private val veiculos: MutableList<Pair<String, Map<String, Any>>>
) : RecyclerView.Adapter<VeiculoAdapter.VeiculoViewHolder>() {

    inner class VeiculoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvIdentificacao: TextView = itemView.findViewById(R.id.tv_identificacao)
        val tvMarcaModelo: TextView = itemView.findViewById(R.id.tv_marca_modelo)
        val tvStatusBadge: TextView = itemView.findViewById(R.id.tv_status_badge)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VeiculoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_veiculo, parent, false)
        return VeiculoViewHolder(view)
    }

    override fun onBindViewHolder(holder: VeiculoViewHolder, position: Int) {
        val (documentId, dados) = veiculos[position]

        val identificacao = dados["identificacao"] as? String ?: "-"
        val marcaModelo = dados["marca_modelo"] as? String ?: "-"
        val status = dados["status"] as? String ?: "Disponível"

        holder.tvIdentificacao.text = identificacao
        holder.tvMarcaModelo.text = marcaModelo
        holder.tvStatusBadge.text = status

        // Badge colorido conforme status
        val context = holder.itemView.context
        val badgeDrawable = when (status) {
            "Em Uso" -> ContextCompat.getDrawable(context, R.drawable.badge_em_uso)
            "Em Manutenção" -> ContextCompat.getDrawable(context, R.drawable.badge_manutencao)
            else -> ContextCompat.getDrawable(context, R.drawable.badge_disponivel)
        }
        holder.tvStatusBadge.background = badgeDrawable

        // Ao clicar: navegar para DetalheVeiculo passando o documentId
        holder.itemView.setOnClickListener {
            val intent = Intent(context, DetalheVeiculo::class.java)
            intent.putExtra("documentId", documentId)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = veiculos.size

    /** Adiciona mais itens (paginação) sem limpar a lista existente */
    fun adicionarItens(novosItens: List<Pair<String, Map<String, Any>>>) {
        val inicio = veiculos.size
        veiculos.addAll(novosItens)
        notifyItemRangeInserted(inicio, novosItens.size)
    }
}
