# Sobre o projeto

## Tecnologias

## Como executar

## Arquitetura

O filtro de encoding aplica UTF-8. A auditoria vem em seguida para registrar também bloqueios dos filtros posteriores. A autenticação consulta a sessão existente. A autorização verifica o perfil das rotas administrativas depois da autenticação. O listener registra a conexão na subida e mantém o contador de sessões.

A aplicação web usa o pool JNDI. Cada operação fecha a conexão e uma falha dentro de uma transação aciona rollback. O importador roda em um processo independente e usa DriverManager com configurações do ambiente.

A sessão guarda o perfil autenticado e expira em 30 minutos. O último laboratório e o e-mail escolhido para lembrança ficam em cookies de 30 dias, pois são preferências que devem persistir entre sessões.

## API e Postman

Importe a coleção e o ambiente em `postman/`. Selecione o ambiente, ajuste `baseUrl` e execute a coleção em ordem no Collection Runner com o armazenamento de cookies habilitado. Use uma base inicializada pelo script e sem os dados deixados por uma execução anterior. Comece com o cookie de sessão limpo. O teste troca de perfil por login e logout e valida respostas de sucesso e os erros 400, 401, 403, 404, 409 e 422.

### Verificação local

A coleção foi executada no Newman contra Tomcat 11.0.15 e MySQL 8, com 26 requisições e 38 verificações aprovadas. [Resultado da execução](postman/resultado-newman.png).

Também foram verificados o conflito entre duas reservas simultâneas, a ausência de inserções parciais quando uma recorrência falha, e a continuação da importação após uma linha inválida.

## Telas

## Autores
Leonardo Martins e Eduardo Rafael
