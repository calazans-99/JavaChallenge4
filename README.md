# 🚦 Smart Parking – Backend (Spring Boot + Thymeleaf)

> Aplicação web para gestão de **Motos**, **Sensores**, **Pátios**, **Status das Motos** e **Usuários** com autenticação, autorização por papéis e telas server-side com Thymeleaf.

---

## 🧾 Sumário
- [Destaques](#-destaques)
- [Arquitetura & Stack](#%EF%B8%8F-arquitetura--stack)
- [Rotas & Permissões](#%EF%B8%8F-rotas--permissões)
- [Usuários de teste (dev)](#-usuários-de-teste-dev)
- [Como rodar localmente (dev)](#-como-rodar-localmente-dev)
- [Perfis & Configuração](#%EF%B8%8F-perfis--configuração)
- [Migrações (Flyway)](#%EF%B8%8F-migrações-flyway)
- [Integração com OpenAI (Spring AI)](#-integração-com-openai-spring-ai)
- [Regras de Negócio (Fluxos)](#-regras-de-negócio-fluxos)
- [Padrões aplicados](#-padrões-aplicados)
- [Estrutura do projeto](#%EF%B8%8F-estrutura-do-projeto)
- [Troubleshooting](#-troubleshooting)
- [Produção (MySQL)](#-produção-mysql)
- [Autores](#-autores)

---

## ✨ Destaques

- **Java 17**, **Spring Boot 3**, **Spring MVC**, **Spring Data JPA**, **Thymeleaf**
- **Autenticação** (form login) e **autorização por perfis** (`ADMIN`, `OPERADOR`)
- **Migrações Flyway** (versionadas por banco)
- **Open-In-View desativado** e consultas com `@EntityGraph`
- **Integração nativa com OpenAI (Spring AI)** — Chat GPT-4o Mini embutido no painel administrativo
- Pronto para **H2 em dev** e **MySQL em produção**

---

## 🧱 Arquitetura & Stack

- **Camadas:** Controller → Service → Repository → JPA  
- **View:** Thymeleaf + fragmentos reutilizáveis  
- **Segurança:** Spring Security, `UserDetailsService`, authorities `ROLE_ADMIN`, `ROLE_OPERADOR`  
- **Banco:** H2 (dev) / MySQL (prod)  
- **Integração externa:** Spring AI → OpenAI GPT-4o Mini  

---

## 🗺️ Rotas & Permissões

| Recurso | Rotas base | Acesso |
|----------|-------------|--------|
| Login | `/login`, `/do-login` | Público |
| Home | `/index` | Autenticado |
| Usuários | `/usuarios/**` | ADMIN |
| Motos | `/motos/**` | ADMIN / OPERADOR |
| Sensores | `/sensores/**` | ADMIN / OPERADOR |
| Pátios | `/patios/**` | ADMIN / OPERADOR |
| Status Moto | `/status-moto/**` | ADMIN / OPERADOR |
| **Assistente OpenAI** | `/ai` | ADMIN / OPERADOR |

---

## 🔐 Usuários de teste (dev)

| Usuário | Senha | Perfil | Acesso |
|----------|--------|---------|--------|
| admin | admin | ADMIN | Total |
| oper | admin | OPERADOR | Limitado |

---

## 💻 Como rodar localmente (dev)

### A) H2 (modo rápido)
```bash
mvn spring-boot:run
# http://localhost:8081
# Console H2: /h2-console
```

### B) MySQL via Docker
```bash
docker compose up -d
mvn -Dspring-boot.run.profiles=mysql spring-boot:run
```

---

## ⚙️ Perfis & Configuração

### `application.properties` (H2 - Dev)

```properties
server.port=8081
spring.application.name=smart-parking
spring.datasource.url=jdbc:h2:mem:testdb;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.open-in-view=false
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.flyway.locations=classpath:db/migration/common,classpath:db/migration/h2
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

---

## 🧠 Integração com OpenAI (Spring AI)

### 🧩 Dependência
No `pom.xml`:
```xml
<dependency>
  <groupId>org.springframework.ai</groupId>
  <artifactId>spring-ai-openai-spring-boot-starter</artifactId>
  <version>1.0.3</version>
</dependency>
```

### ⚙️ Configuração
`application.properties` (ou `application-h2.properties`):

```properties
# Spring AI
spring.ai.openai.api-key=${OPENAI_API_KEY}
spring.ai.openai.chat.options.model=gpt-4o-mini
spring.ai.client.timeout=60000
```

> ⚠️ **Não coloque a chave diretamente no arquivo.**
> Crie uma variável de ambiente:

Windows:
```powershell
setx OPENAI_API_KEY "sk-proj-sua-chave-aqui"
```

Linux/Mac:
```bash
export OPENAI_API_KEY="sk-proj-sua-chave-aqui"
```

### 💬 Endpoint
- Página: `/ai`  
- Template: `templates/ai/ai.html`  
- Controller: `AiController.java`  
  - Usa `ChatClient` do Spring AI para conversar com o modelo GPT-4o-mini.

### ⚠️ Erros comuns
| Tipo | Causa | Solução |
|------|--------|----------|
| `401 Unauthorized` | Chave incorreta | Revise `OPENAI_API_KEY` |
| `429 insufficient_quota` | Sem saldo/crédito | Verifique `Billing` em [platform.openai.com](https://platform.openai.com/account/billing) |
| Timeout | Rede lenta ou proxy | Aumente `spring.ai.client.timeout` |

---

## ♻️ Migrações (Flyway)

- `db/migration/common` → scripts neutros  
- `db/migration/h2` → dev  
- `db/migration/mysql` → prod  

Flyway é aplicado automaticamente na inicialização.

---

## 📚 Regras de Negócio (Fluxos)

1. Ativar / Manutenção de moto  
2. Ocupar / Liberar sensor  
3. (Novo) Chat com GPT-4o-mini na aba **Assistente OpenAI**

---

## 🧩 Padrões aplicados
- OSIV desativado (`spring.jpa.open-in-view=false`)  
- `@EntityGraph` para evitar `LazyInitializationException`  
- CSRF habilitado em todos os forms  
- Boas práticas REST e MVC  

---

## 🗂️ Estrutura do projeto

```
src/
 ├─ main/java/br/com/fiap/universidade_fiap/
 │   ├─ controller/
 │   │   ├─ AiController.java        ← Chat GPT integrado
 │   │   ├─ MotoController.java
 │   │   └─ ...
 │   ├─ service/
 │   ├─ repository/
 │   ├─ model/
 │   └─ security/
 ├─ main/resources/
 │   ├─ templates/
 │   │   ├─ ai/ai.html               ← Tela do Assistente OpenAI
 │   │   ├─ index.html
 │   │   └─ fragmentos.html
 │   ├─ db/migration/
 │   └─ application.properties
 └─ test/
```

---

## 🧯 Troubleshooting

- **`insufficient_quota`** → Adicione saldo em *Billing*  
- **`401 Unauthorized`** → Verifique se a variável `OPENAI_API_KEY` está no ambiente certo  
- **Erro ao compilar** → Rode `mvn clean install` e reinicie o IntelliJ  
- **H2 Console não abre** → verifique `spring.h2.console.path=/h2-console`

---

## 📦 Produção (MySQL)

```bash
SPRING_PROFILES_ACTIVE=mysql
DB_URL=jdbc:mysql://<host>:3306/smart_parking
DB_USER=app
DB_PASS=app
```

---

## 👥 Autores

Marcus Vinicius de Souza Calazans — RM: 556620  
Lucas Abud Berbel — RM: 557957  

📅 Challenge 2025 – FIAP | 2TDS | 2º Semestre  
