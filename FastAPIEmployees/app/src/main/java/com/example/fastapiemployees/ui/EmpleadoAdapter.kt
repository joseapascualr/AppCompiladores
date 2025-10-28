package com.example.fastapiemployees.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fastapiemployees.R
import com.example.fastapiemployees.data.model.Empleado

class EmpleadoAdapter(
    private var items: List<Empleado>,
    private val onDelete: (Empleado) -> Unit,
    private val onEdit: (Empleado) -> Unit
) : RecyclerView.Adapter<EmpleadoAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvNombre: TextView = v.findViewById(R.id.tvNombre)
        val tvPuesto: TextView = v.findViewById(R.id.tvPuesto)
        val tvSalario: TextView = v.findViewById(R.id.tvSalario)
        val btnDelete: ImageButton = v.findViewById(R.id.btnDelete)
        val btnEdit: ImageButton = v.findViewById(R.id.btnEdit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_empleado, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.tvNombre.text = item.nombre
        holder.tvPuesto.text = item.puesto
        holder.tvSalario.text = "RD$ ${item.salario}"
        holder.btnDelete.setOnClickListener { _ -> onDelete(item) }
        holder.btnEdit.setOnClickListener { _ -> onEdit(item) }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<Empleado>) {
        items = newItems
        notifyDataSetChanged()
    }
}
