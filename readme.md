# Upload de Arquivos — MinIO + Spring Boot + React

Projeto de estudo comparando dois fluxos de upload de arquivos usando MinIO como storage, Spring Boot no backend e React no frontend.

---

## Tecnologias

- **Frontend:** React + Axios
- **Backend:** Spring Boot (Java) + Spring Data JPA + Lombok
- **Storage:** MinIO (via Docker)
- **Banco de dados:** PostgreSQL

---

## Estrutura do Projeto

```
projeto/
├── backend/
│   └── src/main/java/com/minio/artifact/
│       ├── config/
│       │   └── MinioConfig.java
│       ├── controller/
│       │   ├── uploadController.java       # Fluxo 1
│       │   └── PresignedController.java    # Fluxo 2
│       ├── model/
│       │   └── Arquivo.java
│       ├── repository/
│       │   └── ArquivoRepository.java
│       └── service/
│           ├── StorageService.java         # Fluxo 1
│           └── PresignedService.java       # Fluxo 2
│   └── src/main/resources/
│       └── application.properties
│
├── frontend/
│   └── src/
│       ├── components/
│       │   ├── Opcao1.jsx                  # Fluxo 1
│       │   └── Opcao2.jsx                  # Fluxo 2
│       └── App.jsx
│
├── docker-compose.yml
└── minio-data/                             # Dados persistidos do MinIO
```

---

## Fluxos de Upload

### Fluxo 1 — Arquivo passa pelo backend (`/upload`)

```
React → Spring Boot → MinIO → PostgreSQL
```

1. Front envia o arquivo via `multipart/form-data`
2. Spring recebe, gera UUID, faz upload no MinIO
3. Monta a URL pública e salva no banco

### Fluxo 2 — Presigned URL (`/presigned`)

```
React → Spring Boot → gera URL → React → MinIO direto
React → Spring Boot → salva no banco
```

1. Front pede uma URL temporária ao Spring (`GET /presigned/url`)
2. Spring gera uma presigned URL com validade de 5 minutos
3. Front faz `PUT` direto no MinIO — arquivo não passa pelo Spring
4. Front confirma ao Spring para salvar no banco (`POST /presigned/confirmar`)

---

## Como Rodar

### Pré-requisitos

- Docker
- Java 17+
- Node.js 18+
- PostgreSQL rodando localmente

### 1. Subir o MinIO

```bash
docker compose up -d
```

Acesse o console em `http://localhost:9001` com `admin` / `admin123`.

### 2. Tornar o bucket público

```bash
docker exec -it minio mc alias set local http://localhost:9000 admin admin123
docker exec -it minio mc anonymous set public local/imagens
```

### 3. Criar o banco de dados

```sql
CREATE DATABASE minio;
```

### 4. Rodar o backend

```bash
cd backend
./mvnw spring-boot:run
```

### 5. Rodar o frontend

```bash
cd frontend
npm install
npm run dev
```

---

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/upload` | Fluxo 1 — upload via backend |
| `GET` | `/upload` | Lista todos os arquivos |
| `GET` | `/presigned/url` | Fluxo 2 — gera presigned URL |
| `POST` | `/presigned/confirmar` | Fluxo 2 — salva metadados no banco |

---

## Variáveis de Configuração

`application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/minio
spring.datasource.username=postgres
spring.datasource.password=postgres
minio.bucket=imagens
minio.endpoint=http://localhost:9000
```

---

## Observações

- O bucket `imagens` está configurado como **público** — necessário para leitura das imagens no browser
- Em produção, o endpoint `/presigned/url` deve ser protegido com autenticação (Spring Security + JWT)
- Com autenticação implementada, o bucket pode ser privado e as URLs de leitura também seriam geradas como presigned URLs com `Method.GET`
- Os arquivos do MinIO persistem em `./minio-data` mesmo após remover o container