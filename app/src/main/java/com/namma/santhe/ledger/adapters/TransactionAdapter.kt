package com.namma.santhe.ledger.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.namma.santhe.ledger.R
import com.namma.santhe.ledger.data.local.entities.TransactionEntity
import com.namma.santhe.ledger.databinding.ItemTransactionBinding
import com.namma.santhe.ledger.utils.CurrencyUtils
import com.namma.santhe.ledger.utils.DateUtils

class TransactionAdapter(
    private val onItemClick: (TransactionEntity) -> Unit = {}
) : ListAdapter<TransactionEntity, TransactionAdapter.TransactionViewHolder>(TransactionDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TransactionViewHolder(
        private val binding: ItemTransactionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(transaction: TransactionEntity) {
            val isCredit = transaction.type == "CREDIT"
            val ctx = binding.root.context

            binding.tvAmount.text = CurrencyUtils.formatAmount(transaction.amount)
            binding.tvType.text = if (isCredit) "Credit (Udari)" else "Payment Received"
            binding.tvNote.text = transaction.note.ifEmpty { "—" }
            binding.tvDate.text = DateUtils.formatDateTime(transaction.createdAt)

            if (isCredit) {
                binding.tvAmount.setTextColor(ctx.getColor(R.color.credit_red))
                binding.tvType.setTextColor(ctx.getColor(R.color.credit_red))
                binding.ivTypeIcon.setImageResource(R.drawable.ic_arrow_down)
                binding.cardTransaction.setCardBackgroundColor(ctx.getColor(R.color.bg_credit_light))
            } else {
                binding.tvAmount.setTextColor(ctx.getColor(R.color.payment_green))
                binding.tvType.setTextColor(ctx.getColor(R.color.payment_green))
                binding.ivTypeIcon.setImageResource(R.drawable.ic_arrow_up)
                binding.cardTransaction.setCardBackgroundColor(ctx.getColor(R.color.bg_payment_light))
            }

            binding.root.setOnClickListener { onItemClick(transaction) }
        }
    }

    class TransactionDiffCallback : DiffUtil.ItemCallback<TransactionEntity>() {
        override fun areItemsTheSame(oldItem: TransactionEntity, newItem: TransactionEntity) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: TransactionEntity, newItem: TransactionEntity) =
            oldItem == newItem
    }
}
