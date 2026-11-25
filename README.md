# Novo SIGA — Sistema Acadêmico e Loja Universitária

Projeto desenvolvido para a **Avaliação Final** da disciplina de **Projeto de Encontrabilidade** do curso de **Tecnologia em Sistemas para Internet**.

## Sobre o Projeto

O **Novo SIGA** é uma aplicação Web desenvolvida em Java com Spring Boot e Thymeleaf que une a gestão acadêmica (cadastro e acompanhamento de **Alunos**, **Cursos**, **Professores** e **Disciplinas**) a uma **Loja Universitária com Carrinho de Compras** integrada ao módulo de **Produtos** e **Pedidos**.

O foco principal desta entrega é a aplicação prática de **recursos de encontrabilidade (Findability)** para facilitar a localização de produtos, registros e páginas em toda a aplicação.

---

## Integrantes da Equipe

* **Gabriel Aguera Baria**
* **João Vitor Carvalho**
* **Murilo Brandini Zague**

---

## Tecnologias Utilizadas

* **Back-end:** Java 21, Spring Boot 4.1.0, Spring Web MVC, Spring Data JPA (Hibernate), Lombok
* **Front-end:** Thymeleaf, HTML5, CSS3, JavaScript (ES6+), Phosphor Icons
* **Banco de Dados:** PostgreSQL
* **Build e Testes:** Maven / Maven Wrapper (`mvnw`), JUnit 5, Spring Test (`MockHttpSession`)

---

## Recursos de Encontrabilidade Implementados

### 1. Campo de Pesquisa (Busca Global e Filtro Instantâneo)
* **Como funciona:**
  * **Busca Global (`/buscar`):** Acessível pela barra de pesquisa no topo de todas as páginas, pelo menu lateral, pela página inicial ou pelo atalho de teclado **`Ctrl + K`**. Permite localizar simultaneamente **Produtos**, **Alunos**, **Cursos**, **Professores**, **Disciplinas** e **Pedidos** por palavras-chave, CPF, sigla, marca, modelo ou ID.
  * **Normalização de texto:** A pesquisa é insensível a letras maiúsculas/minúsculas e acentuação (por exemplo, buscar `cientifica` encontra `Científica`).
  * **Filtro Instantâneo nas Listagens:** Todas as tabelas de listagem possuem um campo de filtragem em tempo real via JavaScript (`data-table-filter`) que atualiza instantaneamente as linhas visíveis e o contador de resultados.
* **Arquivos principais:** `BuscaController.java`, `ProdutoService.java`, `templates/busca/resultados.html`, `static/js/app.js`.

### 2. Filtros de Pesquisa e Ordenação (Catálogo de Produtos e Categorias)
* **Como funciona:**
  * No catálogo de produtos (`/produtos/listar`), o usuário pode combinar múltiplos critérios simultaneamente:
    * **Palavra-chave** (descrição, marca, modelo ou ID);
    * **Marca** (lista preenchida dinamicamente a partir das marcas cadastradas no banco);
    * **Faixa de preço** (preço mínimo e preço máximo);
    * **Ordenação** (menor preço, maior preço, descrição A–Z, descrição Z–A e mais recentes).
  * A interface exibe **chips indicando os filtros ativos**, o **contador de resultados** (`Exibindo X de Y produtos`) e um botão para **limpar filtros**.
  * Na página de **Busca Global**, há também **pills de filtro por módulo** (Produtos, Alunos, Cursos, Professores, Disciplinas e Pedidos) com a contagem de resultados em cada categoria, além de **ordenação por clique nas colunas** das tabelas (`data-sortable-table`).
* **Arquivos principais:** `ProdutoController.java`, `ProdutoService.java`, `templates/produto/listarProdutos.html`, `static/js/app.js`.

### Recursos Complementares de Encontrabilidade e E-commerce
* **Breadcrumb (Migalhas de Pão):** Presente no topo de todas as páginas (`Início > Seção > Página Atual`) via `templates/fragments.html`, orientando o usuário sobre sua localização na hierarquia do sistema.
* **Menu de Navegação Organizado:** Barra lateral responsiva com destaque automático da seção ativa e indicador dinâmico da quantidade de itens no carrinho.
* **Carrinho de Compras Integrado (`/carrinho`):** Gerenciado em sessão (`CarrinhoService` e `CarrinhoController`), permitindo adicionar produtos diretamente do catálogo ou da busca global, aumentar (`+`) e diminuir (`-`) quantidades, remover itens, esvaziar o carrinho e finalizar a compra gerando automaticamente um `Pedido` vinculado a um `Aluno` no banco de dados.
* **Links Relacionados (Produtos Sugeridos):** A página do carrinho exibe sugestões de outros produtos disponíveis no catálogo para adição rápida.
* **Acessibilidade e SEO básico:** Títulos descritivos por página, `<meta name="description">`, URLs amigáveis, atributos `alt` em imagens, `aria-label`, `role="search"` e navegação rápida por teclado (`Ctrl + K`).

---

## Como Executar a Aplicação

### Pré-requisitos
* **JDK 21** instalado
* **PostgreSQL** instalado e em execução na porta `5432`
* **Git** (opcional, para clonar o repositório)

### 1. Configurar o Banco de Dados
Crie o banco de dados `db_novosiga` no PostgreSQL:

```sql
CREATE DATABASE db_novosiga;
```

Caso seu usuário ou senha do PostgreSQL sejam diferentes do padrão, ajuste as credenciais em `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/db_novosiga
spring.datasource.username=postgres
spring.datasource.password=1234
```

As tabelas são criadas e atualizadas automaticamente pelo Hibernate (`spring.jpa.hibernate.ddl-auto=update`).

### 2. Executar o Projeto
No terminal, dentro da pasta `novosiga`, execute:

**Windows (PowerShell / CMD):**
```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**
```bash
./mvnw spring-boot:run
```

### 3. Acessar no Navegador
Abra o navegador e acesse:
* **Página Inicial:** `http://localhost:8080/novosiga` (ou `http://localhost:8080/`)
* **Catálogo de Produtos com Filtros:** `http://localhost:8080/produtos/listar`
* **Carrinho de Compras:** `http://localhost:8080/carrinho`
* **Busca Global:** `http://localhost:8080/buscar`

### 4. Executar os Testes Automatizados
Para executar os testes unitários do carrinho de compras e dos filtros de encontrabilidade:

```powershell
.\mvnw.cmd test -Dtest=CarrinhoEEncontrabilidadeTest
```

---

## Principais Rotas do Sistema

| Rota | Descrição |
| :--- | :--- |
| `/` ou `/novosiga` | Painel inicial com busca rápida e contadores dos módulos |
| `/produtos/listar` | Catálogo de produtos com busca, filtros por marca/preço, ordenação e adição ao carrinho |
| `/carrinho` | Carrinho de compras com ajuste de quantidades, sugestões e finalização de pedido |
| `/buscar` | Busca global unificada em todos os módulos do sistema |
| `/pedidos/listar` | Listagem e gestão de pedidos realizados |
| `/alunos/listar` | Listagem e cadastro de alunos |
| `/cursos/listar` | Listagem e cadastro de cursos |
| `/professores/listar` | Listagem e cadastro de professores |
| `/disciplinas/listar` | Listagem e cadastro de disciplinas |
