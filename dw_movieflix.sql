-- DATA WAREHOUSE: tabela fato com dados tratados
CREATE TABLE IF NOT EXISTS fato_avaliacoes (
    id_avaliacao BIGINT PRIMARY KEY,
    usuario TEXT,
    filme TEXT,
    nota NUMERIC(10,2),
    data DATE
);

ALTER TABLE fato_avaliacoes
    ALTER COLUMN id_avaliacao TYPE BIGINT;

-- DATA MART: visões analíticas
CREATE OR REPLACE VIEW mart_avaliacoes_por_filme AS
SELECT filme,
       COUNT(*)  AS avaliacoes,
       SUM(nota) AS nota_total,
       AVG(nota) AS nota_media
FROM fato_avaliacoes
GROUP BY filme;

CREATE OR REPLACE VIEW mart_top_10_filmes_por_genero AS
WITH ranking AS (
    SELECT f.genero,
           f.id AS filme_id,
           f.titulo,
           AVG(a.nota) AS nota_media,
           COUNT(a.id) AS quantidade_avaliacoes,
           ROW_NUMBER() OVER (
               PARTITION BY f.genero
               ORDER BY AVG(a.nota) DESC, COUNT(a.id) DESC, f.titulo
           ) AS posicao
    FROM filme f
    JOIN avaliacao a ON a.filme_id = f.id
    WHERE f.genero IS NOT NULL
      AND a.nota IS NOT NULL
    GROUP BY f.genero, f.id, f.titulo
)
SELECT genero,
       filme_id,
       titulo,
       ROUND(nota_media, 2) AS nota_media,
       quantidade_avaliacoes,
       posicao
FROM ranking
WHERE posicao <= 10;

CREATE OR REPLACE VIEW mart_nota_media_por_faixa_etaria AS
WITH avaliacao_por_faixa AS (
    SELECT CASE
               WHEN u.idade BETWEEN 0 AND 17 THEN '0-17'
               WHEN u.idade BETWEEN 18 AND 25 THEN '18-25'
               WHEN u.idade BETWEEN 26 AND 35 THEN '26-35'
               WHEN u.idade BETWEEN 36 AND 50 THEN '36-50'
               WHEN u.idade >= 51 THEN '51+'
           END AS faixa_etaria,
           a.nota
    FROM usuario u
    JOIN avaliacao a ON a.usuario_id = u.id
    WHERE u.idade IS NOT NULL
      AND a.nota IS NOT NULL
)
SELECT faixa_etaria,
       ROUND(AVG(nota), 2) AS nota_media,
       COUNT(*) AS quantidade_avaliacoes
FROM avaliacao_por_faixa
WHERE faixa_etaria IS NOT NULL
GROUP BY faixa_etaria;

CREATE OR REPLACE VIEW mart_avaliacoes_por_pais AS
SELECT u.pais,
       COUNT(a.id) AS quantidade_avaliacoes
FROM usuario u
JOIN avaliacao a ON a.usuario_id = u.id
WHERE u.pais IS NOT NULL
  AND a.nota IS NOT NULL
GROUP BY u.pais;

-- Consulta analítica
SELECT * 
FROM mart_avaliacoes_por_filme 
ORDER BY nota_total DESC;
