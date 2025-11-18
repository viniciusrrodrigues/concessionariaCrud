# 🚗 Concessionária Premium App

[![Kotlin](https://img.shields.io/badge/Kotlin-0095D5?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-4285F4?style=for-the-badge&logo=JetpackCompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Firebase](https://img.shields.io/badge/Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)](https://firebase.google.com/)

Este é um projeto **CRUD (Create, Read, Update, Delete)** full-stack, construído em **Kotlin** e **Jetpack Compose**, que simula um sistema de gerenciamento de estoque de veículos com persistência de dados em tempo real via **Google Firebase**.

---

## ✨ Recursos e Tecnologias

| Recurso | Tecnologia | Código Exemplo (Trecho) |
| :--- | :--- | :--- |
| **Interface** | Jetpack Compose | `@Composable fun TelaHome(...)` |
| **Autenticação** | Firebase Authentication | `auth.createUserWithEmailAndPassword(email, senha)` |
| **Banco de Dados** | Cloud Firestore | `db.collection("carros").add(carroData)` |
| **Leitura em Tempo Real** | Firestore Snapshots | `.addSnapshotListener { snapshots, e -> ... }` |

---

## ⚙️ Estrutura e Configuração

O projeto segue o **Padrão Repository** para isolar a lógica de negócios (Firebase) da camada de UI (Compose).

### 1. Estrutura de Dados (Cloud Firestore)

O sistema utiliza duas coleções vinculadas pelo **UID** (User ID) do Firebase Auth:

| Coleção | Tipo de dado | Observação |
| :--- | :--- | :--- |
| `usuarios` | `string` (email) | O ID do documento é o **UID** do usuário logado. |
| `carros` | `string` / `number` | Contém campos como `marca`, `modelo`, `ano` e o essencial **`uid_cadastro`**. |

### 2. Regras de Segurança (Firestore Rules)

Para permitir que a aplicação leia e grave dados, configure as regras do Firestore da seguinte forma no Console do Firebase:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Permite leitura e escrita para qualquer usuário logado
    match /{document=**} {
      allow read, write: if request.auth != null;
    }
  }
}
