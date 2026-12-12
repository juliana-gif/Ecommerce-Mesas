-- This file allow to write SQL commands that will be emitted in test and dev.
-- The commands are commented as their support depends of the database
-- insert into myentity (id, field) values(1, 'field-1');
-- insert into myentity (id, field) values(2, 'field-2');
-- insert into myentity (id, field) values(3, 'field-3');
-- alter sequence myentity_seq restart with 4;

-- Marcas (ids 1 a 4)
insert into marca (nome, paisOrigem) values ('Tramontina', 'Brasil');
insert into marca (nome, paisOrigem) values ('IKEA', 'Suécia');
insert into marca (nome, paisOrigem) values ('Etna', 'Brasil');
insert into marca (nome, paisOrigem) values ('Madesa', 'Brasil');
 
-- Cores (ids 1 a 4)
insert into cor (nome, codigoHexadecimal) values ('Preto', '#000000');
insert into cor (nome, codigoHexadecimal) values ('Branco', '#FFFFFF');
insert into cor (nome, codigoHexadecimal) values ('Marrom', '#8B4513');
insert into cor (nome, codigoHexadecimal) values ('Cinza', '#808080');
 
-- Materiais (ids 1 a 5)
insert into material (nome) values ('Metalon');
insert into material (nome) values ('Pinus');
insert into material (nome) values ('Aço carbono');
insert into material (nome) values ('Acrílico');
insert into material (nome) values ('MDF');
 
-- Fornecedores (ids 1 e 2): cada um com uma marca diferente (relacionamento 1:1)
-- Heranca JOINED: primeiro a linha em pessoa (nome, telefone, email), depois em fornecedor (mesmo id, cnpj, marca_id)
insert into pessoa (nome, telefone, email) values ('Móveis Brasil Ltda', '11999990001', 'contato@moveisbrasil.com');
insert into fornecedor (id, cnpj, marca_id) values (1, '12345678000190', 1);
insert into pessoa (nome, telefone, email) values ('Casa e Design S.A.', '11988880002', 'vendas@casadesign.com');
insert into fornecedor (id, cnpj, marca_id) values (2, '98765432000110', 2);
 
-- Mesas (ids 1 a 4)
-- tamanho e um enum salvo como numero (ORDINAL): 0 = PEQUENA, 1 = MEDIA, 2 = GRANDE
-- (se voce trocar o campo para @Enumerated(EnumType.STRING), use 'PEQUENA', 'MEDIA' e 'GRANDE')
insert into mesa (modelo, descricao, estoque, preco, tamanho, cor_id, marca_id, fornecedor_id, version) values ('Treliça', 'Mesa de jantar com estrutura em metalon treliçado', 10, 1899.90, 2, 1, 3, 1, 0);
insert into mesa (modelo, descricao, estoque, preco, tamanho, cor_id, marca_id, fornecedor_id, version) values ('Ripada', 'Mesa de centro em madeira pinus com ripas', 15, 649.90, 1, 3, 1, 1, 0);
insert into mesa (modelo, descricao, estoque, preco, tamanho, cor_id, marca_id, fornecedor_id, version) values ('Sextavada', 'Mesa lateral sextavada em aço carbono', 8, 459.00, 0, 4, 4, 2, 0);
insert into mesa (modelo, descricao, estoque, preco, tamanho, cor_id, marca_id, fornecedor_id, version) values ('Sinuosa', 'Mesa de apoio sinuosa em acrílico e MDF', 12, 389.50, 1, 2, 2, 2, 0);
 
-- N:N Mesa x Material (so depois de existirem mesas e materiais)
insert into mesa_material (mesa_id, material_id) values (1, 1);
insert into mesa_material (mesa_id, material_id) values (1, 2);
insert into mesa_material (mesa_id, material_id) values (2, 2);
insert into mesa_material (mesa_id, material_id) values (3, 3);
insert into mesa_material (mesa_id, material_id) values (4, 4);
insert into mesa_material (mesa_id, material_id) values (4, 5);
-- Usuarios (etapa 2)
-- Pessoa deixou de ser abstrata: o administrador e so uma linha em pessoa (id 3)
-- O cliente e pessoa + cliente (id 4), heranca JOINED igual ao fornecedor
-- Senhas (hash BCrypt custo 12): admin -> admin123 | cliente -> cliente123
insert into pessoa (nome, telefone, email) values ('Administrador da Loja', '63999990000', 'admin@mesas.com');
insert into pessoa (nome, telefone, email) values ('Maria Cliente', '63988887777', 'maria@email.com');
insert into cliente (id, cpf, dataNascimento) values (4, '12345678909', '1998-04-15');

insert into usuario (login, senha, id_pessoa) values ('admin@mesas.com', '$2a$12$qE.2XSnHqhXOliW2jNf4luhK2E7NfmlCdjxGmR/OCKDQSdT5PiUpm', 3);
insert into usuario (login, senha, id_pessoa) values ('maria@email.com', '$2a$12$Frf4DMI6Gq6IdsJrlN1QOO1K0ocK5B7Wp3gqYvMahGRyLejWFA/Te', 4);

-- perfis: 1 = ADM, 2 = CLIENTE
insert into usuario_perfil (id_usuario, id_perfil) values (1, 1);
insert into usuario_perfil (id_usuario, id_perfil) values (2, 2);

-- Enderecos (etapa 3): a Maria (pessoa 4) ja comeca com um endereco
insert into endereco (logradouro, numero, complemento, bairro, cidade, estado, cep, id_pessoa) values ('Quadra 104 Norte, Rua NE 5', '12', 'Apto 302', 'Plano Diretor Norte', 'Palmas', 'TO', '77006020', 4);

-- Lista de desejos (etapa 4): a Maria (cliente 4) ja deseja as mesas 1 e 3
insert into lista_desejo (cliente_id, mesa_id) values (4, 1);
insert into lista_desejo (cliente_id, mesa_id) values (4, 3);

-- Pedidos (etapa 5): a Maria (usuario 2) ja tem uma compra paga no historico
insert into pedido (numero, dataPedido, valorTotal, status, enderecoEntrega, id_usuario) values ('PED-HISTORICO01', '2026-11-20 14:30:00', 649.90, 'PAGO', 'Quadra 104 Norte, Rua NE 5, 12 - Apto 302 - Plano Diretor Norte, Palmas/TO - CEP 77006020', 2);
insert into ItemPedido (quantidade, valorUnitario, id_pedido, id_mesa) values (1, 649.90, 1, 2);
insert into pagamento (valor, dataPagamento, forma, status, id_pedido) values (649.90, '2026-11-20 14:35:00', 'PIX', 'APROVADO', 1);
