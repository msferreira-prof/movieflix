# 1) Data Warehouse em contêiner
docker run -d --name dw -p 5432:5432 \
  -e POSTGRES_USER=dw -e POSTGRES_PASSWORD=dw -e POSTGRES_DB=dw postgres:16
docker cp dw.sql dw:/dw.sql
docker exec -it dw psql -U dw -d dw -f /dw.sql

# 2) Driver JDBC (uma vez só)
curl -L -o postgresql.jar https://jdbc.postgresql.org/download/postgresql-42.7.4.jar

# 3) Rodar o ETL
java EtlVendas.java --dry-run                    # só Extract + Transform
java -cp postgresql.jar EtlVendas.java           # Extract + Transform + Load

# 4) Consultar o Data Mart
docker exec -it dw psql -U dw -d dw -c "SELECT * FROM mart_vendas_por_produto;"