# Projeto Final – MovieFlix Analytics

Vocês foram contratados como equipe de tecnologia da MovieFlix, uma startup fictícia de streaming de filmes.

A empresa deseja lançar uma plataforma simples de cadastro e avaliação de filmes, mas também precisa analisar os dados gerados pelos usuários para entender preferências, tendências e apoiar decisões de negócio.

O desafio da equipe é construir:

- Uma aplicação web com Docker e publicada via pipeline de CI/CD.
- Um fluxo de dados que simula Data Lake, Data Warehouse e Data Mart, com consultas que geram insights para a empresa.

## Objetivos do Projeto

- Compreender como funciona o ciclo de vida de uma aplicação em contêineres.
- Aplicar conceitos de servidores, proxies e DNS.
- Implementar um pipeline de CI/CD para build, teste e publicação de imagens Docker.
- Simular um ecossistema de dados (Data Lake, DW e Data Mart).
- Realizar consultas analíticas para apoiar decisões de negócio.

## Aplicação Web

- Criar uma aplicação simples (sugestão: Java 21 + Spring Boot, como nas aulas; outras linguagens são aceitas) que permita **cadastrar filmes e avaliar com notas**.
- A aplicação deve rodar no Docker.
- Configurar o Nginx como proxy reverso para a aplicação.
- Opcional: utilizar um domínio ou subdomínio (mesmo gratuito, ex.: DuckDNS).

## Pipeline (CI/CD)

Configurar no GitHub Actions um workflow com as etapas:

1. Build da imagem Docker.
2. Teste simples (ex.: verificar se a aplicação sobe e responde na porta correta).
3. Push da imagem para o Docker Hub.

Modelo pronto: [github-actions/ci-cd.yml](github-actions/ci-cd.yml) (veja o [passo a passo](github-actions/README.md)).

## Dados (Data Lake, DW e Data Mart)

Vocês vão simular o fluxo de dados da MovieFlix; recomendo utilizar uma API para buscar os dados (ex.: omdbapi.com).

### Data Lake (dados brutos)

Armazenar arquivos CSV com dados brutos, por exemplo:

- `movies.csv` (informações sobre os filmes)
- `users.csv` (informações sobre usuários)
- `ratings.csv` (avaliações dos usuários nos filmes)

Esses arquivos podem ficar em um diretório.

### Data Warehouse (dados tratados)

Criar tabelas no PostgreSQL (ou outro banco) e carregar os CSVs do Data Lake nessas tabelas.

### Data Mart (visões de negócio)

Criar visões/tabelas resumidas a partir do DW, por exemplo:

- Top 10 filmes mais bem avaliados por gênero
- Nota média por faixa etária dos usuários
- Número de avaliações por país

### Consultas analíticas

Escrever queries SQL que respondam perguntas como:

- Quais os 5 filmes mais populares?
- Qual gênero tem a melhor avaliação média?
- Qual país assiste mais filmes?

## Entregáveis

1. **Repositório GitHub** com:
   - Código da aplicação
   - Dockerfile
   - Workflow do GitHub Actions
   - Scripts de carga de dados (ETL simples CSV → PostgreSQL ou outro banco)
   - README com explicação da arquitetura
2. **Demonstração prática:**
   - Pipeline rodando no GitHub Actions.
   - Imagem publicada no Docker Hub.
   - Aplicação acessível via Nginx/DNS.
   - Consultas SQL ou dashboards mostrando resultados do Data Mart.

## Trilha sugerida em Java

A turma viu, aula a aula, cada peça do projeto em Java. Usem os exemplos das pastas de cada aula como ponto de partida:

- Aplicação: Spring Boot (Web, Data JPA, PostgreSQL Driver, Actuator) – [extra-movieflix-compose](extra-movieflix-compose/).
- Dockerfile multi-stage Maven → JRE – [Aula 1](../aula-01-docker/) e [Aula 2](../aula-02-servidores/).
- Nginx como proxy reverso – [Aula 3](../aula-03-apache-nginx-proxy/); tudo junto no Docker Compose do material extra.
- Domínio (opcional) – [Aula 4](../aula-04-dns/).
- GitHub Actions: `mvn verify` (JUnit) → build → smoke test em `/actuator/health` → push – [Aula 5](../aula-05-ci-cd/).
- Opcional: deploy em Azure Container Apps ou Cloud Run – [Aula 6](../aula-06-cloud/).
- ETL em Java (records + JDBC) do Data Lake (CSV) para o PostgreSQL, Data Mart como VIEW – [Aula 7](../aula-07-arquitetura-de-dados/) e [Aula 8](../aula-08-dw-data-lake-data-mart/).

## Prazo

Os projetos serão aceitos até o dia **25 de dezembro de 2026 às 23:59**.

O envio precisa ser feito via e-mail: raoni@srelabs.cloud

Título: Seu nome completo + Projeto final
