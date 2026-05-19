package com.namma.santhe.ledger.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object WhatsAppUtils {

    fun sendReminder(
        context: Context,
        phone: String,
        customerName: String,
        dueAmount: Double
    ) {
        val message = buildMessage(customerName, dueAmount)
        val cleanPhone = phone.replace(Regex("[^0-9]"), "")
        val formattedPhone = if (cleanPhone.startsWith("91") && cleanPhone.length >= 12) {
            cleanPhone
        } else {
            "91$cleanPhone"
        }

        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(
                    "https://api.whatsapp.com/send?phone=$formattedPhone&text=${Uri.encode(message)}"
                )
                setPackage("com.whatsapp")
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            // WhatsApp not installed, open browser
            try {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse(
                        "https://api.whatsapp.com/send?phone=$formattedPhone&text=${Uri.encode(message)}"
                    )
                }
                context.startActivity(intent)
            } catch (ex: Exception) {
                Toast.makeText(context, "Could not open WhatsApp", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun sendSms(context: Context, phone: String, customerName: String, dueAmount: Double) {
        val message = buildMessage(customerName, dueAmount)
        try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("smsto:$phone")
                putExtra("sms_body", message)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open SMS app", Toast.LENGTH_SHORT).show()
        }
    }

    private fun buildMessage(customerName: String, dueAmount: Double): String {
        return "Namaskara $customerName ji,\n\n" +
                "Namma Santhe ledger prakaara, nimma baki ${CurrencyUtils.formatAmount(dueAmount)} agi. " +
                "(You have a pending due of ${CurrencyUtils.formatAmount(dueAmount)} at our Santhe.)\n\n" +
                "Avanagala pay maadiri. Please pay when convenient.\n\n" +
                "Dhanyavaada / Thank you! 🙏"
    }
}
