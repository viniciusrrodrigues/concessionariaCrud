package com.example.appcrudfirebase

import java.text.NumberFormat
import java.util.Locale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.appcrudfirebase.ui.theme.AppCrudFirebaseTheme


// Função para formatar dinheiro (Ex: 25000.0 -> R$ 25.000,00)
fun formatarPreco(valor: Double): String {
    return NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(valor)
}

// Enum para controlar qual tela está visível
enum class TelaAtual { LOGIN, CADASTRO, HOME }
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = ConcessionariaRepository()

        setContent {
            AppCrudFirebaseTheme {
                // Estado para controlar qual tela mostrar
                var telaAtual by remember { mutableStateOf(TelaAtual.LOGIN) }

                // Se já estiver logado, vai direto pra Home
                if (repository.isUsuarioLogado() && telaAtual == TelaAtual.LOGIN) {
                    telaAtual = TelaAtual.HOME
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(modifier = Modifier.padding(innerPadding)) {

                        when (telaAtual) {
                            TelaAtual.LOGIN -> TelaLogin(
                                onLoginSucesso = { telaAtual = TelaAtual.HOME },
                                onIrParaCadastro = { telaAtual = TelaAtual.CADASTRO },
                                repository = repository
                            )
                            TelaAtual.CADASTRO -> TelaCadastro(
                                onCadastroSucesso = { telaAtual = TelaAtual.HOME },
                                onVoltar = { telaAtual = TelaAtual.LOGIN },
                                repository = repository
                            )
                            TelaAtual.HOME -> TelaHome(
                                onLogout = {
                                    repository.logout()
                                    telaAtual = TelaAtual.LOGIN
                                },
                                repository = repository
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- TELA 1: LOGIN ---
@Composable
fun TelaLogin(onLoginSucesso: () -> Unit, onIrParaCadastro: () -> Unit, repository: ConcessionariaRepository) {
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Login Concessionária", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
        OutlinedTextField(value = senha, onValueChange = { senha = it }, label = { Text("Senha") }, visualTransformation = PasswordVisualTransformation())

        if (erro.isNotEmpty()) Text(erro, color = MaterialTheme.colorScheme.error)

        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            repository.login(email, senha, onLoginSucesso) { erro = it }
        }) { Text("Entrar") }

        TextButton(onClick = onIrParaCadastro) { Text("Não tem conta? Cadastre-se") }
    }
}

// --- TELA 2: CADASTRO ---
@Composable
fun TelaCadastro(onCadastroSucesso: () -> Unit, onVoltar: () -> Unit, repository: ConcessionariaRepository) {
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Novo Usuário", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
        OutlinedTextField(value = senha, onValueChange = { senha = it }, label = { Text("Senha") }, visualTransformation = PasswordVisualTransformation())

        if (erro.isNotEmpty()) Text(erro, color = MaterialTheme.colorScheme.error)

        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            repository.cadastro(email, senha, onCadastroSucesso) { erro = it }
        }) { Text("Cadastrar e Entrar") }

        TextButton(onClick = onVoltar) { Text("Voltar") }
    }
}

// --- TELA 3: HOME (Lista de Carros + Adicionar) ---
@Composable
fun TelaHome(onLogout: () -> Unit, repository: ConcessionariaRepository) {
    // Estados do Formulário de Criação
    var marca by remember { mutableStateOf("") }
    var modelo by remember { mutableStateOf("") }
    var ano by remember { mutableStateOf("") }
    var preco by remember { mutableStateOf("") }

    // Estado da Lista
    var listaCarros by remember { mutableStateOf<List<Carro>>(emptyList()) }

    // Estado para controlar a Edição (Qual carro está sendo editado?)
    var carroParaEditar by remember { mutableStateOf<Carro?>(null) }

    // Carregar carros ao iniciar
    LaunchedEffect(Unit) {
        repository.lerCarros { lista -> listaCarros = lista }
    }

    // --- JANELA DE EDIÇÃO (DIALOG) ---
    if (carroParaEditar != null) {
        val carro = carroParaEditar!!
        // Variáveis temporárias para edição
        var editMarca by remember { mutableStateOf(carro.marca) }
        var editModelo by remember { mutableStateOf(carro.modelo) }
        var editAno by remember { mutableStateOf(carro.ano.toString()) }
        var editPreco by remember { mutableStateOf(carro.preco.toString()) }

        AlertDialog(
            onDismissRequest = { carroParaEditar = null },
            title = { Text("Editar Carro") },
            text = {
                Column {
                    OutlinedTextField(value = editMarca, onValueChange = { editMarca = it }, label = { Text("Marca") })
                    OutlinedTextField(value = editModelo, onValueChange = { editModelo = it }, label = { Text("Modelo") })
                    OutlinedTextField(
                        value = editAno,
                        onValueChange = { if (it.all { c -> c.isDigit() }) editAno = it },
                        label = { Text("Ano") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = editPreco,
                        onValueChange = { editPreco = it },
                        label = { Text("Preço") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val carroAtualizado = carro.copy(
                        marca = editMarca,
                        modelo = editModelo,
                        ano = editAno.toIntOrNull() ?: 0,
                        preco = editPreco.toDoubleOrNull() ?: 0.0
                    )
                    repository.atualizarCarro(carroAtualizado,
                        onSucesso = { carroParaEditar = null }, // Fecha o dialog
                        onErro = { /* Tratar erro */ }
                    )
                }) { Text("Salvar") }
            },
            dismissButton = {
                TextButton(onClick = { carroParaEditar = null }) { Text("Cancelar") }
            }
        )
    }

    // --- TELA PRINCIPAL ---
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("Concessionária", style = MaterialTheme.typography.headlineSmall)
            TextButton(onClick = onLogout) { Text("Sair") }
        }

        // Formulário de Adicionar (Fica no topo)
        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(modifier = Modifier.padding(8.dp)) {
                Text("Adicionar Novo", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 4.dp))
                Row {
                    OutlinedTextField(value = marca, onValueChange = { marca = it }, label = { Text("Marca") }, modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(4.dp))
                    OutlinedTextField(value = modelo, onValueChange = { modelo = it }, label = { Text("Modelo") }, modifier = Modifier.weight(1f))
                }
                Row {
                    OutlinedTextField(value = ano, onValueChange = { if (it.all { c -> c.isDigit() }) ano = it }, label = { Text("Ano") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Spacer(modifier = Modifier.width(4.dp))
                    OutlinedTextField(value = preco, onValueChange = { preco = it }, label = { Text("Preço") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val novoCarro = Carro(marca = marca, modelo = modelo, ano = ano.toIntOrNull() ?: 0, preco = preco.toDoubleOrNull() ?: 0.0)
                        repository.salvarCarro(novoCarro, onSucesso = { marca = ""; modelo = ""; ano = ""; preco = "" }, onErro = {})
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Adicionar Carro") }
            }
        }

        // Lista de Carros
        LazyColumn {
            items(listaCarros) { carro ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Dados do Carro
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "${carro.marca} ${carro.modelo}", style = MaterialTheme.typography.titleMedium)
                            Text(text = "${carro.ano} - R$ ${carro.preco}", style = MaterialTheme.typography.bodyMedium)
                        }

                        // Botões de Ação (Editar e Excluir)
                        Row {
                            // Botão Editar
                            IconButton(onClick = { carroParaEditar = carro }) {
                                Icon(imageVector = Icons.Default.Edit, contentDescription = "Editar", tint = MaterialTheme.colorScheme.primary)
                            }
                            // Botão Excluir
                            IconButton(onClick = {
                                repository.excluirCarro(carro.id, onSucesso = {}, onErro = {})
                            }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Excluir", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}
