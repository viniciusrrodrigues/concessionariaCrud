package com.example.appcrudfirebase



import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ConcessionariaRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // --- USUÁRIO ---

    // Verifica se já tem alguém logado
    fun isUsuarioLogado(): Boolean = auth.currentUser != null

    // Função de Login
    fun login(email: String, senha: String, onSucesso: () -> Unit, onErro: (String) -> Unit) {
        auth.signInWithEmailAndPassword(email, senha)
            .addOnSuccessListener { onSucesso() }
            .addOnFailureListener { e -> onErro(e.message ?: "Erro desconhecido") }
    }

    // Função de Cadastro (Auth + Firestore Usuario)
    fun cadastro(email: String, senha: String, onSucesso: () -> Unit, onErro: (String) -> Unit) {
        auth.createUserWithEmailAndPassword(email, senha)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid
                if (uid != null) {
                    // Salva o email na coleção 'usuarios'
                    val userMap = hashMapOf("email" to email)
                    db.collection("usuarios").document(uid).set(userMap)
                        .addOnSuccessListener { onSucesso() }
                        .addOnFailureListener { onErro("Erro ao salvar dados: ${it.message}") }
                }
            }
            .addOnFailureListener { e -> onErro(e.message ?: "Erro no cadastro") }
    }

    fun logout() {
        auth.signOut()
    }

    // --- CARROS (CRUD) ---

    // Salvar Carro (CREATE)
    fun salvarCarro(carro: Carro, onSucesso: () -> Unit, onErro: (String) -> Unit) {
        val uid = auth.currentUser?.uid ?: return

        val dadosCarro = hashMapOf(
            "marca" to carro.marca,
            "modelo" to carro.modelo,
            "ano" to carro.ano,
            "preco" to carro.preco,
            "uid_cadastro" to uid
        )

        db.collection("carros").add(dadosCarro)
            .addOnSuccessListener { onSucesso() }
            .addOnFailureListener { e -> onErro(e.message ?: "Erro ao salvar") }
    }

    // Ler Carros (READ)
    fun lerCarros(onListaAtualizada: (List<Carro>) -> Unit) {
        // O addSnapshotListener atualiza a lista em tempo real!
        db.collection("carros")
            .addSnapshotListener { snapshots, e ->
                if (e != null || snapshots == null) return@addSnapshotListener

                val listaCarros = mutableListOf<Carro>()
                for (doc in snapshots) {
                    val carro = doc.toObject(Carro::class.java)
                    carro.id = doc.id // Salva o ID do documento
                    listaCarros.add(carro)
                }
                onListaAtualizada(listaCarros)
            }
    }

    // EDITAR (UPDATE)
    fun atualizarCarro(carro: Carro, onSucesso: () -> Unit, onErro: (String) -> Unit) {
        val dadosAtualizados = hashMapOf(
            "marca" to carro.marca,
            "modelo" to carro.modelo,
            "ano" to carro.ano,
            "preco" to carro.preco
            // Não atualizamos o uid_cadastro para manter a segurança de quem criou
        )

        db.collection("carros").document(carro.id)
            .update(dadosAtualizados as Map<String, Any>)
            .addOnSuccessListener { onSucesso() }
            .addOnFailureListener { e -> onErro(e.message ?: "Erro ao atualizar") }
    }

    // EXCLUIR (DELETE)
    fun excluirCarro(idCarro: String, onSucesso: () -> Unit, onErro: (String) -> Unit) {
        db.collection("carros").document(idCarro)
            .delete()
            .addOnSuccessListener { onSucesso() }
            .addOnFailureListener { e -> onErro(e.message ?: "Erro ao excluir") }
    }
}