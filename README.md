# Reading Tracker (Entrega 2: Full stack)

Trabalho semestral da disciplina Desenvolvimento Web Full Stack (UNIFAL-MG).
Uma aplicação web que substitui um registro de leituras em Word por dados estruturados: autores, livros e leituras (incluindo a lista de desejos), com entrada e validação consistentes.

A Entrega 2 adiciona uma **API REST em Spring Boot** com um **banco H2 armazenado em arquivo**. O frontend da Entrega 1 (HTML, CSS e JavaScript puros) é servido pelo Spring Boot e agora lê e grava todos os dados pela API. Nenhum dado da aplicação fica no `localStorage`.

A Entrega 1 (somente frontend) está marcada com a tag `delivery-1`.

**Vídeo:** [demonstração e explicação do código (Google Drive)](https://drive.google.com/drive/folders/1hO7J8IeGFdo4YnOPRJ8AOH90JosJXNds?usp=sharing)

## Equipe

| Nome | Matrícula |
| --- | --- |
| Julia Alves Rocha | 2025.1.08.015 |

## Como executar

Requisitos: **Java 21 ou superior** (desenvolvido e testado com Java 21). Nada mais precisa ser instalado. O Maven Wrapper baixa o Maven e as dependências na primeira execução.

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
3. Acesse http://localhost:8080.

Na primeira execução o banco está vazio, então `src/main/resources/seed.json` é carregado nele. As execuções seguintes mantêm suas alterações e nunca carregam o seed de novo.

- **Reset data** (botão no cabeçalho) apaga todos os dados e carrega o seed novamente. Depois de um reset, os registros voltam com IDs novos e maiores. Isso é esperado: o banco nunca reutiliza IDs.
- **Para recomeçar com IDs a partir de 1:** pare a aplicação, apague a pasta `data/` e inicie de novo.
- **Console do H2 (opcional):** http://localhost:8080/h2-console, JDBC URL `jdbc:h2:file:./data/readingtracker`, usuário `sa`, senha vazia.

Testado no Chrome (desktop e viewport de celular com 390 px).

## Arquitetura

```
Navegador (static/*.html + js)  --fetch /api/...-->  Controllers  -->  Services  -->  Repositories  -->  H2 (./data)
                                                      (só HTTP)        (regras)       (Spring Data JPA)
```

| Camada | Pacote | Responsabilidade |
| --- | --- | --- |
| Controllers | `controller` | Mapeiam métodos e caminhos HTTP para chamadas de serviço e definem os códigos de status (200, 201, 204). Sem regras de negócio. |
| Services | `service` | Todas as regras da Seção 4, o fluxo de status, nomes únicos, verificação de autor vinculado e exclusão em cascata. Convertem entidades em DTOs dentro de uma transação. |
| Repositories | `repository` | Um `JpaRepository` por entidade. O Spring Data gera o SQL. |
| Entidades | `model` | `Country`, `Theme`, `Author`, `Book`, `Reading` (`@Entity`). Livro com Autor e Livro com Tema são muitos para muitos. |
| DTOs e mapper | `dto`, `mapper` | Os corpos de requisição e resposta usam os formatos do `seed.json` (`authorIds`, `themeIds`, `bookId`, `countryId`). Entidades nunca são enviadas diretamente. |
| Erros | `exception` | `GlobalExceptionHandler` (`@RestControllerAdvice`) transforma exceções no formato de erro da Seção 7. |
| Seed | `seed` | `SeedRunner` (`CommandLineRunner`) carrega o seed apenas quando o banco está vazio. `SeedService` é reutilizado por `POST /api/reset`. |

### Persistência

- `spring.datasource.url=jdbc:h2:file:./data/readingtracker` armazena o banco em arquivo, então os dados sobrevivem a um reinício.
- `spring.jpa.hibernate.ddl-auto=update` cria as tabelas a partir das entidades.
- `data/` está no `.gitignore`.
- O seed é lido com Jackson 3 (`tools.jackson.databind`). Os IDs do seed não são copiados: o banco gera os IDs, e um `Map` de cada ID do seed para a entidade salva liga livros a autores e temas, e leituras a livros. Ordem de inserção: países, temas, autores, livros, leituras.

### Integração com o frontend

Só o `js/store.js` mudou. Cada função chama a API com `fetch` e URLs relativas (`/api/books`) e lança um `ApiError` com o corpo de erro do servidor. Os formulários já mostram cada mensagem de `errors[]` ao lado do seu campo, como na Entrega 1.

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
    │   │                 CountryService, DomainRules (valores controlados e verificações compartilhadas)
    │   ├── repository/   um JpaRepository por entidade
    │   ├── model/        Country, Theme, Author, Book, Reading
    │   ├── dto/          AuthorDto, BookDto, ReadingDto, ThemeDto, CountryDto,
    │   │                 ApiErrorDto, FieldErrorDto, SeedData
    │   ├── mapper/       DtoMapper (entidade para DTO)
    │   ├── exception/    exceções NotFound, Conflict, Validation e GlobalExceptionHandler
    │   └── seed/         SeedRunner, SeedService
    └── resources/
        ├── application.properties
        ├── seed.json
        └── static/       o frontend da Entrega 1
            ├── index.html, books.html, book.html, authors.html
            ├── css/style.css
            └── js/  store.js (chamadas à API), validation.js, constants.js, strings.js,
                     ui.js, render.js, sort.js, forms/, pages/
```

## Páginas

| Página | Arquivo | O que faz |
| --- | --- | --- |
| Início / Registro de leituras | `index.html` | Busca, chips de status, uma estante de livros lidos recentemente, um banner de resumo, o registro completo de leituras (ordenável por título, autores, status, ano de leitura e nota) e um painel lateral de Lista de desejos com uma caixa rápida de "adicionar à lista de desejos". |
| Livros | `books.html` | Todos os livros como capas desenhadas, com busca e ordenação. Cadastro de livro (com uma primeira leitura opcional). |
| Livro | `book.html?id=…` | Capa, detalhes, edição e exclusão do livro, e adicionar / editar / excluir suas leituras. |
| Autores | `authors.html` | Cadastrar, editar e excluir autores. |

As capas são desenhadas com CSS (sem imagens). Cada livro recebe uma de seis cores com base no seu ID. No celular, a barra lateral vira uma barra inferior, as tabelas viram cards e o painel lateral vai para baixo do registro.

## API REST

Todos os corpos são JSON com os mesmos formatos do `seed.json`.

| Método | Caminho | Finalidade | Sucesso |
| --- | --- | --- | --- |
| GET | `/api/authors` | Listar autores | 200 |
| POST | `/api/authors` | Criar um autor | 201 |
| GET | `/api/authors/{id}` | Buscar um autor | 200 |
| PUT | `/api/authors/{id}` | Atualizar um autor | 200 |
| DELETE | `/api/authors/{id}` | Excluir um autor (409 se estiver vinculado a um livro) | 204 |
| GET | `/api/books` | Listar livros | 200 |
| POST | `/api/books` | Criar um livro | 201 |
| GET | `/api/books/{id}` | Buscar um livro | 200 |
| PUT | `/api/books/{id}` | Atualizar um livro | 200 |
| DELETE | `/api/books/{id}` | Excluir um livro e suas leituras | 204 |
| GET | `/api/books/{id}/readings` | Listar as leituras de um livro | 200 |
| POST | `/api/books/{id}/readings` | Adicionar uma leitura a um livro | 201 |
| GET | `/api/readings` | Listar todas as leituras (registro de leituras) | 200 |
| GET | `/api/readings/{id}` | Buscar uma leitura (extra) | 200 |
| PUT | `/api/readings/{id}` | Atualizar uma leitura | 200 |
| DELETE | `/api/readings/{id}` | Excluir uma leitura | 204 |
| GET | `/api/themes` | Listar temas | 200 |
| POST | `/api/themes` | Criar um tema (409 se o nome já existir) | 201 |
| GET | `/api/countries` | Listar países (lista fixa) | 200 |
| POST | `/api/reset` | Apagar todos os dados e carregar o seed novamente | 204 |

Erros: **400** dados inválidos, **404** ID desconhecido, **409** nome de autor ou tema duplicado, ou exclusão de um autor vinculado a um livro.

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

404 e 409 usam o mesmo formato, com a lista `errors` vazia:

```json
{ "status": 409, "message": "Author is linked to 1 book: O Alquimista", "errors": [] }
```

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

Os IDs dos exemplos são os de uma primeira execução. Depois de um reset, eles são maiores. O frontend nunca usa IDs fixos no código.

## Checklist de requisitos

| ID | Requisito | Status | Observações |
| --- | --- | --- | --- |
| FR-01 | Gerenciar autores | Implementado | Criar, visualizar, editar e excluir pela API. Nome único ignorando maiúsculas e minúsculas (409). Nacionalidade da lista fixa de países. Excluir um autor vinculado retorna 409 com uma mensagem que cita os livros, exibida em um diálogo. |
| FR-02 | Gerenciar livros | Implementado | Criar, visualizar, editar e excluir. Autores e temas só a partir de registros existentes (verificado no servidor). Novos temas criados na hora com `POST /api/themes`. |
| FR-03 | Gerenciar leituras | Implementado | Adicionar, editar e excluir leituras. O formulário de novo livro tem uma seção opcional de primeira leitura: um único Salvar cria o livro (`POST /api/books`) e sua leitura (`POST /api/books/{id}/readings`). Excluir um livro exclui suas leituras no servidor, após uma confirmação que informa quantas são. |
| FR-04 | Fluxo de status | Implementado | Want to read, Reading, Paused, Read, Abandoned. O servidor aplica as mesmas regras do formulário: ano de leitura obrigatório para Read, opcional para Abandoned e vazio nos demais; nota só para Read ou Abandoned; prioridade só para Want to read. |
| FR-05 | Registro de leituras | Implementado | Dados de `GET /api/readings`. Todas as colunas ordenáveis. Valores ausentes aparecem como "-" e ficam por último na ordenação. Padrão: ano de leitura (mais recente primeiro), depois ID. |
| FR-06 | Validação | Implementado | Cada regra da Seção 4 é verificada no formulário e de novo nos services. Uma requisição rejeitada retorna 400 com mensagens por campo, exibidas ao lado de cada campo. |
| FR-07 | Dados iniciais e reset | Implementado | Seed carregado no H2 apenas quando o banco está vazio. Os dados sobrevivem a um reinício da aplicação. Reset data chama `POST /api/reset`. |
| FR-08 | Filtros e busca | Parcialmente implementado (opcional) | No frontend: busca por título ou autor e chips de status no registro de leituras; busca em livros e autores. |
| FR-09 | Lista de desejos | Implementado (opcional) | Painel lateral com as leituras Want to read ordenadas por prioridade, mostrando quem recomendou cada livro. |
| FR-18 | DTOs e tratamento global de erros | Implementado (opcional) | A API nunca expõe entidades: records DTO e `DtoMapper`. Todas as exceções tratadas no `GlobalExceptionHandler` (`@RestControllerAdvice`). |

### Regras de validação cobertas (FR-06)

- **Autor:** nome obrigatório e único (ignorando maiúsculas e minúsculas); nacionalidade da lista fixa; data de nascimento válida e não futura; data de falecimento válida, não futura e posterior à data de nascimento.
- **Livro:** título obrigatório; autores só de registros existentes, sem duplicatas; ano de publicação inteiro, diferente de 0, não futuro, negativo para a.C. e não posterior a nenhum ano de leitura das suas leituras; forma, modo e conteúdo das suas listas; temas de registros existentes, sem duplicatas.
- **Leitura:** livro obrigatório; status obrigatório e da lista; ano de leitura obrigatório para Read, opcional para Abandoned e vazio nos demais, não futuro e não anterior ao ano de publicação; nota só para Read ou Abandoned, de 0.0 a 10.0 em passos de 0.5; prioridade só para Want to read.

As mesmas regras ficam nos services (`AuthorService`, `BookService`, `ReadingService`, `ThemeService` e `DomainRules`), com as mesmas mensagens de `js/strings.js`.

## Bibliotecas

Somente a stack permitida na Seção 3: Java 21, Spring Boot 4 (Spring Web, Spring Data JPA), H2 e seu módulo de console. Sem frameworks de frontend nem ferramentas de build. Nenhuma biblioteca extra precisou de aprovação.

## Uso de IA

| Ferramenta | Usada para | Partes afetadas |
| --- | --- | --- |
| Claude (Anthropic) | ajudou a testar e depurar. Revisei e validei a implementação. | Entrega 1: `static/*.html`, `static/css/style.css`, `static/js/**`. Entrega 2: `src/main/java/**`, `application.properties`, `pom.xml`, `static/js/store.js`, este README. |
