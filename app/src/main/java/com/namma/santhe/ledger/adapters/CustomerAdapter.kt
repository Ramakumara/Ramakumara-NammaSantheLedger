package com.namma.santhe.ledger.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.namma.santhe.ledger.data.local.entities.CustomerEntity
import com.namma.santhe.ledger.databinding.ItemCustomerBinding
import com.namma.santhe.ledger.utils.CurrencyUtils

class CustomerAdapter(
    private val onCustomerClick: (CustomerEntity) -> Unit,
    private val onWhatsAppClick: (CustomerEntity) -> Unit
) : ListAdapter<CustomerEntity, CustomerAdapter.CustomerViewHolder>(CustomerDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomerViewHolder {
        val binding = ItemCustomerBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CustomerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CustomerViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CustomerViewHolder(
        private val binding: ItemCustomerBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(customer: CustomerEntity) {
            binding.tvCustomerName.text = customer.name
            binding.tvCustomerPhone.text = customer.phone
            binding.tvTotalDue.text = CurrencyUtils.formatAmount(customer.totalDue)
            binding.tvInitial.text = customer.name.firstOrNull()?.uppercaseChar()?.toString() ?: "?"

            if (customer.totalDue > 0) {
                binding.tvDueStatus.text = "PENDING"
                binding.tvDueStatus.setBackgroundResource(com.namma.santhe.ledger.R.drawable.bg_badge_pending)
                binding.tvTotalDue.setTextColor(
                    binding.root.context.getColor(com.namma.santhe.ledger.R.color.credit_red)
                )
            } else {
                binding.tvDueStatus.text = "CLEAR"
                binding.tvDueStatus.setBackgroundResource(com.namma.santhe.ledger.R.drawable.bg_badge_clear)
                binding.tvTotalDue.setTextColor(
                    binding.root.context.getColor(com.namma.santhe.ledger.R.color.payment_green)
                )
            }

            if (customer.phone.isNotBlank()) {
                binding.btnWhatsApp.visibility = View.VISIBLE
                binding.btnWhatsApp.setOnClickListener { onWhatsAppClick(customer) }
            } else {
                binding.btnWhatsApp.visibility = View.INVISIBLE
            }

            binding.root.setOnClickListener { onCustomerClick(customer) }
        }
    }

    class CustomerDiffCallback : DiffUtil.ItemCallback<CustomerEntity>() {
        override fun areItemsTheSame(oldItem: CustomerEntity, newItem: CustomerEntity) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: CustomerEntity, newItem: CustomerEntity) =
            oldItem == newItem
    }
}
