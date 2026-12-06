<%@ page contentType="text/html; charset=UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html><html lang="pt-BR"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>LabReserva</title>
<style>

:root{--ink:#1e2a44;--muted:#5b6576;--primary:#3157d5;--primary-dark:#223ea3;--line:#1f2937;--panel:#f8f8f8;--surface:#ffffff;--bg:#ececec;--success-bg:#e5f3ea;--success:#0b5d2a;--warn-bg:#fff0c7;--warn:#7a5600;--danger-bg:#f7dddd;--danger:#8b1e1e}
*{box-sizing:border-box}
html{background:var(--bg)}
body{margin:0;background:var(--bg);color:var(--ink);font:14px/1.5 "Inter",system-ui,-apple-system,BlinkMacSystemFont,"Segoe UI",sans-serif;letter-spacing:.01em}
body:before{content:"";position:fixed;inset:0;background-image:radial-gradient(#d7d7d7 0.6px, transparent 0.6px);background-size:12px 12px;opacity:.45;pointer-events:none}
header,main,footer{position:relative;z-index:1}
header{background:#f7f7f7;color:var(--ink);padding:18px max(20px,calc((100vw - 1220px)/2));display:grid;grid-template-columns:auto 1fr auto;align-items:center;gap:18px;border-bottom:2px solid var(--line)}
header strong{display:flex;align-items:flex-start;flex-direction:column;gap:6px;font-size:30px;line-height:1;font-weight:800;letter-spacing:.03em;text-transform:uppercase;padding-right:28px;border-right:2px solid var(--line)}
header strong:before{content:"Lab systems for react";order:2;font-size:9px;font-weight:600;letter-spacing:.22em;text-transform:uppercase;color:var(--muted);margin-top:4px}
nav{display:flex;gap:8px;flex-wrap:wrap;align-items:center}
header nav{flex:1;padding-left:4px}
header a, .navlink{color:var(--ink);text-decoration:none;padding:9px 12px;border:1.5px solid var(--line);background:#fff;text-transform:uppercase;font-size:11px;letter-spacing:.12em;font-weight:700;display:inline-flex;align-items:center;min-height:38px}
header a:hover,.navlink:hover{background:#eef2ff}
header form{margin:0}
input,select,textarea,button{font:inherit;padding:11px 12px;border:1.5px solid var(--line);border-radius:0;color:var(--ink);background:#fff;box-shadow:3px 3px 0 #d9d9d9}
input,select,textarea{width:100%}
input:focus,select:focus,textarea:focus{outline:none;box-shadow:0 0 0 2px #c7d2fe, 3px 3px 0 #d9d9d9;border-color:var(--primary)}
button{background:var(--primary);color:#fff;cursor:pointer;font-weight:800;text-transform:uppercase;letter-spacing:.11em;min-height:40px;padding:10px 14px}
button:hover{background:var(--primary-dark)}
button[value=recusar],form[action$="minhas-reservas"] button{background:#a33844}
main{background:var(--surface);margin:24px auto;padding:24px;width:min(95%,1220px);border:2px solid var(--line);box-shadow:8px 8px 0 #d9d9d9;min-height:300px}
main:before{content:"";position:absolute;inset:0;background-image:linear-gradient(to right, rgba(0,0,0,.03) 1px, transparent 1px),linear-gradient(to bottom, rgba(0,0,0,.03) 1px, transparent 1px);background-size:22px 22px;opacity:.35;pointer-events:none}
main>*{position:relative;z-index:1}
h1{font-size:30px;letter-spacing:.02em;margin:0 0 14px;text-transform:uppercase}
h2{font-size:17px;margin:24px 0 10px;text-transform:uppercase;letter-spacing:.08em}
a{color:var(--primary);font-weight:700}
label{display:grid;gap:6px;font-weight:700;margin:14px 0;max-width:540px;text-transform:uppercase;font-size:11px;letter-spacing:.09em}
.check{display:flex;align-items:center;gap:10px;font-weight:600;font-size:12px}
.check input{width:auto;box-shadow:none}
.scroll{overflow:auto;border:2px solid var(--line);margin-top:18px;background:#fff}
table{border-collapse:collapse;width:100%;white-space:nowrap;background:#fff}
th,td{padding:12px 14px;border-bottom:1px solid #bfc7d2;border-right:1px solid #cfd5dd;text-align:left}
tr > *:last-child{border-right:0}
thead th{background:#f1f1f1;color:#404b5a;font-size:11px;text-transform:uppercase;letter-spacing:.13em;border-bottom:2px solid var(--line)}
tbody tr:hover{background:#f7faff}
.PENDENTE{background:var(--warn-bg);color:var(--warn);font-weight:700}
.CONFIRMADA{background:var(--success-bg);color:var(--success);font-weight:700}
.Livre{color:#6b7280}
.error,.success{padding:14px 18px;border:2px solid var(--line)}
.error{color:var(--danger);background:var(--danger-bg)}
.success{color:var(--success);background:var(--success-bg)}
.subtitle{color:var(--muted);margin-top:-4px;margin-bottom:22px;font-size:13px;max-width:70ch}
.login{max-width:520px;margin:6vh auto;min-height:0}
.login button{width:100%;margin-top:12px}
.metrics{display:grid;grid-template-columns:repeat(auto-fit,minmax(180px,1fr));gap:16px}
.metrics p{background:#f3f5f9;border:2px solid var(--line);padding:16px;margin:0;color:#475569;box-shadow:4px 4px 0 #d9d9d9;text-transform:uppercase;font-size:11px;letter-spacing:.08em}
.metrics strong{display:block;font-size:24px;color:var(--ink);margin-top:6px;letter-spacing:0;text-transform:none}
main ul:not(.error){padding:0;list-style:none;border:2px solid var(--line);background:#fff}
main ul:not(.error) li{padding:12px 15px;border-bottom:1px solid #cfd5dd}
main ul:not(.error) li:last-child{border-bottom:0}
footer{text-align:center;color:var(--muted);font-size:12px;padding:0 20px 28px;text-transform:uppercase;letter-spacing:.16em}
@media(max-width:860px){header{grid-template-columns:1fr;align-items:stretch}header strong{border-right:0;border-bottom:2px solid var(--line);padding:0 0 12px}header nav{padding-left:0}main{padding:18px}}
@media(max-width:640px){main{margin:16px auto}th,td{padding:9px}header a{padding:7px 10px;min-height:34px}h1{font-size:24px}}

</style>
<header><strong>LabReserva</strong><c:if test="${not empty usuario}"><nav><a href="${pageContext.request.contextPath}/agenda">Agenda</a><a href="${pageContext.request.contextPath}/reservas/nova">Nova reserva</a><a href="${pageContext.request.contextPath}/minhas-reservas">Minhas reservas</a><c:if test="${usuario.perfil eq 'ADMIN'}"><a href="${pageContext.request.contextPath}/admin/pendentes">Pendentes</a><a href="${pageContext.request.contextPath}/admin/laboratorios">Laboratórios</a><a href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a></c:if></nav><form method="post" action="${pageContext.request.contextPath}/logout"><button>Sair</button></form></c:if></header>
<main>
<c:if test="${not empty sucesso}"><p class="success" role="status"><c:out value="${sucesso}"/></p></c:if>
<c:if test="${not empty erro}"><ul class="error" role="alert"><c:forEach var="mensagem" items="${erro}"><li><c:out value="${mensagem}"/></li></c:forEach></ul></c:if>
<c:choose><c:when test="${tela eq 'login'}"><h1>Entrar</h1><form method="post" action="${pageContext.request.contextPath}/login"><label>E-mail<input name="email" type="email" required value="<c:out value="${empty param.email ? email : param.email}"/>"></label><label>Senha<input name="senha" type="password" required></label><label class="check"><input name="lembrar" type="checkbox">Lembrar meu e-mail</label><button>Entrar</button></form></c:when>
<c:when test="${tela eq 'agenda'}"><h1>Agenda semanal</h1><form method="get"><label>Laboratório<select name="lab"><c:forEach var="l" items="${labs}"><option value="${l.id}" ${lab eq l.id ? 'selected' : ''}><c:out value="${l.codigo}"/> · <c:out value="${l.nome}"/></option></c:forEach></select></label><button>Consultar</button></form><nav><a href="${pageContext.request.contextPath}/agenda?lab=${lab}&amp;data=${anterior}">Semana anterior</a><a href="${pageContext.request.contextPath}/agenda?lab=${lab}&amp;data=${proxima}">Próxima semana</a></nav><div class="scroll"><table><thead><tr><th>Hora</th><c:forEach var="dia" items="${dias}"><th><c:out value="${dia}"/></th></c:forEach></tr></thead><tbody><c:forEach var="linha" items="${linhas}"><tr><th><c:out value="${linha.hora}"/></th><c:forEach var="estado" items="${linha.celulas}"><td class="${estado}"><c:out value="${estado}"/></td></c:forEach></tr></c:forEach></tbody></table></div></c:when>
<c:when test="${tela eq 'nova'}"><h1>Nova reserva</h1><form method="post" action="${pageContext.request.contextPath}/reservas/nova"><label>Laboratório<select name="lab"><c:forEach var="l" items="${labs}"><option value="${l.id}" ${param.lab eq l.id ? 'selected' : ''}><c:out value="${l.codigo}"/> · <c:out value="${l.nome}"/></option></c:forEach></select></label>
<label>Data<input type="date" name="data" required value="<c:out value="${param.data}"/>"></label>
<label>Início<input type="time" step="3600" name="inicio" required value="<c:out value="${param.inicio}"/>"></label>
<label>Fim<input type="time" step="3600" name="fim" required value="<c:out value="${param.fim}"/>"></label>
<label>Participantes<input type="number" min="1" name="participantes" required value="<c:out value="${param.participantes}"/>"></label>
<label>Finalidade<textarea minlength="5" maxlength="200" name="finalidade" required><c:out value="${param.finalidade}"/></textarea></label>
<c:choose><c:when test="${usuario.perfil eq 'ALUNO'}"><input type="hidden" name="semanas" value="1"></c:when><c:otherwise><label>Semanas (1 para reserva avulsa)<input type="number" min="1" max="8" name="semanas" required value="<c:out value="${empty param.semanas ? 1 : param.semanas}"/>"></label></c:otherwise></c:choose><button>Reservar</button></form></c:when>
<c:when test="${tela eq 'laboratorios'}"><h1>Laboratórios</h1><form method="post" action="${pageContext.request.contextPath}/admin/laboratorios"><input type="hidden" name="id" value="<c:out value="${not empty param.id ? param.id : 0}"/>">
<label>Código<input name="codigo" required value="<c:out value="${pageContext.request.method eq 'POST' ? param.codigo : edicao.codigo}"/>"></label>
<label>Nome<input name="nome" required value="<c:out value="${pageContext.request.method eq 'POST' ? param.nome : edicao.nome}"/>"></label>
<label>Capacidade<input type="number" min="1" name="capacidade" required value="<c:out value="${pageContext.request.method eq 'POST' ? param.capacidade : edicao.capacidade}"/>"></label>
<label>Recursos<input name="recursos" value="<c:out value="${pageContext.request.method eq 'POST' ? param.recursos : edicao.recursos}"/>"></label>
<label class="check"><input type="checkbox" name="ativo" ${(pageContext.request.method eq 'POST' ? not empty param.ativo : empty edicao or edicao.ativo) ? 'checked' : ''}>Ativo</label><button>Salvar</button></form>
<a href="${pageContext.request.contextPath}/admin/laboratorios">Novo laboratório</a>
<ul><c:forEach var="l" items="${labs}"><li><a href="${pageContext.request.contextPath}/admin/laboratorios?id=${l.id}"><c:out value="${l.codigo}"/> · <c:out value="${l.nome}"/></a> ${l.ativo ? '(ativo)' : '(inativo)'}</li></c:forEach></ul></c:when>
<c:when test="${tela eq 'dashboard'}"><h1>Dashboard</h1><p>Usuários on-line <strong><c:out value="${dashboard.online}"/></strong></p><p>Horário de maior procura <strong><c:out value="${dashboard.horarioPico}"/></strong></p><h2>Ocupação semanal</h2><ul><c:forEach var="m" items="${dashboard.ocupacao}"><li><c:out value="${m.nome}"/> · <c:out value="${m.valor}"/>%</li></c:forEach></ul><h2>Reservas por status</h2><ul><c:forEach var="m" items="${dashboard.status}"><li><c:out value="${m.nome}"/> · <c:out value="${m.valor}"/></li></c:forEach></ul><h2>Laboratórios mais usados</h2><ul><c:forEach var="m" items="${dashboard.maisUsados}"><li><c:out value="${m.nome}"/> · <c:out value="${m.valor}"/></li></c:forEach></ul></c:when>
<c:when test="${tela eq 'minhas'}"><h1>Minhas reservas</h1><c:if test="${empty reservas}"><p>Nenhuma reserva encontrada.</p></c:if><div class="scroll"><table><thead><tr><th>ID</th><th>Lab.</th><th>Data</th><th>Horário</th><th>Finalidade</th><th>Status</th><th>Ações</th></tr></thead><tbody><c:forEach var="item" items="${reservas}"><tr><td><c:out value="${item.reserva.id}"/></td><td><c:out value="${item.reserva.pedido.laboratorioId}"/></td><td><c:out value="${item.reserva.pedido.data}"/></td><td><c:out value="${item.reserva.pedido.inicio}"/>–<c:out value="${item.reserva.pedido.fim}"/></td><td><c:out value="${item.reserva.pedido.finalidade}"/></td><td><c:out value="${item.reserva.status}"/></td><td><c:if test="${item.cancelar}"><form method="post" action="${pageContext.request.contextPath}/minhas-reservas"><input type="hidden" name="id" value="${item.reserva.id}"><button>Cancelar</button></form></c:if></td></tr></c:forEach></tbody></table></div></c:when>
<c:when test="${tela eq 'pendentes'}"><h1>Solicitações pendentes</h1><c:if test="${empty reservas}"><p>Nenhuma reserva encontrada.</p></c:if><div class="scroll"><table><thead><tr><th>ID</th><th>Lab.</th><th>Data</th><th>Horário</th><th>Finalidade</th><th>Status</th><th>Ações</th></tr></thead><tbody><c:forEach var="item" items="${reservas}"><tr><td><c:out value="${item.reserva.id}"/></td><td><c:out value="${item.reserva.pedido.laboratorioId}"/></td><td><c:out value="${item.reserva.pedido.data}"/></td><td><c:out value="${item.reserva.pedido.inicio}"/>–<c:out value="${item.reserva.pedido.fim}"/></td><td><c:out value="${item.reserva.pedido.finalidade}"/></td><td><c:out value="${item.reserva.status}"/></td><td><form method="post" action="${pageContext.request.contextPath}/admin/pendentes"><input type="hidden" name="id" value="${item.reserva.id}"><button name="acao" value="aprovar">Aprovar</button><button name="acao" value="recusar">Recusar</button></form></td></tr></c:forEach></tbody></table></div></c:when></c:choose>
</main></html>
