# Lode Manutenções

Teste técnico para Desenvolvedor Júnior (Java/Vue.js): um sistema simples para gerenciar equipamentos de poços artesianos.

- `server/`: backend em Java 17 com Spring Boot, JPA e PostgreSQL
- `interface/`: frontend em Vue 3 com Vite

## Como rodar

Precisa de JDK 17, Node 20.19+ (ou 22.12+) e Docker. Se não tiver Docker, dá para usar um PostgreSQL próprio, é só preencher o `.env` com os dados dele.

**1. Banco de dados**

```bash
cd server
cp .env.example .env
docker compose up -d
```

**2. Backend** (porta 8080), ainda dentro de `server/`:

```bash
./mvnw spring-boot:run
```

No Windows (PowerShell): `.\mvnw.cmd spring-boot:run`. O comando precisa rodar de dentro de `server/`, porque é de lá que ele lê o `.env`. A tabela é criada sozinha na primeira vez.

**3. Frontend** (porta 5173), em outro terminal:

```bash
cd interface
npm install
npm run dev
```

Depois é só abrir http://localhost:5173. A tela começa vazia, então cadastre alguns equipamentos pelo formulário para ver as cores e o filtro. Cada card tem um seletor para trocar o status e botões para editar e apagar.

## Endpoints

- `POST /equipamentos`: cadastra
- `GET /equipamentos`: lista
- `GET /equipamentos/{id}`: busca um
- `PUT /equipamentos/{id}`: atualiza todos os campos
- `PATCH /equipamentos/{id}/status`: troca só o status
- `DELETE /equipamentos/{id}`: apaga

Exemplo de corpo para `POST` e `PUT`:

```json
{ "nome": "Bomba 1", "tipo": "Bomba", "dataInstalacao": "2020-05-10", "status": "OPERACIONAL" }
```

Os status possíveis são `OPERACIONAL`, `MANUTENCAO_NECESSARIA` e `CRITICO`. Dado inválido devolve 400 e id que não existe devolve 404.

## Decisões

- O `status` é um enum, e o `tipo` é texto livre, porque os exemplos do enunciado são só exemplos.
- Se o cadastro vier sem status, o equipamento começa como `OPERACIONAL`.
- Nome e tipo não podem ficar vazios, e a data de instalação não pode estar no futuro. Essas regras ficam no service, e não na entidade, então dá para testá-las sem subir o Spring.
- O controller só cuida do HTTP, e a entrada e a saída da API usam DTOs.
- O CORS aceita só o endereço do front, que vem da variável `FRONTEND_URL` do `.env`.

## Testes

Os testes são do backend, com JUnit e Mockito. Cobrem o cadastro sem nome e a troca de status, que são os dois pedidos no enunciado, além das outras regras do service e dos códigos de resposta do controller.

```bash
cd server
./mvnw test
```

O teste `ManutencaoApplicationTests` sobe a aplicação inteira, então o banco do passo 1 precisa estar rodando. O front não tem testes automatizados, eu o verifiquei na mão.
