# Tarefas

- [x] LOGIN-01 — Contrato discoverable e validação por credencial/userHandle.
- [x] LOGIN-02 — Orquestração de login, sessão confirmada e navegação.
- [x] LOGIN-03 — Erros por etapa sem segredos.
- [x] LOGIN-04 — Persistência local configurada e testes isolados.

Evidência em 2026-10-08: `.\gradlew.bat test` da API passou (13 testes), incluindo contrato HTTP de opções/assertion/session e handle discoverable divergente. Android: `:app:testDebugUnitTest :app:lintDebug :app:assembleDebug` passou. PasskeySignInTest cobre sessão disponível somente após confirmação remota, sessão recusada e cancelamento do provedor. APK debug instalado no aparelho conectado com `adb install -r`, sem apagar dados. Não foi executada autenticação biométrica real pelo agente.

O console H2 da instância antiga não estava acessível em localhost no momento da tentativa de preservar dados; nenhum banco antigo foi apagado ou sobrescrito. Cadastros já perdidos no banco em memória exigem recadastro autorizado. O arquivo H2 novo permanece em `/data`, excluído do Git.

Conclusão automática do cadastro: `PasskeyEnrollmentTest` cobre falha de registro sem autenticação, repetição de login sem recriar credencial e retomada do estado registrado. Testes Android, lintDebug e assembleDebug passaram após essa alteração. A abertura da MainActivity após biometria real ainda exige teste do usuário no aparelho.

Validação em aparelho requer domínio/certificados/provedor reais; a mensagem genérica informada não identifica a etapa que falhou.
