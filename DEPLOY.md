# iFocus — Guia de produção

Backend Spring Boot (Java 17) + **H2 em arquivo persistente** + app React Native/Expo (APK via EAS).
Sem PostgreSQL, sem Firebase, sem serviços externos de banco.

```
 Celulares (APK)  ──HTTPS──►  Fly.io (TLS + proxy)  ──►  Spring Boot  ──►  H2 (arquivo no volume /data)
                                                                      └──►  backups .zip (/data/backups)
```

> **Regra de ouro:** com H2 em arquivo o backend deve rodar em **UMA única máquina**.
> Nunca execute `fly scale count 2` (ou equivalente em outra hospedagem): cada máquina teria o
> seu próprio banco e os dados se dividiriam.

---

## 0. Antes de publicar

1. **Rode os testes do backend** (eu não consegui executá-los no ambiente em que preparei estes arquivos):
   ```bash
   cd Back
   ./mvnw test            # Windows: mvnw.cmd test
   ```
   Se algum teste falhar, **não publique** e me envie a saída.
2. Escolha um **nome único** para o app (ele vira a URL `https://NOME.fly.dev`). Ex.: `ifocus-api-joao`.

> Os comandos abaixo são para bash. No Windows use **Git Bash** (vem com o Git) ou **WSL**.

---

## 1. Publicar o backend (Fly.io)

O projeto traz `Back/Dockerfile`, `Back/docker-entrypoint.sh` e `Back/fly.toml`.
O Fly.io cobra por uso (máquina + volume); **consulte https://fly.io/pricing antes de criar a conta** e não presuma gratuidade.
O volume é a parte persistente (a documentação do Fly lista a partir de US$ 0,15/GB/mês).

```bash
# 1) Instalar e entrar
#    https://fly.io/docs/flyctl/install/
fly auth login

cd Back

# 2) Editar fly.toml: troque  app = "ifocus-api-TROQUE-ESTE-NOME"  pelo seu nome único
fly apps create SEU-NOME

# 3) Criar o volume persistente (MESMA região do fly.toml; 1 GB é muito para este projeto)
fly volumes create ifocus_data --region gru --size 1

# 4) Segredos (nunca vão para o Git)
#    Gerar o segredo JWT:
#      Linux/Git Bash:  openssl rand -base64 48
#      PowerShell:      $b = New-Object byte[] 48; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
fly secrets set \
  IFOCUS_JWT_SECRET="COLE_AQUI_O_SEGREDO_GERADO" \
  IFOCUS_ADMIN_LOGIN="admin" \
  IFOCUS_ADMIN_PASSWORD="UMA_SENHA_FORTE_SUA"

# 5) Publicar — --ha=false é OBRIGATÓRIO (senão o Fly cria 2 máquinas)
fly deploy --ha=false

# 6) Conferir
fly status          # deve mostrar 1 máquina "started" e 1 volume
fly logs            # procure: "Verificacoes de producao OK" e "Started IfocusApplication"
curl https://SEU-NOME.fly.dev/ping     # → Servidor online
```

Se `region gru` não existir na sua conta, veja `fly platform regions`, use outra e altere `primary_region` no `fly.toml`.

**Memória:** o `fly.toml` usa 1 GB. Spring Boot + Hibernate costuma ficar apertado abaixo de 512 MB; não use 256 MB.

### O que o backend se recusa a fazer em produção
Com `SPRING_PROFILES_ACTIVE=prod` (já definido no Dockerfile) a aplicação **não inicia** se:
- `IFOCUS_JWT_SECRET` estiver ausente, tiver menos de 32 caracteres ou for a chave de teste;
- o banco não for `jdbc:h2:file:` (ou seja, se fosse em memória);
- `IFOCUS_DDL_AUTO` for `create`/`create-drop` (apagaria as tabelas).

### Outras hospedagens
O `Dockerfile` é portável (Railway, Render, VPS com Docker...). Requisitos: **volume persistente montado em `/data`**,
**uma única instância**, as mesmas variáveis de ambiente do §4, e o health check em `GET /ping`.
O backend lê a variável `PORT` quando a plataforma a define. Não deixe de testar a persistência (§7-D) em qualquer provedor.

---

## 2. Banco de dados persistente

| Item | Valor |
|---|---|
| Tipo | H2 em **arquivo** (`jdbc:h2:file:/data/ifocus`) |
| Arquivo | `/data/ifocus.mv.db` no volume `ifocus_data` |
| Esquema | `ddl-auto=update`: cria/ajusta tabelas **sem apagar dados** |
| Console web do H2 | **Sempre desligado** em produção |
| Senhas de usuários | BCrypt (nunca em texto puro) |

Os dados sobrevivem a reinício, a `fly deploy` e a queda da máquina, porque ficam no **volume**, não na imagem.
Conferir:
```bash
fly ssh console -C "ls -la /data"        # deve listar ifocus.mv.db
```

**Senha do banco (opcional):** por padrão o usuário `sa` não tem senha, mas o arquivo só existe dentro do volume privado e
não há console nem porta do H2 exposta. Se quiser definir `IFOCUS_DB_PASSWORD`, faça-o **antes do primeiro deploy**
e guarde-a em um gerenciador de senhas. Ela não pode ser adicionada depois sem recriar o banco, e se for perdida o
arquivo não abre mais.

### Já tenho um banco local (`Back/data/ifocus.mv.db`)?
O ZIP que recebi não continha pasta `data/`, então não havia nada para migrar. Se você tiver um banco no notebook
e quiser levá-lo (o H2 é da mesma versão, pois vem do mesmo `pom.xml`):
```bash
fly ssh sftp shell
> put data/ifocus.mv.db /data/ifocus-importado.mv.db
> exit
```
Depois, no `fly.toml`, troque `IFOCUS_DB_PATH = "/data/ifocus"` por `"/data/ifocus-importado"` e rode `fly deploy --ha=false`.
O banco antigo vazio continua no volume, intocado.

---

## 3. Variáveis de ambiente

Modelo em `Back/.env.example`. Em produção cadastre com `fly secrets set` (sensíveis) ou em `[env]` do `fly.toml` (não sensíveis).

| Variável | Obrigatória | Descrição |
|---|---|---|
| `IFOCUS_JWT_SECRET` | **Sim** | Chave de assinatura dos tokens (≥ 32 caracteres). Trocar invalida todas as sessões. |
| `IFOCUS_ADMIN_LOGIN` / `IFOCUS_ADMIN_PASSWORD` | Na 1ª vez | Cria o administrador inicial **somente se não existir nenhum**. |
| `IFOCUS_DB_PATH` | Sim (Dockerfile já define) | Caminho do arquivo H2 sem extensão. |
| `IFOCUS_DB_USER` / `IFOCUS_DB_PASSWORD` | Não | Credenciais do H2 (veja o aviso acima). |
| `IFOCUS_DDL_AUTO` | Não | Padrão `update`. Nunca `create*`. |
| `IFOCUS_BACKUP_ENABLED` | Não | `true` por padrão em produção. |
| `IFOCUS_BACKUP_DIR` | Não | Padrão `/data/backups`. |
| `IFOCUS_BACKUP_CRON` | Não | Padrão `0 30 3 * * *` (03:30, fuso `America/Sao_Paulo`). |
| `IFOCUS_BACKUP_RETENTION_DAYS` | Não | Padrão 14. Os 3 backups mais recentes nunca são apagados. |
| `IFOCUS_EMAIL_ENABLED`, `IFOCUS_MAIL_FROM`, `SPRING_MAIL_*` | Para "Esqueci a senha" | Sem SMTP o endpoint responde **503** (comportamento original mantido). |

---

## 4. HTTPS

O Fly.io termina o TLS com certificado automático em `*.fly.dev`; o `fly.toml` tem `force_https = true`
(http → https) e o backend usa `server.forward-headers-strategy=framework` para entender que está atrás de proxy.
O app **recusa** URLs que não sejam HTTPS em produção. Domínio próprio: `fly certs add api.seudominio.com`
(e depois use essa URL no §6).

---

## 5. Backup e restauração

**Automático:** todo dia às 03:30 o backend executa o comando nativo `BACKUP TO` do H2 (consistente, sem parar o servidor)
e grava `/data/backups/ifocus-AAAAMMDD-HHMMSS.zip`, mantendo 14 dias.

> ⚠️ Esse backup fica **no mesmo volume** do banco: protege de erro de dados ou de deploy, **não** da perda do disco.
> O Fly faz snapshots diários do volume, mas a própria documentação avisa que o snapshot pode não conter as últimas gravações,
> então mantenha **também uma cópia sua, fora do servidor**:

```bash
fly ssh console -C "ls -la /data/backups"          # ver backups existentes
fly ssh sftp get /data/backups/ifocus-20261201-033000.zip ./ifocus-20261201-033000.zip
```
Faça isso pelo menos 1× por semana e guarde em outro lugar (Drive, HD externo). Os `.zip` contêm dados pessoais dos usuários: trate-os como sensíveis.

**Restaurar:**
1. Baixe o `.zip` desejado e extraia: dentro há um arquivo `.mv.db`. Renomeie para `ifocus-restaurado.mv.db`.
2. **Teste localmente primeiro** (recomendado):
   ```bash
   cd Back
   IFOCUS_DB_PATH=./restaurar/ifocus-restaurado ./mvnw spring-boot:run     # confira se os dados aparecem
   ```
3. Envie ao volume e aponte o app para ele:
   ```bash
   fly ssh sftp shell
   > put ifocus-restaurado.mv.db /data/ifocus-restaurado.mv.db
   > exit
   ```
   No `fly.toml`: `IFOCUS_DB_PATH = "/data/ifocus-restaurado"` → `fly deploy --ha=false`.
   O banco anterior permanece no volume caso precise voltar atrás.

---

## 6. Atualizar o endereço da API no app

O app lê `EXPO_PUBLIC_API_URL`, definida em **`ifocus/eas.json`** (perfis `preview` e `production`).
Troque `https://ifocus-api-TROQUE-ESTE-NOME.fly.dev/api` pela sua URL **terminando em `/api`**:

```json
"env": { "EXPO_PUBLIC_API_URL": "https://ifocus-api-2026.fly.dev/api" }
```
Validar antes de gerar o APK:
```bash
cd ifocus
EXPO_PUBLIC_API_URL=https://ifocus-api-2026.fly.dev/api npm run check:api
```
O mesmo verificador roda automaticamente no EAS Build (`eas-build-post-install`) e **cancela o build** se a URL for
vazia, `http://`, `localhost`, `10.0.2.2`, IP de rede local ou ainda tiver o texto `TROQUE-ESTE-NOME`.
Em build de produção não existe mais fallback para endereço local.

Desenvolvimento local continua igual: sem variável, o app usa `http://10.0.2.2:8080/api` (emulador). Para celular físico em
rede local, copie `ifocus/.env.example` para `.env` e ajuste.

---

## 7. Gerar o APK (Expo EAS)

```bash
cd ifocus
npm install
npm install -g eas-cli          # ou use: npx eas-cli ...
eas login
eas build --platform android --profile production
```
- O `projectId` já está no `app.json`; o pacote continua `com.danyelerreis.ifocus`.
- O perfil gera **APK** (`distribution: internal`); ao terminar, o EAS mostra um **link/QR** de download para instalar nos celulares
  (o Android pedirá para permitir instalação de fontes desconhecidas).
- `appVersionSource: remote` + `autoIncrement`: o EAS aumenta o `versionCode` a cada build. Na 1ª vez ele pode perguntar
  sobre migrar o controle de versão para o servidor: aceite.
- Para o novo APK **atualizar** um instalado antes, ele precisa ter o mesmo pacote, ser assinado com a mesma chave (o EAS guarda a chave dos seus builds anteriores) e ter `versionCode` maior (o `autoIncrement` cuida disso). Se aparecer erro de conflito ao instalar, desinstale a versão antiga primeiro (os dados ficam no servidor, não se perdem).
- Para a **Play Store** seria necessário um AAB (`"buildType": "app-bundle"`); isso não foi configurado.

---

## 8. Roteiro de testes

Defina: `API=https://SEU-NOME.fly.dev`

### A. Servidor e HTTPS
```bash
curl -i $API/ping                         # 200  "Servidor online"
curl -i http://SEU-NOME.fly.dev/ping      # 301/308 redirecionando para https
```

### B. Cadastro, login e autenticação
```bash
# Cadastro (senha: mínimo 8 caracteres e 1 número)  → 201 + token
curl -s -X POST $API/api/auth/register -H 'Content-Type: application/json' \
  -d '{"nomeCompleto":"Aluno A","email":"a@teste.com","senha":"senha1234","pais":"Brasil","cidade":"Cuiabá"}'

# Mesmo e-mail de novo                      → 409
# Senha fraca ("abc")                       → 400

# Login → 200 + token
TOKEN_A=$(curl -s -X POST $API/api/auth/login -H 'Content-Type: application/json' \
  -d '{"emailOuCpf":"a@teste.com","senha":"senha1234"}' | sed -E 's/.*"token":"([^"]+)".*/\1/')

curl -i -X POST $API/api/auth/login -H 'Content-Type: application/json' \
  -d '{"emailOuCpf":"a@teste.com","senha":"errada123"}'            # 401

curl -i $API/api/auth/me -H "Authorization: Bearer $TOKEN_A"       # 204
curl -i $API/api/auth/me                                           # 401

# Logout invalida o token
curl -i -X POST $API/api/auth/logout -H "Authorization: Bearer $TOKEN_A"   # 204
curl -i $API/api/auth/me -H "Authorization: Bearer $TOKEN_A"               # 401 (token revogado)
```

### C. Isolamento entre usuários
```bash
# refaça o login do Aluno A para ter token novo; cadastre também o Aluno B (b@teste.com) e obtenha TOKEN_B
curl -s -X POST $API/api/materias -H "Authorization: Bearer $TOKEN_A" -H 'Content-Type: application/json' \
  -d '{"nome":"Matemática"}'                                       # 201

curl -s $API/api/materias -H "Authorization: Bearer $TOKEN_A"      # contém "Matemática"
curl -s $API/api/materias -H "Authorization: Bearer $TOKEN_B"      # [] (vazio)

curl -s -X POST $API/api/atividade/cadastrar -H "Authorization: Bearer $TOKEN_A" -H 'Content-Type: application/json' \
  -d '{"titulo":"Lista 1","tipo_de_atividade":"Atividade","prazo":"2026-12-20","disciplina":"Geral","prioridade":false,"status":"A_FAZER"}'
# anote o id_atividade devolvido (ex.: 1)

curl -i -X DELETE $API/api/atividade/1 -H "Authorization: Bearer $TOKEN_B"   # 404 (B não enxerga a atividade de A)
curl -i $API/feedbacks/listar -H "Authorization: Bearer $TOKEN_A"             # 403 (só admin)
curl -i $API/usuario/listar   -H "Authorization: Bearer $TOKEN_A"             # 403 (só admin)
```

### D. Persistência (o teste que importa)
1. Com os dados do teste C criados, reinicie: `fly apps restart` e aguarde `fly status` ficar `started`.
2. Faça login de novo com Aluno A e `GET /api/materias` → **"Matemática" continua lá**.
3. Publique outra vez: `fly deploy --ha=false` → login e dados **continuam**.
4. Confira o arquivo: `fly ssh console -C "ls -la /data"` → `ifocus.mv.db` com tamanho > 0 e data de modificação recente.

### E. Backup
Para não esperar até 03:30: `fly secrets set IFOCUS_BACKUP_CRON="0 * * * * *"` (1×/minuto), aguarde 2 minutos,
`fly ssh console -C "ls -la /data/backups"` deve listar `.zip`. **Depois volte ao normal:** `fly secrets unset IFOCUS_BACKUP_CRON`.
Baixe um `.zip` (`fly ssh sftp get ...`) e confirme que abre.

### F. No aplicativo (2 celulares, de preferência com redes diferentes: Wi-Fi e 4G)
1. Celular 1: instalar o APK → **Criar conta** → entra direto.
2. Criar uma matéria, uma tarefa no Kanban, um evento no calendário e uma sessão Pomodoro.
3. Estatísticas e Perfil mostram os dados; editar o perfil e salvar.
4. Sair da conta. Entrar novamente → dados ainda presentes.
5. Celular 2: **Entrar** com o mesmo e-mail/senha → matérias, tarefas, eventos e estatísticas aparecem.
6. Celular 2: criar uma conta diferente → **não** vê nada do Celular 1.
7. Reiniciar o servidor (`fly apps restart`) e abrir o app: continua logado/funcional (se o token ainda não expirou; ele dura 8 h).
8. Modo avião: o app mostra mensagem de falha de conexão, sem fechar.

Observação: **foto de perfil, progresso do tutorial e configurações de acessibilidade ficam só no aparelho** (não acompanham a conta em outro celular). É uma limitação do app atual, não do servidor.

---

## 9. Operação do dia a dia

```bash
fly logs                      # logs em tempo real
fly status                    # estado da máquina e do volume
fly apps restart              # reiniciar
fly releases                  # histórico de versões publicadas
cd Back && fly deploy --ha=false     # publicar nova versão do backend
```
Rollback: `fly releases` para identificar a versão anterior e republique o código dela com `fly deploy --ha=false`.
Os dados não são afetados por deploy/rollback (estão no volume); **mudanças de esquema** são aplicadas por `ddl-auto=update`,
que só **adiciona** colunas/tabelas. Antes de alterar entidades, faça um backup manual extra.

## 10. O que foi alterado neste pacote

**Backend (`Back/`)**
- `application.properties`: caminho do banco e demais ajustes via variáveis; `show-sql` desligado; porta via `PORT`; proxy HTTPS; desligamento gracioso; parâmetros de backup. Removida a linha `management.endpoints...` (não havia Actuator, não fazia nada).
- `application-prod.properties` *(novo)*: console H2 sempre desligado, backup ligado.
- `config/ProductionSafetyCheck.java` *(novo)*: bloqueia a inicialização insegura em produção.
- `service/DatabaseBackupService.java` + `config/BackupSchedulingConfig.java` *(novos)*: backup diário com retenção.
- `SecurityConfig`: `/feedbacks/listar` restrito a ADMIN.
- `AuthenticatedUserService`: endpoints de aluno exigem token de aluno (token de admin não é mais tratado como aluno).
- `FeedbackController`/`FeedbackService`: o autor vem do token (o `idUsuario` do corpo é ignorado), validação básica, listagem devolve DTO.
- `Dockerfile`, `docker-entrypoint.sh`, `.dockerignore`, `fly.toml`, `.env.example` *(novos)*; `.gitignore`/`.gitattributes` ajustados.
- **Não alterados:** entidades, repositórios, DTOs de domínio, demais controllers/services, testes e `src/test/resources` (continuam usando H2 em memória, como deve ser).

**App (`ifocus/`)**
- `src/api/client.js`: sem fallback local em produção, exige HTTPS, timeout de 30 s.
- `eas.json`: perfis `preview` e `production` (APK) com `EXPO_PUBLIC_API_URL`, versão remota com auto-incremento.
- `scripts/check-api-url.js` *(novo)* + scripts no `package.json`; `.env.example` *(novo)*; `.gitignore` ignora `.env`.
- **Não alterados:** nenhuma tela, navegação, módulo de API de domínio, `app.json` nem dependências.

## 11. Limitações conhecidas (não resolvidas aqui)

- **Uma instância apenas** (H2 em arquivo). Se um dia houver muitos usuários, migrar para banco cliente-servidor exigirá sua autorização.
- Não há **limite de tentativas de login** nem verificação de e-mail no cadastro: qualquer pessoa pode criar conta e tentar senhas.
- "Esqueci a senha" só funciona com SMTP configurado.
- `Cronograma` de turma: a coluna `usuario` é `nullable=false` mas o serviço grava `null` para cronogramas de turma, então criá-los falharia. O app atual não usa esse endpoint; corrigir exige alterar o esquema.
- `UpdateChecker/Downloader/Manager` (pacote `Update`) são esboços sem uso e apontam para `moodle.exemplo.com`; não são chamados por nada.
- Dados só locais no aparelho: foto de perfil, tutorial, acessibilidade.
