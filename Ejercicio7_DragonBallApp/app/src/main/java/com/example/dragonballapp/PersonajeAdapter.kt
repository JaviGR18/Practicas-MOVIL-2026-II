package com.example.dragonballapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.dragonballapp.model.Personaje

class PersonajeAdapter : RecyclerView.Adapter<PersonajeAdapter.PersonajeViewHolder>() {

    private var lista: List<Personaje> = emptyList()

    // Recibe la lista actualizada del ViewModel y avisa al RecyclerView qué elementos se agregaron
    fun actualizar(nuevaLista: List<Personaje>) {
        val inicio = lista.size
        lista = nuevaLista
        if (nuevaLista.size > inicio) {
            notifyItemRangeInserted(inicio, nuevaLista.size - inicio)
        } else {
            notifyDataSetChanged()
        }
    }

    class PersonajeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivPersonaje: ImageView = itemView.findViewById(R.id.ivPersonaje)
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        val tvRaza: TextView = itemView.findViewById(R.id.tvRaza)
        val tvKi: TextView = itemView.findViewById(R.id.tvKi)
        val tvAfiliacion: TextView = itemView.findViewById(R.id.tvAfiliacion)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PersonajeViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_personaje, parent, false)
        return PersonajeViewHolder(vista)
    }

    override fun onBindViewHolder(holder: PersonajeViewHolder, position: Int) {
        val p = lista[position]

        val context = holder.itemView.context
        val sinDato = context.getString(R.string.sin_dato)

        holder.tvNombre.text = p.name ?: sinDato
        holder.tvRaza.text = context.getString(R.string.raza_formato, p.race ?: sinDato)
        holder.tvKi.text = context.getString(R.string.ki_formato, p.ki ?: sinDato)
        holder.tvAfiliacion.text = context.getString(R.string.afiliacion_formato, p.affiliation ?: sinDato)

        // Algunos personajes podrían no traer imagen: se muestra un ícono por defecto
        val url = p.image
        if (url.isNullOrEmpty()) {
            holder.ivPersonaje.setImageResource(android.R.drawable.ic_menu_gallery)
        } else {
            // Glide descarga y muestra la imagen desde la URL
            Glide.with(holder.itemView.context)
                .load(url)
                .placeholder(android.R.drawable.ic_menu_gallery)   // mientras carga
                .error(android.R.drawable.ic_delete)               // si falla
                .fitCenter()
                .into(holder.ivPersonaje)
        }
    }

    override fun getItemCount(): Int = lista.size
}
