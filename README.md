# 🎬 MovieFlix Analytics

Aplicação de cadastro e consulta de filmes, usuários e avaliações, acompanhada de um fluxo analítico que simula Data Lake, Data Warehouse e Data Mart.   
O projeto foi desenvolvido com Java 21, Spring Boot, PostgreSQL, Docker Compose e Nginx, conforme a proposta em [Proposta_Projeto.md](./Proposta_Projeto.md) e representa um MVP para demonstrar o ciclo de vida de contêineres, proxy reverso, CI/CD e consultas analíticas em um ecossistema de dados.

## 🏗️ Arquitetura

```text
Cliente
  |
  v
Nginx (proxy reverso, porta 8080 no host)
  |
  +--> Movieflix 1 --+
  +--> Movieflix 2 --+--> PostgreSQL 16
  +--> Movieflix 3 --+
```

- **☕ Aplicação:** Spring Boot oferece a API REST. Spring Data JPA persiste os dados operacionais, enquanto `JdbcTemplate` consulta as visões analíticas.
- **📦 Contêineres:** `docker_files/Dockerfile` usa uma etapa Maven com Java 21 para compilar e uma imagem JRE 21 para executar o JAR.
- **🌐 Proxy e balanceamento:** o serviço Nginx encaminha as requisições para três instâncias da aplicação, usando round-robin.
- **🗄️ Banco:** PostgreSQL 16 é compartilhado pelas instâncias e mantém os dados em um volume Docker.
- **📘 Documentação da API:** OpenAPI é gerado a partir dos controllers e disponibilizado pelo Swagger UI.

O Compose é a configuração principal para executar a aplicação com Nginx.    
Não há DNS ou domínio configurado neste repositório sendo o acesso local feito por `localhost`.

## 🧰 Requisitos

- Docker com Docker Compose
- Bash e `curl` (usados pelos scripts)
- Java 21 e Maven 3.9+ caso queira executar ou compilar a aplicação fora do Docker

Configure `DB_USER` e `DB_PASSWORD` em `movieflix.env` antes de iniciar os serviços.   
O arquivo contém valores para desenvolvimento local.   
Para produção, substitua-os por credenciais seguras em outros ambientes e não armazene segredos reais no Git.

## 🚀 Executar a aplicação e preparar os dados

A proposta organiza o trabalho em aplicação conteinerizada, proxy reverso e fluxo analítico, mas não especifica uma ordem para os scripts `.sh`.   
    
Para executar a stack integrada com Nginx, use:

### 1. 🐳 Subir aplicação, banco e proxy

Na raiz do repositório:

```bash
bash nginx_comandos.sh
```

O script cria o volume `src_pgdata` se necessário, executa `docker compose up -d --build`, inicia o PostgreSQL, as três instâncias Movieflix e o Nginx, e testa a API pelo proxy em `http://localhost:8080/movieflix/api/filmes/alive`.    
Ao final, exibe o estado dos serviços.

### 2. 🏛️ Criar o Data Warehouse e as visões do Data Mart

Depois que a stack estiver iniciada:

```bash
bash etl_comandos.sh
```

O script garante que o PostgreSQL e as tabelas operacionais estejam disponíveis e executa `dw_movieflix.sql`.   
Esse arquivo cria a tabela fato `fato_avaliacoes`, as visões analíticas e uma consulta final de exemplo.   
A tabela fato e as visões são criadas no banco `movieflix`.

### 3. 📥 Carregar dados CSV

Envie os três arquivos CSV para a API:

```bash
curl -X POST http://localhost:8080/movieflix/api/importacao/arquivos \
  -F "usuarios=@usuarios.csv" \
  -F "filmes=@filmes.csv" \
  -F "avaliacoes=@avaliacoes.csv"
```

Os cabeçalhos esperados são:

```text
usuarios.csv:   id,nome,idade,pais
filmes.csv:     id,titulo,genero,ano
avaliacoes.csv: id,filmeId,nota,usuarioId,data
```
💡 **Nota:** os arquivos CSV de exemplo estão na pasta `arquivos_dl_dw_dm`.

A importação valida cabeçalhos, colunas, campos obrigatórios, IDs e notas (de 0 a 5).    
Os registros válidos são persistidos nas tabelas `usuario`, `filme` e `avaliacao`, mas os respectivos IDs não são considerados, já que são gerados de forma automatica pelo JPA ao serem persistidos.   
Cada avaliação importada também gera um registro em `fato_avaliacoes`.    

Neste projeto, o Data Lake é simulado pelos CSVs recebidos na importação e os arquivos não são mantidos em um diretório de armazenamento.   

O Data Warehouse é representado por `fato_avaliacoes`, e o Data Mart pelas visões SQL abaixo:

| Visão | Conteúdo |
| --- | --- |
| `mart_avaliacoes_por_filme` | Quantidade, soma e média das avaliações por filme |
| `mart_top_10_filmes_por_genero` | Até 10 filmes mais bem avaliados por gênero |
| `mart_nota_media_por_faixa_etaria` | Média e quantidade de avaliações por faixa etária |
| `mart_avaliacoes_por_pais` | Quantidade de avaliações por país |

As consultas analíticas adicionais respondem às seguintes perguntas: 

1. Quais são os cinco filmes com mais avaliações?
2. Qual gênero tem a maior média?
3. Qual país tem mais avaliações?
4. Pode apresentar resumo analítico de avaliações por filme?

Nesse último caso, a quantidade de avaliações é usada como aproximação para o número de filmes assistidos.

## 📜 Scripts disponíveis e ordem de uso

| Script | Quando usar | Responsabilidade |
| --- | --- | --- |
| `nginx_comandos.sh` | Primeiro, para a execução integrada recomendada | Sobe o Compose com PostgreSQL, três instâncias da aplicação e Nginx; cria o volume persistente se necessário e verifica a API pelo proxy. |
| `etl_comandos.sh` | Depois de `nginx_comandos.sh` | Aguarda as tabelas operacionais e executa `dw_movieflix.sql` para preparar a tabela fato e as visões analíticas. |
| `appweb_comandos.sh` | Alternativa à stack com Nginx | Cria/inicia um contêiner PostgreSQL e um contêiner Movieflix diretamente, sem Nginx. Também constrói e tenta publicar a imagem `mcosferreira/movieflix:1.0` no Docker Hub quando ela ainda não existe localmente. |

`appweb_comandos.sh` é um modo de execução separado, não uma etapa a ser executada antes do Compose: ambos usam nomes de contêiner PostgreSQL que podem conflitar.   
Use-o somente se quiser testar a aplicação diretamente, sem a topologia com Nginx.   
A publicação pelo script requer autenticação no Docker Hub.

Para verificar os serviços Compose:

```bash
docker compose --env-file movieflix.env -f compose.yaml ps
```

Para interromper a stack sem remover o volume de dados:

```bash
docker compose --env-file movieflix.env -f compose.yaml down
```

## 🔌 API e Swagger

O contexto base da aplicação é `/movieflix`. Com os serviços em execução, acesse:

- **Swagger UI:** [http://localhost:8080/movieflix/swagger-ui/index.html](http://localhost:8080/movieflix/swagger-ui/index.html)
- **Especificação OpenAPI em JSON:** [http://localhost:8080/movieflix/v3/api-docs](http://localhost:8080/movieflix/v3/api-docs)

As rotas REST incluem:

| Método | Rota | Descrição |
| --- | --- | --- |
| `GET` / `POST` | `/movieflix/api/filmes` | Listar e cadastrar filmes |
| `GET` | `/movieflix/api/filmes/alive` | Verificar disponibilidade da API |
| `GET` / `POST` | `/movieflix/api/usuarios` | Listar e cadastrar usuários |
| `GET` | `/movieflix/api/avaliacoes` | Listar avaliações |
| `POST` | `/movieflix/api/importacao/arquivos` | Importar os três CSVs |
| `GET` | `/movieflix/api/consultas/...` | Consultas por filme, gênero, faixa etária e país |

As avaliações são cadastradas pelo fluxo de importação e o controller de avaliações expõe consulta, mas não um endpoint para criar avaliações individualmente.

🟠 **Postman:** o arquivo [Movieflix.postman_collection.json](./Movieflix.postman_collection.json) contém as requisições para testar a API.

## 🗄️ Banco de dados

O serviço `db` do Compose usa PostgreSQL 16, cria o banco `movieflix` e persiste os arquivos no volume Docker `src_pgdata`.   
As tabelas operacionais `usuario`, `filme` e `avaliacao` são gerenciadas pelo Hibernate/JPA com `spring.jpa.hibernate.ddl-auto=update`.    
O script ETL adiciona a tabela fato e as visões do Data Mart.

As credenciais e a URL JDBC são configuradas por variáveis de ambiente em `movieflix.env`.    
No Compose, a aplicação usa o nome de serviço `db` para conectar ao PostgreSQL; o acesso local ao banco, quando necessário, é exposto na porta `5432`.

## ⚙️ CI/CD

O workflow `.github/workflows/ci-cd.yml` executa em pull requests e em pushes para `main`.    
Ele roda `mvn verify`, constrói a imagem Docker e faz um teste de disponibilidade; em pushes para `main`, autentica e publica as tags da imagem no Docker Hub.    
Configure os secrets `DOCKERHUB_USER` e `DOCKERHUB_TOKEN` no repositório GitHub para habilitar a publicação.

## 🎯 Relação com os objetivos da proposta

- **🐳 Ciclo de vida de contêineres:** Dockerfile multi-stage e serviços gerenciados pelo Compose.
- **🌐 Servidores e proxy:** Nginx encaminha as requisições e distribui tráfego entre as instâncias da aplicação.
- **🔄 CI/CD:** workflow do GitHub Actions para verificação, build, smoke test e publicação da imagem.
- **📊 Ecossistema de dados:** importação CSV, tabela fato no PostgreSQL e visões para o Data Mart.
- **📈 Consultas de negócio:** endpoints analíticos e consulta SQL de exemplo em `dw_movieflix.sql`.

Domínio/DNS e deploy em nuvem são opcionais na proposta e não estão configurados neste projeto, bem como, aspectos de segurança, autenticação, autorização, tratamento de erros, observabilidade, microsserviços, Circuit Breaker, processamento de eventos e mensageria.    
Estes tópicos podem ser explorados em versões futuras e não fazem parte do escopo desta entrega.

## 👨‍💻 Sobre o desenvolvimento

Responsável: Marcos Ferreira  
Github: [msferreira-prof](https://github.com/msferreira-prof)   
Projeto: https://github.com/msferreira-prof/movieflix.     
Branch: `main` 