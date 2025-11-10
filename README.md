# 🚛 **API de Envios e Calculo de Fretes — Spring Boot 3.5 + JPA + JWT**

Uma API RESTful desenvolvida em **Spring Boot** com **JPA/Hibernate**, implementando o CRUD completo de **Envios** e **Fretes**, além do **consumo de apis externas para o desenvolvimento**.  
O projeto também conta com autenticação via **JWT** e documentação interativa via **Swagger UI**.

---

## 📁 Estrutura do Projeto

```
gft/
 ├── src/
 │   ├── main/
 │   │   ├── java/com/api_frete/gft/
 │   │   │   ├── config/
 │   │   │   ├── controller/
 │   │   │   ├── domain/
 │   │   │   │   ├── dto/
 │   │   │   │   │   ├── model/
 │   │   │   │   │   ├── request/
 │   │   │   │   │   ├── response/
 │   │   │   │   ├── model/
 │   │   │   │   ├── repository/
 │   │   │   │   ├── services/
 │   │   │   │   │   ├──client/
 │   │   │   ├── exceptions/
 │   │   │   └── GftApplication.java
 │   │   └── resources/
 │   │       └── application.properties
 └── pom.xml
```

---

## ⚙️ **Tecnologias Utilizadas**

- **Java 21**
- **Jackson-databind(Manipulação de JSON)**
- **H2 Database para testes**
- **Spring Boot 3.5.0**
- **Spring Data JPA**
- **Spring Security + JWT**
- **Lombok**
- **Open Feign**
- **Swagger (springdoc-openapi 2.6)**
- **MySQL**
- **Maven**
- **Jacoco(Cobertura de testes)**
- **RabbitMQ**

---

# 🚀 **Como rodar o projeto localmente**

## 1️⃣ Clonar o repositório
```bash
git clone https://git.gft.com/fpdv/envios-api.git
cd gft
```

---

## 2️⃣ Configurar o banco de dados

Edite o arquivo `src/main/resources/application.properties`:

```properties
#DB connection
spring.application.name=api-envios
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

#Chaves e URLs
auth.secret.key=${jwt_security_key}
melhor.envio.api.key=${melhor_envio_key}
melhor.envio.link= ${melhor_envio_url}
via.cep.link= ${viacep_url}

#RabbitMQ Service
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest

rabbitmq.queue.name=fila_calculo_frete
rabbitmq.exchange.name=envios_exchange
rabbitmq.routing.key=envios_routing_key

#JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

📝 O banco de dados `api-envios` será criado automaticamente na primeira execução.

---

## 🧭 3️⃣ Tutorial — configurando variáveis de ambiente pelo IntelliJ IDEA

💡 Você pode substituir esta seção por prints e setas explicando o processo de configuração.  
Aqui vai o **template para inserir suas imagens**:

### Passo 1 — Abrir as configurações de variáveis
![Abrir configurações de ambiente no IntelliJ](imagens/passo1.png)

![Abrir configurações de ambiente no IntelliJ](imagens/passo2.png)

### Passo 2 — Adicionar variáveis `DB_PASSWORD` e `JWTKey`
![Adicionar variáveis de ambiente](imagens/passo3.png)

### Passo 3 — Confirmar e executar o projeto
![Executar o projeto com variáveis configuradas](imagens/passo4.png)

## 🧭 3️⃣.1️⃣ Tutorial — criando sua chave de segurança na API do melhor envio.

### Passo 1 — Acesse o site abaixo
```link
https://melhorenvio.com.br/cadastre-se
```
![Melhor envio Cadastre-se](imagens/cadastro-melhor-envio.png)


### Passo 2 — Gerar chave de segurança para acesso a API
Para criar a chave de segurança você deve seguir o passo a passo nas imagens.
A chave tem a duração de uso de 1 ano:

![Gerar chave melhor envio](imagens/dashboard-melhor-envio.png)

### Após isso clique em gerar novo token:
![Botão gerar novo token](imagens/gerar-novo-token.png)

### Selecione shipping-calculate:
![Selecione shipping calculate](imagens/shipping-calculate.png)

### Copie o Token e guarde em um lugar bem seguro:
![Copiar token](imagens/token.png)

### Passo 3 — Guarde o token nas variaveis de ambiente como ensinado no topico 3.
Após a geração do token recomendo guardar o token em um lugar seguro, além de, para fins de funcionamento do código
guarde ele em uma variavel de ambiente e instancie essa váriavel dentro do applications.properties.
```properties
melhor.envio.api.key=${melhor_envio_key}
```

---

### 4️⃣ Rodar o projeto

#### Via terminal:
```bash
./mvnw spring-boot:run
```

#### Ou via IntelliJ / Eclipse:
Execute a classe principal:
```java
CrudJwtApplication.java
```

---

## 🔑 **Autenticação JWT**

### Primeiro cadastro manual:
`infra.security/SecurityConfig.java`

### 1 - Você encontrará uma linha assim
```json
.requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
```
### 2 - altere a linha conforme abaixo
```json
.requestMatchers(HttpMethod.POST, "/auth/**").permitAll()
```
### 3 - Após a mudança rode o codigo e registre o primeiro usuário no banco de dados.
```
http://localhost:8080/swagger-ui/index.html
```
![imagem do swagger no registro de usuário](imagens/register.png)

### 4 - Refaça as mudanças na linha
`infra.security/SecurityConfig.java`
```json
.requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
```
### Criar usuário:
`POST /auth/register`
```json
{
  "login": "username",
  "password": "123456",
  "role": [
    "ADMIN",
    "USER"
  ]
}
```

### Fazer login:
`POST /auth/login`
```json
{
  "login": "username",
  "password": "123456"
}
```

➡️ Retorna um token JWT a ser enviado nos headers das próximas requisições:

```
Authorization: Bearer SEU_TOKEN_AQUI
```

---

## 🧩 **Endpoints Principais**

### 🔹 Envio

| Método | Endpoint                                      | Descrição                                |
|--------|-----------------------------------------------|------------------------------------------|
| GET | `/envios`                                     | Lista todaos os envios cadastrados       |
| GET | `/envios/{id}`                                | Busca envios por id                      |
| POST | `/envios`                                     | Cadastra um novo envio                   |
| DELETE | `/envios/{id}`                                | Remove um envio cadastrado               |
| GET | `/palavras/por-etiqueta/{id}`                 | Lista palavras associadas a uma etiqueta |
| PUT | `/palavras/{palavraId}/etiqueta/{etiquetaId}` | Adiciona uma etiqueta à palavra          |

### 🔹 Calculo de Frete

| Método | Endpoint         | Descrição                                               |
|--------|------------------|---------------------------------------------------------|
| POST   | `/calculo-frete` | Calcula frete baseado no Cep de Origem e Cep de Destino |


### 🔹 Autenticação
| Método | Endpoint         | Descrição                                 |
|--------|------------------|-------------------------------------------|
| POST   | `/auth/register` | Registra novos usuários no banco de dados |
| POST   | `/auth/login`    | Autentica usuário com login e senha       |

---

### 🔹 Diversos

| Método  | Endpoint       | Descrição                                       |
|---------|----------------|-------------------------------------------------|
| OPTIONS | `/envios`      | Retorna metodos suportados dentro de envios     |
| HEAD    | `/envios/{id}` | Retorna 200 caso o ID de envio fornecido exista |

---
# ⚠️ Tratamento Global de Exceções

Este documento descreve o comportamento do **mecanismo global de tratamento de erros** implementado via `@RestControllerAdvice` na API.  
Todas as exceções são capturadas e transformadas em respostas JSON padronizadas do tipo `ErrorResponse`.

---

## 🧩 Estrutura Padrão da Resposta de Erro

Cada erro segue o mesmo formato JSON, garantindo consistência no frontend e nas integrações:

```json
{
  "timestamp": "2025-11-08T18:34:21.112",
  "status": 404,
  "error": "Recurso não encontrado",
  "message": "Não existe envio com este ID.",
  "path": "/api/envios/123"
}
```
# ⚠️ Tabela de Exceções Tratadas

| Exceção                          | Código HTTP           | Mensagem / Título                                     | Quando ocorre                                                                                      |
|----------------------------------|-----------------------|-------------------------------------------------------|----------------------------------------------------------------------------------------------------|
| **`ResourceNotFoundException`**  | `404 Not Found`       | **Recurso não encontrado**                            | Quando o ID informado não corresponde a nenhum registro existente no banco de dados.               |
| **`InvalidMetricsExceptions`**   | `406 Not Acceptable`  | **Formato inválido**                                  | Quando algum campo preenchido pelo usuário está incorreto, ausente ou fora do limite esperado.     |
| **`NullPointerException`**       | `400 Bad Request`     | **Objeto não pode ser nulo**                          | Quando o corpo da requisição (JSON) vem com valores nulos que deveriam estar preenchidos.          |
| **`ResourceAlreadyExistHandle`** | `409 Conflict`        | **Recurso já existe na base de dados**                | Quando se tenta cadastrar um registro que já está presente no banco (duplicidade).                 |
| **`UnauthorizedException`**      | `401 Unauthorized`    | **Acesso não autorizado (token ausente ou inválido)** | Quando o usuário não fornece o token JWT, o token está expirado ou é inválido.                     |
| **`AccessDeniedException`**      | `403 Forbidden`       | **Acesso negado (sem permissão)**                     | Quando o usuário está autenticado mas não possui cargo/perfil com permissão para acessar o recurso. |
## 📘 **Exemplo de Entidades**

### `Envio.java`
```java
@Entity
public class Envio {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String nomeRemetente;
    private String cepOrigem;
    private String cepDestino;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "frete_id")
    private Frete frete;

    public void setFrete(String id, double valorPac, int prazoPac, double valorSedex, int prazoSedex) {
    }
}
```

### `User.java`
```java
@Entity
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String login;

    private String password;

    @ElementCollection(fetch= FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    private List<Roles> role;


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return role.stream().map(role ->new SimpleGrantedAuthority("ROLE_"+role.name()))
                .toList();
    }
    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return login;
    }
    
}
```
## RabbitMQ 

Para acessar a dashboard do site do serviço de mensageria do RabbitMQ basta seguir o passo a passo:

### 1 - Digite na linha de comando de seu terminal
```bash
docker compose up -d
```
### 2 - Acesse a URL abaixo
```link
http://localhost:15672
```
Após isso será automaticamente redirecionado para o login do RabbitMQ.

### 3 - Credenciais padrão de entrada.
Como é um projeto de demonstração não há configuração ou qualquer alteração nos acessos do RabbitMQ portanto
basta acessar com as credenciais padrão do AMQP.
```
Usuário: guest
Senha: guest
```
### 4 - Teste o RabbitMQ.
Após a configuração correta do serviço teste ele fazendo o cadastro de um envio no endpoint "/envios".

![Imagem de usuário cadastrado no swagger.](imagens/testeRabbitMQ1.png)

Caso retornar 201 o envio foi cadastrado com sucesso e você pode verificar a mensagem enviada tanto no console do spring quanto no RabbitMQ broker.

![Dashboard do RabbitMQ na aba de Queues mensagem enviada.](imagens/testeRabbitMQ2.png)

---

## 📚 **Swagger UI**

Após rodar o projeto:
```
http://localhost:8080/swagger-ui/index.html
```

---

## 🧰 **Como contribuir**

1. Faça um **fork** do projeto
2. Crie uma nova branch:
   ```bash
   git checkout -b feature/minha-feature
   ```
3. Faça suas alterações e commit:
   ```bash
   git commit -m "feat: minha nova feature"
   ```
4. Envie:
   ```bash
   git push origin feature/minha-feature
   ```
5. Abra um **Pull Request** 🚀

---

## 👨‍💻 *Desenvolvedores*

**Felipe Pereira da Silva(FPDV)**

---

