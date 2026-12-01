package com.example.listaapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class AlumnoAdapter(
    private val lista: List<Alumno>,
    private val onItemClick: (Alumno) -> Unit
) : RecyclerView.Adapter<AlumnoAdapter.AlumnoViewHolder>() {

    // Guarda las referencias a las vistas de una fila
    class AlumnoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val imageView: ImageView = view.findViewById(R.id.imagen)
        private val tvId: TextView = view.findViewById(R.id.tvId)
        private val tvNombre: TextView = view.findViewById(R.id.tvNombre)
        private val tvMatricula: TextView = view.findViewById(R.id.tvMatricula)

        fun llenarView(alumno: Alumno) {
            val context = itemView.context
            tvId.text = context.getString(R.string.id_formato, alumno.id)
            tvNombre.text = alumno.nombre
            tvMatricula.text = context.getString(R.string.matricula_formato, alumno.matricula)

            // Glide descarga la imagen desde la URL; mientras carga (o si falla) se ve el ícono por defecto
            Glide.with(itemView)
                .load(alumno.url)
                .placeholder(R.drawable.ic_persona)
                .error(R.drawable.ic_persona)
                .circleCrop()
                .into(imageView)
        }
    }

    // Crea la vista de cada fila (se reutiliza al hacer scroll)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlumnoViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_alumno, parent, false)
        return AlumnoViewHolder(vista)
    }

    // Llena la fila con los datos de la posición indicada
    override fun onBindViewHolder(holder: AlumnoViewHolder, position: Int) {
        val alumno = lista[position]
        holder.llenarView(alumno)
        holder.itemView.setOnClickListener { onItemClick(alumno) }
    }

    override fun getItemCount(): Int = lista.size
}
