# Tarefas e evidência

- Implementado LOCAL-01..06. API usa WebAuthn4J 0.31.8.RELEASE: a versão anterior 0.28.0 não verificava PS256. Erros de parsing Jackson 3 são convertidos em payload inválido; não há fallback de assinatura.
- API: `.\\gradlew.bat test` passou, 16 testes com SMTP falso e H2 isolado. PS256: cadastro até sessão verificável, parâmetros PSS incompatíveis, PKCS1 indevido, assinatura alterada, origin/RP/challenge/UP/UV/conta divergentes e replay concorrente. ES256/RS256 permanecem cobertos.
- Android: `:app:testDebugUnitTest :droiddetective_protector:testDebugUnitTest :app:assembleDebug :app:lintDebug :droiddetective_protector:lintDebug` passou, 24 testes app + 3 protector; lint sem erros.
- Instrumentação `LocalWebAuthnKeyTest` passou no aparelho Android 16 conectado: RSA 2048, chave privada não exportável, autenticação por operação e recusa de assinatura sem autorização. Criou/removeu somente alias de teste; sem email ou conta real.
- Pendente de ação humana: confirmação biometria/PIN, cancelamento, rotação durante prompt e cadastro/login contra API real. Não enviar email real em testes.
- Recuperação após perda/desinstalação e migração de passkeys de provedores não implementadas; requerem fluxo autorizado próprio.

- LOCAL-07 concluído: `LocalAuthenticatorHttpTest` usa servidor HTTP real e cópia do codificador CBOR Android; comprova cadastro PS256, persistência da chave pública, login com userHandle e sessão utilizável. Cobre origin incorreta, assinatura adulterada, CBOR/JSON truncado, userHandle divergente e replay. Corrigido erro 500 de EOF do Jackson 3 para HTTP 400. `.\gradlew.bat test` passou com 17 testes, SMTP falso e banco isolado; `.\gradlew.bat bootJar` também passou. Interação humana biometria/PIN continua pendente.

- Ativação local: tentativa de bootRun encontrou H2 ocupado. Processo Java 15628 identificado como API deste projeto na porta 8080, endpoint /api/hello respondeu HTTP 200. A instância existente não foi encerrada; é necessário reiniciá-la para carregar classes/dependências atualizadas. Nenhum banco foi removido.
