# 001 — Segurança das cerimônias FIDO2

Estado: implementação local validada por testes de API e Android; integração com domínio/certificados reais pendente. Data: 2026-10-02.

## Objetivo e escopo

Garantir que registro e autenticação aceitem somente provas WebAuthn válidas vinculadas à conta, RP e cerimônia corretos. Abrange endpoints `/fido`, persistência, confirmação de e-mail, sessão Bearer e integração do aplicativo Android existente. Não inclui implantação, implementação de servidor CTAP2 ou recuperação de conta. O contrato novo abaixo substitui os DTOs e decisões iniciais desta proposta.

## Estado observado antes da implementação (histórico)

Evidências relativas à raiz do projeto:

- `build.gradle.kts`: Kotlin 2.3.21, Spring Boot 4.1.1, Java 17, JPA, H2, SMTP e WebAuthn4J 0.28.0.RELEASE declarados. Compatibilidade do build ainda não verificada nesta entrega.
- `fido/service/FidoService.kt`, sob `src/main/kotlin/com/lldslizsb/droiddetective/api/`: verifica tipo/challenge e titular da credencial na autenticação; persiste `expiresAt`, mas não o verifica nos fluxos lidos. Registro compara origin por prefixo e não rejeita divergência; autenticação não verifica origin, RP ID hash ou flags UP/UV.
- Mesmo serviço anuncia ES256, RS256 e PS256, mas autenticação reconstrói chave RSA e tenta PSS/PKCS1 via `FidoUtils`. Contador zero é incrementado artificialmente. Registro usa email como user handle.
- `fido/model/FidoChallenge.kt`: não possui estado de confirmação de email ou consumo/versionamento. A confirmação de código retorna sucesso sem persistir autorização para cadastro.
- `fido/service/UserService.kt`: recebe a senha da requisição no parâmetro `passwordHash` e a persiste sem transformação no caminho lido.
- `src/test/kotlin/com/lldslizsb/droiddetective/api/fido/FidoControllerTest.kt`: usa `publicKeyPem` ausente do DTO atual, omite `rawId` obrigatório, envia attestation `dummy` e RP ID hash zerado. Incompatibilidade identificada por leitura; execução dos testes não realizada.

## Contrato implementado e decisões

- Cadastro cria conta pendente e uma transação opaca. `POST /fido/register/options` retorna opções com `transactionId` e `user={id,name,displayName}`. `user.id` é handle opaco persistido, não e-mail.
- `POST /fido/validate-email` recebe `{transactionId,code}`. Código de seis dígitos usa CSPRNG e BCrypt; cinco tentativas encerram o fluxo. Falhas de tentativas são persistidas, mesmo com erro HTTP. Confirmação não autentica nem cria sessão.
- `POST /fido/resend-email` recebe `{transactionId}` e exige intervalo de 60 segundos, sem zerar tentativas ou renovar indefinidamente a validade. O primeiro prazo é dez minutos; após confirmação, há cinco minutos para criar a credencial.
- `POST /fido/register` recebe `transactionId`, `username` (e-mail normalizado) e o resultado WebAuthn `id/rawId/type/response`. Exige confirmação de e-mail e verifica prova completa. Retorna `status=OK` sem sessão. Contas completas são recusadas pelo cadastro público; adição de credenciais exige outro fluxo autorizado. Cadastro pendente expirado pode reiniciar com nova transação e o mesmo handle.
- Cadastro e login usam UV/UP obrigatórios. Algoritmos anunciados e testados são ES256 (-7) e RS256 (-257), sem tentativa de fallback. PS256 foi removido das opções. Attestation aceita nesta política é `none`; não se verifica fabricante, mas os demais controles WebAuthn permanecem obrigatórios.
- `POST /fido/auth/options` recebe `{username}` com e-mail e retorna opções de assertion com `transactionId`. Transações de login duram cinco minutos e são independentes; não se substitui o challenge de outro aparelho.
- `POST /fido/auth/verify` recebe transação, e-mail e assertion, com `rawId` obrigatório. Após validação e consumo atômico, retorna `authenticated=true`, `sessionToken` opaco e `expiresIn=900`. Apenas hash do token é persistido.
- `GET /fido/session` exige `Authorization: Bearer TOKEN`; `POST /fido/logout` revoga a sessão. Recursos privados futuros devem validar a sessão no servidor; a existência de MainActivity não autoriza um recurso remoto.
- Challenge e credencial são bloqueados pessimisticamente na finalização. Zero permanece zero; regressão de contador não zero segue a recusa do WebAuthn4J. Flags de elegibilidade/estado de backup são persistidas e verificadas pela biblioteca.
- Senha foi mantida no cadastro, protegida por BCrypt custo 12, com limite de 72 bytes. Ela não substitui a passkey no login e não aparece nas opções WebAuthn. Logs de código e payload HTTP foram removidos; SMTP usa a configuração anterior no desenvolvimento e variáveis de ambiente em produção.
- Android usa Credential Manager 1.6.0. Confirmação de e-mail habilita ação explícita de criar passkey; cadastro termina somente após resposta do servidor. Login usa assertion e guarda token apenas em memória do processo. Falhas e cancelamentos não geram sucesso. `getBuild(Context)` agora retorna somente metadados do aplicativo, sem tentar implementar WebAuthn com chave própria.
- HTTP de desenvolvimento está restrito ao overlay debug para localhost, 10.0.2.2 e 192.168.0.109. Release exige URL HTTPS configurada. Backup do aplicativo foi desabilitado.
- Limite local: 30 POSTs `/fido/` por IP por minuto, sem confiar em Forwarded headers. Em múltiplas instâncias, aplicar limitador compartilhado no gateway. Falhas de payload/contexto retornam 400; provas inválidas 401; indisponibilidade 503; rate limit 429.

## Configuração e limites de implantação

Desenvolvimento local: o perfil padrão é `local`, com a origin exata do certificado `~/.android/debug.keystore` observado neste computador. `application-local.properties` aceita sobrescrita por `FIDO_RP_ID/FIDO_ORIGINS`; o fallback RP `localhost` permite testar a verificação local, mas não substitui associação de domínio exigida pelo Credential Manager Android. O arquivo `src/main/resources/local/assetlinks.json` está preparado para o pacote debug; ele não é publicado automaticamente. Publique-o no domínio HTTPS controlado do RP em `/.well-known/assetlinks.json`. Produção usa apenas configuração explícita e não herda a origin debug. Certificado debug diferente exige recalcular origin/fingerprint.

Defina `FIDO_RP_ID` com domínio controlado e `FIDO_ORIGINS` com origins completas separadas por vírgula, incluindo `android:apk-key-hash:...` dos certificados autorizados. Não use curingas. Publique `/.well-known/assetlinks.json` no domínio RP com applicationId `com.lldslizsb.droiddetective`, relação `delegate_permission/common.get_login_creds` e fingerprints SHA-256 reais. Digital Asset Links usa fingerprints hexadecimais; a origin Android usa o hash em base64url. Considere o certificado de distribuição efetivo (inclusive Play App Signing).

Por solicitação do usuário, o desenvolvimento usa a configuração SMTP anterior restaurada em `application.properties`, sem exigir novas variáveis de ambiente. O perfil `prod` continua sobrescrevendo SMTP por `SMTP_HOST`, `SMTP_USERNAME`, `SMTP_PASSWORD`. Ausência/falha de envio impede sucesso de cadastro. No Android, `BASE_URL` configura debug e `RELEASE_BASE_URL` configura release. Nenhum domínio ou fingerprint foi inventado nesta entrega.

O perfil padrão continua usando H2 em memória para desenvolvimento. `prod` exige `DATABASE_URL/USERNAME/PASSWORD` e schema pré-migrado com `ddl-auto=validate`; não executa migração automática. O banco de produção ainda não foi escolhido. Para banco existente, migrar handle opaco, confirmação, transações, dados COSE/algoritmo/backup e sessões com plano explícito. Credenciais antigas sem prova WebAuthn verificável precisam de recadastro autorizado; não inferir autenticidade de PEM legado. Nenhum banco externo foi alterado.

## Requisitos originais (IDs mantidos para rastreabilidade)

| ID | Requisito proposto |
| --- | --- |
| FIDO-01 | Challenge CSPRNG de 32 bytes, associado à conta, tipo e contexto iniciador, com expiração de servidor e consumo único atômico. O prazo inicial é 10 minutos para compatibilidade com o código; timeout do cliente não substitui validade no servidor. |
| FIDO-02 | Validar origin exata em allowlist, RP ID hash, tipo, challenge, cross-origin e UP. Exigir UV no servidor quando a política for `required`; configuração de produção incompleta deve impedir o fluxo. |
| FIDO-03 | Validar registro e assertion com WebAuthn4J e fixtures reais. Persistir credencial, chave COSE/representação compatível, algoritmo e contador somente após validação completa. Política inicial de attestation continua `none`. |
| FIDO-04 | Credencial deve pertencer à conta/contexto autorizado; validar IDs e user handle quando aplicável. Use handle opaco estável, independente de email. Impedir vinculação não autorizada a conta existente. |
| FIDO-05 | Anunciar somente algoritmos suportados; verificar pelo algoritmo persistido, sem fallback oportunista. Preservar contador real, inclusive zero, e aplicar política documentada para regressão/backup de passkeys. |
| FIDO-06 | Confirmação de email deve persistir estado associado ao registro, verificar expiração e limitar tentativas. Registro só termina após confirmação exigida e autorização para conta existente. Gerar código via CSPRNG e armazenar verificador protegido; não gravar código/senha em logs. |
| FIDO-07 | Caso senha permaneça no contrato, transformar com password encoder antes de persistir; não retornar senha nem expor detalhes de conta/credencial em falhas. Remoção do campo exige migração do cliente. |
| FIDO-08 | Testes isolam SMTP e banco e cobrem fluxo válido, payload inválido, assinatura inválida, replay concorrente, expiração, origem/RP divergentes, titular e política UP/UV/algoritmo/contador. |

## Contrato HTTP inicial (histórico, substituído pelo contrato implementado)

Preservar caminhos atuais. DTOs atuais são referência de compatibilidade, não prova de conformidade WebAuthn. Mudanças de campos exigem testes de contrato e migração coordenada com Android.

| Método e caminho | Entrada atual | Saída de sucesso | Falha proposta |
| --- | --- | --- | --- |
| POST `/fido/register/options` | username, email, gender, password | 200, opções de criação | 400 inválido; 401 vinculação sem autorização; 429 limite excedido |
| POST `/fido/validate-email` | username, code | 200, `FidoApiResponse` | 400 payload inválido; 401 código/fluxo inválido ou expirado; 429 limite excedido |
| POST `/fido/register` | username, id, rawId, type, response(clientDataJSON, attestationObject, transports) | 200, `status=OK` após verificação | 400 malformado; 401 prova/contexto inválido; 409 credencial duplicada |
| POST `/fido/auth/options` | username | 200, opções de assertion | 400 inválido; 429 limite excedido; política de conta inexistente pendente |
| POST `/fido/auth/verify` | username, id, rawId opcional, type, response(clientDataJSON, authenticatorData, signature, userHandle opcional) | 200, `status=OK`, `authenticated=true` após verificação | 400 malformado; 401 prova inválida/expirada/reutilizada; 429 limite excedido |

Falhas usam `FidoApiResponse` com mensagem externa genérica e sem dados sensíveis. Status novos e nomes WebAuthn padrão (`user.name` e `user.displayName`, ausentes do DTO atual) são mudanças propostas, não implementadas. `authenticated=true` não constitui uma sessão autorizada.

## Critérios de aceitação

| ID | Given / When / Then | Requisitos |
| --- | --- | --- |
| AC-01 | Dado challenge válido e contexto autorizado, quando uma cerimônia válida termina, então apenas uma operação persiste seu resultado e consome o challenge. Repetição sequencial ou concorrente falha. | 01, 04, 08 |
| AC-02 | Dado relógio controlável, quando o instante atual alcança `expiresAt`, então registro, código de email e assertion falham sem criar credencial ou autenticar. | 01, 06 |
| AC-03 | Dada prova assinada, quando origin está ausente, fora da allowlist ou apenas compartilha prefixo, ou RP ID hash diverge, então a operação falha. | 02, 08 |
| AC-04 | Dada política UP obrigatório e UV configurada, quando UP falta ou UV exigido falta, então a prova falha mesmo com assinatura correta. | 02 |
| AC-05 | Dadas fixtures válidas para cada algoritmo anunciado, quando a prova válida é recebida, então passa; algoritmo incompatível, assinatura alterada, CBOR truncado e attestation dummy falham sem persistência parcial. | 03, 05, 08 |
| AC-06 | Dada uma credencial de outra conta ou IDs inconsistentes, quando usada na cerimônia, então a requisição falha; um terceiro não consegue cadastrar credencial em conta existente apenas sabendo seu email. | 04 |
| AC-07 | Dado contador sem suporte em zero, quando a prova válida termina, então zero permanece zero. Regressão e estado de backup seguem a política escolhida com testes explícitos. | 05 |
| AC-08 | Dado registro sem confirmação exigida, código expirado ou tentativas esgotadas, quando concluir cadastro, então falha; confirmação válida persiste autorização limitada ao fluxo. | 06 |
| AC-09 | Dada senha mantida no contrato, quando o usuário é criado, então o valor persistido difere do texto original e é verificável pelo encoder; respostas e logs não revelam segredo. | 07 |
| AC-10 | Dado ambiente de teste isolado, quando a suíte é executada, então nenhuma mensagem SMTP real é enviada e nenhum dado externo é alterado. | 08 |

## Decisões iniciais (resoluções no contrato implementado; ambiente real ainda pendente)

- Domínio RP, origins web/Android e certificados de assinatura autorizados; não inferir do exemplo `localhost`.
- Política UV de produto: manter `preferred` com validação UP, ou migrar para `required` com impacto em clientes.
- Limites de tentativas/rate limiting, janela, backend compartilhado e retenção do verificador de email.
- Prova necessária para vincular credencial em conta existente e fluxo para primeiro cadastro/recuperação.
- Tratamento de risco de contador regressivo em passkeys sincronizadas e política de backup.
- Compatibilidade/migração de DTOs, handles existentes e senha; escolha de banco de produção e estratégia de migração.
- Resposta de `/auth/options` para conta inexistente e política anti-enumeração compatível com UX.

## Referências

[W3C WebAuthn Level 2](https://www.w3.org/TR/webauthn-2/) define as verificações de cerimônia. [Level 3](https://www.w3.org/TR/webauthn-3/) complementa dados de backup; confirme a versão aplicável na implementação. As decisões locais acima são requisitos propostos para a API.

## Rede local verificada em 2026-10-08

O computador usa Ethernet 192.168.0.109/24; 192.168.44.1 pertence ao adaptador virtual VMware VMnet1. O default BASE_URL debug e a exceção HTTP foram ajustados para http://192.168.0.109:8080/. O perfil local configura bind 0.0.0.0:8080. BASE_URL de ambiente, quando definida, tem precedência e exige rebuild do APK. O endereço pode mudar por DHCP. Testes da API, assembleDebug e lintDebug passaram.

## Evolução em 2026-10-15

A spec [003-local-webauthn](../003-local-webauthn/spec.md) substitui as decisões anteriores sobre Credential Manager e exclusão de PS256. A API agora anuncia PS256 (-37), ES256 e RS256, usando WebAuthn4J 0.31.8.RELEASE. Android usa CryptoLocal RSA-PSS com autenticação por operação e mensagens WebAuthn. O schema permanece compatível. As demais verificações e sessão continuam exigidas.
