# ForumHub API 🚀

O ForumHub é uma API REST desenvolvida em Java com Spring Boot para o gerenciamento de tópicos de um fórum. A plataforma permite a criação, listagem, atualização e exclusão de tópicos, garantindo a persistência em banco de dados relacional e segurança via autenticação JWT.

## 🛠️ Tecnologias Utilizadas

- **Java 17**: Linguagem base do projeto.
- **Spring Boot**: Framework principal para agilidade no desenvolvimento.
- **Spring Security**: Para controle de autenticação e autorização.
- **JSON Web Token (JWT)**: Para segurança stateless das requisições.
- **Spring Data JPA**: Abstração de persistência de dados.
- **MySQL**: Banco de dados relacional para persistência.
- **Flyway**: Gerenciamento de migrações do banco de dados.
- **Lombok**: Para redução de código boilerplate (getters, setters, construtores).
- **Bean Validation**: Para validação de dados de entrada.
- **Maven**: Gerenciador de dependências e build.

---

## 🏗️ Arquitetura e Diagrama

A API segue o padrão MVC (Model-View-Controller), focando em uma arquitetura limpa e desacoplada.

```mermaid
graph TD
    User((Usuário / Postman)) --> AuthController[AutenticacaoController]
    User --> TopicoController[TopicoController]
    
    subgraph Security
        Filter[SecurityFilter] --> TokenService[TokenService]
    end
    
    TopicoController --> TopicoRepo[(TopicoRepository)]
    TopicoRepo --> Database[(MySQL)]
    
    AuthController --> AuthManager[AuthenticationManager]
    AuthManager --> UserRepo[(UsuarioRepository)]
```

---

## 🔐 Segurança

O projeto utiliza um modelo de segurança **Stateless** via tokens JTW. 

1. **Login**: O usuário envia suas credenciais para o endpoint `/login`.
2. **Token**: Se as credenciais estiverem corretas, a API retorna um token JWT assinado.
3. **Autorização**: Para todos os outros endpoints (CRUD de tópicos), o usuário deve incluir o token no cabeçalho das requisições:
   - `Header: Authorization`
   - `Value: Bearer <seu_token_aqui>`

---

## 🧪 Como Testar no Postman

### 1. Autenticação (Login)
- **Método**: `POST`
- **URL**: `http://localhost:8080/login`
- **Body (JSON)**:
```json
{
    "email": "alex@email.com",
    "senha": "123456"
}
```
- *A resposta conterá o token no campo `token`.*

### 2. Criar Tópico
- **Método**: `POST`
- **URL**: `http://localhost:8080/topicos`
- **Auth**: `Bearer Token` (cole o token aqui)
- **Body (JSON)**:
```json
{
    "titulo": "Dúvida sobre Spring Boot",
    "mensagem": "Como funciona o tratamento de erros?",
    "nomeAutor": "alex@email.com",
    "nomeCurso": "Spring Boot 3"
}
```

### 3. Listar Tópicos
- **Método**: `GET`
- **URL**: `http://localhost:8080/topicos`
- **Auth**: `Bearer Token`

### 4. Atualizar Tópico
- **Método**: `PUT`
- **URL**: `http://localhost:8080/topicos/{id}`
- **Auth**: `Bearer Token`
- **Body (JSON)**:
```json
{
    "titulo": "Título atualizado",
    "mensagem": "Mensagem atualizada",
    "nomeCurso": "Spring Security"
}
```

---

## ⚙️ Configuração do Banco de Dados

Verifique o arquivo `src/main/resources/application.properties` para configurar suas credenciais do MySQL:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/forumhub
spring.datasource.username=root
spring.datasource.password=sua_senha
```

As tabelas são criadas automaticamente pelo **Flyway** assim que o projeto é iniciado.

---

## 🚀 Como Executar

1. Clone o repositório.
2. Certifique-se de ter o MySQL rodando e o banco `forumhub` criado.
3. Execute via Maven:
   ```bash
   ./mvnw spring-boot:run
   ```
