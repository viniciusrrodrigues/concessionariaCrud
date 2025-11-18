package com.example.appcrudfirebase

// Esta classe representa o documento "Carro" no Firestore
data class Carro(
    var id: String = "", // ID do documento (gerado pelo Firestore)
    val marca: String = "",
    val modelo: String = "",
    val ano: Int = 0,
    val preco: Double = 0.0,
    val uid_cadastro: String = "" // Quem cadastrou
)