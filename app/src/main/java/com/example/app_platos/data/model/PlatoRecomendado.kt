package com.example.app_platos.data.model

import android.os.Parcel
import android.os.Parcelable
import com.google.gson.annotations.SerializedName

data class PlatoRecomendado(
    val id: String,
    val nombre: String,
    val descripcion: String,
    val preparacion: String,
    val precio: Double,
    val imagen: String?,
    val coincidencias: Int,

    @SerializedName("ingredientes_faltantes")
    val ingredientesFaltantes: List<String>
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readDouble(),
        parcel.readString(),
        parcel.readInt(),
        parcel.createStringArrayList() ?: emptyList()
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(id)
        parcel.writeString(nombre)
        parcel.writeString(descripcion)
        parcel.writeString(preparacion)
        parcel.writeDouble(precio)
        parcel.writeString(imagen)
        parcel.writeInt(coincidencias)
        parcel.writeStringList(ingredientesFaltantes)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<PlatoRecomendado> {
        override fun createFromParcel(parcel: Parcel) = PlatoRecomendado(parcel)
        override fun newArray(size: Int) = arrayOfNulls<PlatoRecomendado>(size)
    }
}
