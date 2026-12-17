package ru.bmz.zayavki.ui.list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ru.bmz.zayavki.R
import ru.bmz.zayavki.data.Request
import ru.bmz.zayavki.databinding.ItemRequestBinding
import ru.bmz.zayavki.util.Rules

class RequestAdapter(private val onClick: (Request) -> Unit) :
    ListAdapter<Request, RequestAdapter.VH>(Diff) {

    class VH(val b: ItemRequestBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemRequestBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val r = getItem(position)
        val ctx = holder.b.root.context
        holder.b.tvTitle.text = r.title
        holder.b.tvMeta.text = r.category + " · " + r.department
        holder.b.tvStatus.text = r.status
        holder.b.tvPriority.text = Rules.PRIORITIES[(r.priority - 1).coerceIn(0, 2)]
        holder.b.tvPriority.setTextColor(
            ContextCompat.getColor(
                ctx,
                when (r.priority) {
                    1 -> R.color.prio_low
                    2 -> R.color.prio_mid
                    else -> R.color.prio_high
                }
            )
        )
        holder.b.tvDate.text = Rules.formatDate(r.createdAt)
        holder.b.root.setOnClickListener { onClick(r) }
    }

    object Diff : DiffUtil.ItemCallback<Request>() {
        override fun areItemsTheSame(oldItem: Request, newItem: Request) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Request, newItem: Request) = oldItem == newItem
    }
}
