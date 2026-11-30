# Reading Tracker (Delivery 2: Full stack)

Trabalho semestral da disciplina Full Stack Web Development (UNIFAL-MG).
Uma aplicação web que substitui um registro de leituras em Word por dados estruturados: autores, livros e leituras (incluindo a lista de desejos), com entrada de dados padronizada e validação.

O Delivery 2 adiciona uma **API REST em Spring Boot** com um **banco H2 salvo em arquivo**. O frontend do Delivery 1 (HTML, CSS e JavaScript puros) é servido pelo Spring Boot e agora lê e grava todos os dados pela API. Nenhum dado da aplicação fica no `localStorage`.

O Delivery 1 (só frontend) está marcado com a tag `delivery-1`.

**Vídeo:** [demonstração e explicação do código (Google Drive)](https://drive.google.com/drive/folders/1hO7J8IeGFdo4YnOPRJ8AOH90JosJXNds?usp=sharing)

## Equipe

| Nome | Matrícula |
| --- | --- |
| Julia Alves Rocha | 2025.1.08.015 |

## Como executar

Requisito: **Java 21 ou mais recente** (desenvolvido e testado com Java 21). Não é preciso instalar mais nada. O Maven Wrapper baixa o Maven e as dependências na primeira execução.

1. Clone o repositório.
   ```bash
   git clone https://github.com/JULIA-ALVESROCHA/reading-tracker.git
   cd reading-tracker
   ```
2. Inicie a aplicação com um único comando.
   ```bash
   ./mvnw spring-boot:run        # macOS / Linux
   mvnw.cmd spring-boot:run      # Windows
   ```
3. Abra http://localhost:8080.

Na primeira execução o banco está vazio, então o arquivo `src/main/resources/seed.json` é carregado nele. As execuções seguintes mantêm suas alterações e nunca carregam o seed de novo.

- **Reset data** (botão no cabeçalho) apaga todos os dados e carrega o seed novamente. Depois do reset, os registros voltam com IDs novos e maiores. Isso é esperado, porque o banco nunca reaproveita IDs.
- **Para recomeçar com IDs a partir de 1:** pare a aplicação, apague a pasta `data/` e inicie de novo.
- **Console do H2 (opcional):** http://localhost:8080/h2-console, JDBC URL `jdbc:h2:file:./data/readingtracker`, usuário `sa`, senha vazia.

Testado no Chrome (desktop e tela de celular com 390 px).

## Arquitetura

```
Navegador (static/*.html + js)  --fetch /api/...-->  Controllers  -->  Services  -->  Repositories  -->  H2 (./data)
                                                      (só HTTP)        (regras)       (Spring Data JPA)
```

| Camada | Pacote | Responsabilidade |
| --- | --- | --- |
| Controllers | `controller` | Ligam métodos e rotas HTTP às chamadas dos services e definem os códigos de status (200, 201, 204). Não têm regras de negócio. |
| Services | `service` | Todas as regras da Seção 4, o fluxo de status, nomes únicos, a checagem de autor vinculado e a exclusão em cascata. Convertem entidades em DTOs dentro de uma transação. |
| Repositories | `repository` | Um `JpaRepository` por entidade. O Spring Data gera o SQL. |
| Entidades | `model` | `Country`, `Theme`, `Author`, `Book`, `Reading` (`@Entity`). Livro e autor, e livro e tema, são relações muitos para muitos. |
| DTOs e mapper | `dto`, `mapper` | Os corpos de requisição e resposta usam o formato do `seed.json` (`authorIds`, `themeIds`, `bookId`, `countryId`). As entidades nunca são enviadas diretamente. |
| Erros | `exception` | O `GlobalExceptionHandler` (`@RestControllerAdvice`) transforma as exceções no formato de erro da Seção 7. |
| Seed | `seed` | O `SeedRunner` (`CommandLineRunner`) carrega o seed só quando o banco está vazio. O `SeedService` é reaproveitado pelo `POST /api/reset`. |

### Persistência

- `spring.datasource.url=jdbc:h2:file:./data/readingtracker` guarda o banco em arquivo, então os dados sobrevivem a um reinício.
- `spring.jpa.hibernate.ddl-auto=update` cria as tabelas a partir das entidades.
- A pasta `data/` está no `.gitignore`.
- O seed é lido com o Jackson 3 (`tools.jackson.databind`). Os IDs do seed não são copiados: o banco gera os IDs, e um `Map` de cada ID do seed para a entidade salva liga livros a autores e temas, e leituras a livros. Ordem de inserção: países, temas, autores, livros e leituras.

### Integração com o frontend

Só o `js/store.js` mudou. Cada função chama a API com `fetch` e URLs relativas (`/api/books`) e lança um `ApiError` com o corpo de erro do servidor. Os formulários já mostram cada mensagem de `errors[]` ao lado do campo, como no Delivery 1.

## Estrutura do projeto

```
reading-tracker/
├── pom.xml, mvnw, mvnw.cmd, .mvn/        Maven Wrapper (um comando para executar)
└── src/main/
    ├── java/br/edu/unifal/readingtracker/
    │   ├── ReadingTrackerApplication.java
    │   ├── controller/   AuthorController, BookController, ReadingController,
    │   │                 ThemeController, CountryController, ResetController
    │   ├── service/      AuthorService, BookService, ReadingService, ThemeService,
    │   │                 CountryService, DomainRules (valores controlados e checagens comuns)
    │   ├── repository/   um JpaRepository por entidade
    │   ├── model/        Country, Theme, Author, Book, Reading
    │   ├── dto/          AuthorDto, BookDto, ReadingDto, ThemeDto, CountryDto,
    │   │                 ApiErrorDto, FieldErrorDto, SeedData
    │   ├── mapper/       DtoMapper (entidade para DTO)
    │   ├── exception/    exceções NotFound, Conflict e Validation, e o GlobalExceptionHandler
    │   └── seed/         SeedRunner, SeedService
    └── resources/
        ├── application.properties
        ├── seed.json
        └── static/       o frontend do Delivery 1
            ├── index.html, books.html, book.html, authors.html
            ├── css/style.css
            └── js/  store.js (chamadas à API), validation.js, constants.js, strings.js,
                     ui.js, render.js, sort.js, forms/, pages/
```

## Páginas

| Página | Arquivo | O que faz |
| --- | --- | --- |
| Início / Registro de leituras | `index.html` | Busca, filtros de status, uma estante com os livros lidos recentemente, um resumo, o registro completo de leituras (ordenável por título, autores, status, ano de leitura e nota) e um painel lateral de lista de desejos com um campo rápido para adicionar livros. |
| Livros | `books.html` | Todos os livros como capas desenhadas, com busca e ordenação. Criação de livro (com uma primeira leitura opcional). |
| Livro | `book.html?id=…` | Capa, detalhes, edição e exclusão do livro, e inclusão, edição e exclusão das suas leituras. |
| Autores | `authors.html` | Criação, edição e exclusão de autores. |

As capas são desenhadas com CSS (sem imagens). Cada livro recebe uma de seis cores a partir do seu ID. No celular, a barra lateral vira uma barra inferior, as tabelas viram cartões e o painel lateral vai para baixo do registro.

## API REST

Todos os corpos são JSON no mesmo formato do `seed.json`.

| Método | Rota | Finalidade | Sucesso |
| --- | --- | --- | --- |
| GET | `/api/authors` | Listar autores | 200 |
| POST | `/api/authors` | Criar um autor | 201 |
| GET | `/api/authors/{id}` | Ler um autor | 200 |
| PUT | `/api/authors/{id}` | Atualizar um autor | 200 |
| DELETE | `/api/authors/{id}` | Excluir um autor (409 se estiver ligado a um livro) | 204 |
| GET | `/api/books` | Listar livros | 200 |
| POST | `/api/books` | Criar um livro | 201 |
| GET | `/api/books/{id}` | Ler um livro | 200 |
| PUT | `/api/books/{id}` | Atualizar um livro | 200 |
| DELETE | `/api/books/{id}` | Excluir um livro e suas leituras | 204 |
| GET | `/api/books/{id}/readings` | Listar as leituras de um livro | 200 |
| POST | `/api/books/{id}/readings` | Adicionar uma leitura a um livro | 201 |
| GET | `/api/readings` | Listar todas as leituras (registro de leituras) | 200 |
| GET | `/api/readings/{id}` | Ler uma leitura (extra) | 200 |
| PUT | `/api/readings/{id}` | Atualizar uma leitura | 200 |
| DELETE | `/api/readings/{id}` | Excluir uma leitura | 204 |
| GET | `/api/themes` | Listar temas | 200 |
| POST | `/api/themes` | Criar um tema (409 se o nome já existir) | 201 |
| GET | `/api/countries` | Listar países (lista fixa) | 200 |
| POST | `/api/reset` | Apagar todos os dados e carregar o seed de novo | 204 |

Erros: **400** dados inválidos, **404** ID inexistente, **409** nome de autor ou tema duplicado, ou tentativa de excluir um autor ligado a um livro.

### Formato de erro

```json
{
  "status": 400,
  "message": "Validation failed",
  "errors": [
    { "field": "yearRead", "message": "Year read is required when status is Read" },
    { "field": "grade", "message": "Grade must be between 0.0 and 10.0 in steps of 0.5" }
  ]
}
```

As respostas 404 e 409 usam o mesmo formato, com a lista `errors` vazia:

```json
{ "status": 409, "message": "Author is linked to 1 book: O Alquimista", "errors": [] }
```

As mensagens da API ficam em inglês, porque o enunciado pede a interface e os valores controlados em inglês americano.

### Exemplo: autores

`POST /api/authors`

```json
{ "name": "Clarice Lispector", "countryId": 3, "birthDate": "1920-12-10", "deathDate": "1977-12-09" }
```

Resposta `201 Created`

```json
{ "id": 102, "name": "Clarice Lispector", "countryId": 3, "birthDate": "1920-12-10", "deathDate": "1977-12-09" }
```

### Exemplo: livros

`PUT /api/books/57`

```json
{
  "title": "O Alquimista", "authorIds": [27], "publicationYear": 1988,
  "form": "Novel", "mode": "Prose", "content": "Fiction", "themeIds": [10, 11, 12, 26]
}
```

Resposta `200 OK`

```json
{
  "id": 57, "title": "O Alquimista", "authorIds": [27], "publicationYear": 1988,
  "form": "Novel", "mode": "Prose", "content": "Fiction", "themeIds": [10, 11, 12, 26]
}
```

### Exemplo: leituras

`POST /api/books/57/readings`

```json
{ "status": "Read", "yearRead": 2026, "grade": 8.5, "recommendedBy": null, "priority": null, "notes": "Second reading" }
```

Resposta `201 Created`

```json
{ "id": 144, "bookId": 57, "status": "Read", "yearRead": 2026, "grade": 8.5, "recommendedBy": null, "priority": null, "notes": "Second reading" }
```

Uma leitura inválida, por exemplo `{ "status": "Read", "grade": 7.3 }`, retorna `400`:

```json
{
  "status": 400,
  "message": "Validation failed",
  "errors": [
    { "field": "yearRead", "message": "Year read is required when status is Read" },
    { "field": "grade", "message": "Grade must be between 0.0 and 10.0 in steps of 0.5" }
  ]
}
```

Os IDs dos exemplos são os da primeira execução. Depois de um reset, eles ficam maiores. O frontend nunca usa IDs fixos no código.

## Checklist de requisitos

| ID | Requisito | Status | Observações |
| --- | --- | --- | --- |
| FR-01 | Gerenciar autores | Implementado | Criar, visualizar, editar e excluir pela API. Nome único sem diferenciar maiúsculas e minúsculas (409). Nacionalidade escolhida da lista fixa de países. Excluir um autor vinculado retorna 409 com uma mensagem que cita os livros, exibida em um diálogo. |
| FR-02 | Gerenciar livros | Implementado | Criar, visualizar, editar e excluir. Autores e temas só a partir de registros existentes (checado no servidor). Temas novos são criados na hora com `POST /api/themes`. |
| FR-03 | Gerenciar leituras | Implementado | Adicionar, editar e excluir leituras. O formulário de novo livro tem uma seção opcional de primeira leitura: um único Save cria o livro (`POST /api/books`) e a leitura (`POST /api/books/{id}/readings`). Excluir um livro apaga suas leituras no servidor, depois de uma confirmação que diz quantas são. |
| FR-04 | Fluxo de status | Implementado | Want to read, Reading, Paused, Read e Abandoned. O servidor aplica as mesmas regras do formulário: ano de leitura obrigatório em Read, opcional em Abandoned e vazio nos demais; nota só em Read ou Abandoned; prioridade só em Want to read. |
| FR-05 | Registro de leituras | Implementado | Dados de `GET /api/readings`. Todas as colunas são ordenáveis. Valores ausentes aparecem como "-" e vão para o fim. Padrão: ano de leitura (mais recente primeiro), depois ID. |
| FR-06 | Validação | Implementado | Cada regra da Seção 4 é checada no formulário e de novo nos services. Uma requisição rejeitada retorna 400 com as mensagens por campo, exibidas ao lado de cada campo. |
| FR-07 | Seed e reset | Implementado | O seed é carregado no H2 só quando o banco está vazio. Os dados sobrevivem a um reinício da aplicação. O Reset data chama `POST /api/reset`. |
| FR-08 | Filtros e busca | Parcialmente implementado (opcional) | No frontend: busca por título ou autor e filtros de status no registro de leituras; busca nas páginas de livros e autores. |
| FR-09 | Lista de desejos | Implementado (opcional) | Painel lateral com as leituras Want to read ordenadas por prioridade, mostrando quem recomendou cada livro. |
| FR-18 | DTOs e tratamento global de erros | Implementado (opcional) | A API nunca expõe entidades: usa records de DTO e o `DtoMapper`. Todas as exceções são tratadas no `GlobalExceptionHandler` (`@RestControllerAdvice`). |

### Regras de validação cobertas (FR-06)

- **Autor:** nome obrigatório e único (sem diferenciar maiúsculas e minúsculas); nacionalidade da lista fixa; data de nascimento válida e não futura; data de morte válida, não futura e posterior à data de nascimento.
- **Livro:** título obrigatório; autores só de registros existentes, sem repetição; ano de publicação inteiro, diferente de 0, não futuro, negativo para a.C., e não posterior a nenhum ano de leitura do livro; forma, modo e conteúdo das suas listas; temas de registros existentes, sem repetição.
- **Leitura:** livro obrigatório; status obrigatório e da lista; ano de leitura obrigatório em Read, opcional em Abandoned e vazio nos demais, não futuro e não anterior ao ano de publicação; nota só em Read ou Abandoned, de 0.0 a 10.0 em passos de 0.5; prioridade só em Want to read.

As mesmas regras ficam nos services (`AuthorService`, `BookService`, `ReadingService`, `ThemeService` e `DomainRules`), com as mesmas mensagens do `js/strings.js`.

## Bibliotecas

Somente a stack permitida na Seção 3: Java 21, Spring Boot 4 (Spring Web, Spring Data JPA), H2 e o módulo do console. Nenhum framework de frontend nem ferramenta de build. Nenhuma biblioteca extra precisou de aprovação.

## Uso de IA

| Ferramenta | Usada para | Partes afetadas |
| --- | --- | --- |
| Claude (Anthropic) | Gerou código a partir das minhas instruções, explicou o código e ajudou nos testes. Delivery 1: estrutura do frontend, formulários, validação e estilos. Delivery 2: o backend em Spring Boot e a troca da camada de dados para a API. Revisei e testei tudo, e sei explicar cada parte. | Delivery 1: `static/*.html`, `static/css/style.css`, `static/js/**`. Delivery 2: `src/main/java/**`, `application.properties`, `pom.xml`, `static/js/store.js`, este README. |
