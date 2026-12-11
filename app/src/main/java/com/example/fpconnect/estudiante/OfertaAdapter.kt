package com.example.fpconnect.estudiante

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fpconnect.R

class OfertaAdapter(
    private val ofertas: List<OfertaEstudiante>,
    private val alInscribirse: (Long) -> Unit
) : RecyclerView.Adapter<OfertaAdapter.OfertaViewHolder>() {

    class OfertaViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val nombreEmpresa: TextView =
            itemView.findViewById(R.id.nombreEmpresa)

        val nombrePuesto: TextView =
            itemView.findViewById(R.id.nombrePuesto)

        val descripcionPuesto: TextView =
            itemView.findViewById(R.id.descripcionPuesto)

        val btnInscribirse: Button =
            itemView.findViewById(R.id.btnInscribirse)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): OfertaViewHolder {

        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.tarjeta_oferta, parent, false)

        return OfertaViewHolder(vista)
    }

    override fun onBindViewHolder(
        holder: OfertaViewHolder,
        position: Int
    ) {
        val oferta = ofertas[position]

        holder.nombreEmpresa.text = oferta.empresa
        holder.nombrePuesto.text = oferta.puesto
        holder.descripcionPuesto.text = oferta.descripcion

        holder.btnInscribirse.text =
            if (oferta.inscrita) "Inscrito"
            else if (oferta.enviando) "Enviando..."
            else "Inscribirse"

        holder.btnInscribirse.isEnabled =
            !oferta.inscrita && !oferta.enviando

        holder.btnInscribirse.setOnClickListener {
            alInscribirse(oferta.idOferta)
        }
    }

    override fun getItemCount(): Int {
        return ofertas.size
    }

    fun actualizarEstado(
        idOferta: Long,
        enviando: Boolean,
        inscrita: Boolean = false
    ) {
        val posicion = ofertas.indexOfFirst {
            it.idOferta == idOferta
        }

        if (posicion != -1) {
            ofertas[posicion].enviando = enviando
            ofertas[posicion].inscrita = inscrita
            notifyItemChanged(posicion)
        }
    }
}