# 💧 Águas Ndimande — Sistema de Gestão de Água (Spring Boot)

Sistema de gestão de água migrado de PHP para **Java 17 + Spring Boot 3.2**.

---

## ✅ Funcionalidades

| Módulo | Descrição |
|---|---|
| 🔐 Autenticação | Login com Spring Security (sessão HTTP) · Roles ADMIN / OPERADOR |
| 👤 Utilizadores | Criar, editar, activar/desactivar, eliminar utilizadores (só ADMIN) |
| 👥 Clientes | Cadastrar, editar, pesquisar, activar/desactivar |
| 📈 Leituras | Registar leitura → factura gerada automaticamente |
| 🧾 Facturas | Número `{mês}/{sequencial}` · ex: `3/5` = Março, 5ª factura · imprimir / exportar PDF |
| 💳 Pagamentos | Distribuição automática pelas facturas mais antigas |
| 📊 Extrato | Resumo por período · estado de todos os clientes |
| ⏰ Scheduler | **Dia 1**: gerar facturas mensais · **Dia 11**: aplicar multa de 20% automaticamente |

---

## 🚀 Instalação

### Pré-requisitos
- Java 17+
- MySQL 8.0+
- Maven 3.8+

### 1. Criar a base de dados

```sql
-- No MySQL Workbench ou linha de comandos:
source src/main/resources/schema.sql
```

### 2. Configurar a ligação

Editar `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/aguas_ndimande?useSSL=false&serverTimezone=Africa/Maputo
spring.datasource.username=root
spring.datasource.password=SUA_SENHA_AQUI
```

### 3. Compilar e executar

```bash
mvn clean package -DskipTests
java -jar target/aguas-ndimande-1.0.0.jar
```

Ou directamente com Maven:

```bash
mvn spring-boot:run
```

### 4. Aceder ao sistema

Abrir no browser: **http://localhost:8080**

**Utilizador inicial criado automaticamente:**
| Campo | Valor |
|---|---|
| Utilizador | `admin` |
| Senha | `admin123` |

> ⚠️ **Altere a senha após o primeiro login** em Utilizadores → Editar.

---

## 📋 Numeração de Facturas

O número da factura segue o formato **`{mês}/{sequencial}`**:

| Exemplo | Significado |
|---|---|
| `1/1` | Janeiro, 1ª factura do mês |
| `1/25` | Janeiro, 25ª factura do mês |
| `3/5` | Março, 5ª factura |
| `12/10` | Dezembro, 10ª factura |

Isto aplica-se igualmente a todos os clientes até ao mês 12.

---

## ⏰ Tarefas Automáticas (Scheduler)

```
Dia  1 de cada mês — 01:00h → Gerar facturas para TODOS os clientes activos
Dia 11 de cada mês — 08:00h → Aplicar multa de 20% nas facturas em atraso
```

A multa incide sobre o valor base (consumo + dívida anterior), **não** sobre a multa anterior.

---

## 💰 Tabela de Tarifas

| Consumo | Valor |
|---|---|
| 0 – 6 m³ | 300 MT (mínimo mensal) |
| Cada m³ acima de 6 | + 50 MT |

**Exemplo:** 10 m³ → 300 + (10 - 6) × 50 = **500 MT**

---

## 🗂️ Estrutura do Projecto

```
aguas-ndimande/
├── src/main/java/mz/co/ndimande/
│   ├── config/          ← SecurityConfig, DataInitializer
│   ├── controller/      ← Auth, Dashboard, Clientes, Leituras, Facturas, Pagamentos, Extrato, Usuarios
│   ├── entity/          ← Usuario, Cliente, Leitura, Factura, Pagamento
│   ├── repository/      ← JPA Repositories
│   ├── scheduler/       ← FacturaScheduler (dia 1 e dia 11)
│   └── service/         ← Toda a lógica de negócio
└── src/main/resources/
    ├── templates/       ← Thymeleaf (login, dashboard, clientes, leituras, facturas, pagamentos, extrato, usuarios)
    ├── schema.sql        ← Schema MySQL
    └── application.properties
```

---

## 🛡️ Segurança

- Senhas encriptadas com **BCrypt**
- Protecção **CSRF** activa em todos os formulários
- Acesso a `/usuarios/**` restrito a `ROLE_ADMIN`
- Sessão invalidada no logout

---

© 2025 Águas Ndimande — Maputo, Moçambique
