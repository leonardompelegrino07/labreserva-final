# Sobre o projeto

## Tecnologias

## Como executar

## Arquitetura

O filtro de encoding aplica UTF-8. A auditoria vem em seguida para registrar também bloqueios dos filtros posteriores. A autenticação consulta a sessão existente. A autorização verifica o perfil das rotas administrativas depois da autenticação. O listener registra a conexão na subida e mantém o contador de sessões.

A aplicação web usa o pool JNDI. Cada operação fecha a conexão e uma falha dentro de uma transação aciona rollback. O importador roda em um processo independente e usa DriverManager com configurações do ambiente.

A sessão guarda o perfil autenticado e expira em 30 minutos. O último laboratório e o e-mail escolhido para lembrança ficam em cookies de 30 dias, pois são preferências que devem persistir entre sessões.

## API e Postman

## Telas

## Autores

