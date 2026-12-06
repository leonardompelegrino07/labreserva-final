CREATE DATABASE IF NOT EXISTS labreserva CHARACTER SET utf8mb4;
USE labreserva;

CREATE TABLE usuarios (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  nome VARCHAR(120) NOT NULL,
  email VARCHAR(254) NOT NULL UNIQUE,
  senha_hash VARCHAR(255) NOT NULL,
  perfil ENUM('ALUNO','PROFESSOR','ADMIN') NOT NULL
);

CREATE TABLE laboratorios (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  codigo VARCHAR(20) NOT NULL UNIQUE,
  nome VARCHAR(120) NOT NULL,
  capacidade INT NOT NULL CHECK (capacidade > 0),
  recursos VARCHAR(500) NOT NULL,
  ativo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE reservas (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  laboratorio_id BIGINT NOT NULL,
  usuario_id BIGINT NOT NULL,
  data DATE NOT NULL,
  hora_inicio TIME NOT NULL,
  hora_fim TIME NOT NULL,
  participantes INT NOT NULL CHECK (participantes > 0),
  finalidade VARCHAR(200) NOT NULL,
  status ENUM('PENDENTE','CONFIRMADA','RECUSADA','CANCELADA') NOT NULL,
  criada_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  grupo_recorrencia CHAR(36),
  FOREIGN KEY (laboratorio_id) REFERENCES laboratorios(id),
  FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
  CHECK (hora_inicio < hora_fim),
  INDEX faixa (laboratorio_id,data,status,hora_inicio,hora_fim),
  INDEX reservas_usuario (usuario_id,data,status)
);

INSERT INTO laboratorios (codigo,nome,capacidade,recursos,ativo) VALUES
('LAB01','Programação',30,'Computadores',TRUE),
('LAB02','Redes',24,'Switches e roteadores',TRUE),
('LAB03','Multimídia',20,'Projetor',TRUE),
('LAB04','Manutenção',16,'Bancadas',FALSE);

INSERT INTO usuarios (nome,email,senha_hash,perfil) VALUES
('Administrador','admin@labreserva.test','D580152250D8E684E03EAD7C4AB58A95:FE146DAC7F946607BA9C3CD1A29CAE4D1196C294D9620227B4DAF8938B217B66','ADMIN'),
('Professora Ana','ana@labreserva.test','26A7E760E6D3AFFFB4240B3D6720A556:E959FFE9E81F170D3174B32AE80B83C6F3D1514204FAA343F225E16528796FFC','PROFESSOR'),
('Professor Bruno','bruno@labreserva.test','D53135CBF012DB8FA049AECEB76D54D4:A3BF46779A0BE9EE48EACA881EF3249F4B3E8B9FD253126927DB8CDFCDD9BF85','PROFESSOR'),
('Aluna Carla','carla@labreserva.test','C91BBA2709DDD02604A43F632DBD7103:7A9CFCF8277A1552481669E41759B74FBDDC6BAEC3D1F92B3A0457A0F2467E7E','ALUNO'),
('Aluno Daniel','daniel@labreserva.test','D88D7031F49DB53D737422AA50CD0685:C53BE6D0A19CDBA42F3F0C6B0CE52164CC1CB8AA1F1742A79D4F83A794B6843C','ALUNO'),
('Aluna Elisa','elisa@labreserva.test','82234C809F188C055E0D2AFD3152F627:80270682362B98BF9912E9A58572B523A16FD07927DAFE537B40E86C5012DDDA','ALUNO');

SET @segunda = DATE_SUB(CURRENT_DATE(), INTERVAL WEEKDAY(CURRENT_DATE()) DAY);
INSERT INTO reservas (laboratorio_id,usuario_id,data,hora_inicio,hora_fim,participantes,finalidade,status) VALUES
(1,4,@segunda - INTERVAL 7 DAY,'09:00','10:00',12,'Exercicios de Java','CONFIRMADA'),
(1,5,@segunda - INTERVAL 7 DAY,'10:00','11:00',8,'Pratica de laboratorio','RECUSADA'),
(2,6,@segunda - INTERVAL 7 DAY,'11:00','12:00',6,'Pratica de redes','CANCELADA'),
(2,5,@segunda - INTERVAL 7 DAY,'12:00','13:00',8,'Pedido antigo','PENDENTE'),
(1,4,@segunda + INTERVAL 7 DAY,'09:00','10:00',12,'Aula de desenvolvimento','PENDENTE'),
(2,2,@segunda + INTERVAL 7 DAY,'10:00','12:00',15,'Aula de redes','CONFIRMADA'),
(3,5,@segunda + INTERVAL 8 DAY,'11:00','12:00',6,'Edicao de video','RECUSADA'),
(3,6,@segunda + INTERVAL 9 DAY,'12:00','13:00',7,'Teste de projetor','CANCELADA');