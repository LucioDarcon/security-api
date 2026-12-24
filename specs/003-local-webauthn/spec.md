# Autenticador WebAuthn local com CryptoLocal

Pedido autorizado em 2026-10-15: substituir Credential Manager por autenticador local usando RSA-PSS da CryptoLocal. Estado: implementação, testes locais e teste de proteção de chave no aparelho aprovados; confirmação humana de cadastro/login no aparelho e interoperabilidade externa pendentes. Não se declara certificação FIDO nem implementação de CTAP/credential provider.

- LOCAL-01: RSA 2048, PS256/COSE -37, SHA-256, MGF1 SHA-256, salt 32. Chaves de assinatura exclusivas no Android Keystore; preservar aliases legados de criptografia.
- LOCAL-02: Android 11+; chave auth-per-use, BiometricPrompt com CryptoObject Signature e biometria forte ou credencial do aparelho. Cancelamento, invalidação, falta de bloqueio e falha de assinatura nunca autenticam. UP/UV somente após operação autorizada real. Android 24–29 mantém instalação, mas fluxo local indisponível com mensagem.
- LOCAL-03: cadastro gera attestation none real com CBOR, AAGUID zero, chave COSE RSA, ID aleatório e contador zero. Assertion assina authenticatorData || SHA-256(clientDataJSON), origin Android derivada do certificado do app e RP conferido com BuildConfig. Sem flags de backup; zero permanece zero.
- LOCAL-04: manter endpoints e sessão existentes. API verifica origin exata, RP hash, challenge, UP/UV, algoritmo e conta com WebAuthn4J; consumo único e expiração permanecem. PS256 é acrescentado sem remover ES256/RS256 existentes. Schema atual comporta -37; sem alteração ou exclusão de banco.
- LOCAL-05: metadados privados por credencial/RP/conta sobrevivem a reinício, excluídos de backup/transferência. Chave não é exportada nem substituída durante retry; salvar metadados antes do cadastro remoto para tolerar resposta perdida. Login permite seleção entre contas locais. Falha após cadastro retoma login. Resposta ambígua pode ser resolvida entrando pela tela de login com a chave preservada.
- LOCAL-06: FIDO_RP_ID do build deve corresponder ao servidor. Debug usa localhost por compatibilidade local; release exige domínio explícito e HTTPS. O autenticador é exclusivo do app; não sincroniza, não importa passkeys existentes, não oferece login em navegador/outro aparelho. Recuperação e inclusão de credencial em conta concluída ainda não possuem endpoint autorizado e estão fora deste incremento.

Aceite: cadastro PS256 válido + assertion válida emite sessão verificável; assinatura adulterada, MGF1/salt errado, origin/RP/challenge/UP/UV divergente, expiração, outra conta e replay devem falhar. Confirmar prompt/cancelamento/invalidação em aparelho; testes JVM não comprovam comportamento do Keystore.

Limite de confiança: attestation none não permite ao servidor comprovar hardware, fabricante, integridade do cliente ou cumprimento de UV por um cliente adulterado; ele valida os dados e assinatura WebAuthn segundo essa política. Não há claim de autenticador FIDO certificado ou resistência equivalente à fronteira de confiança de um provedor de sistema.

Referências: https://www.w3.org/TR/webauthn-2/ ; https://www.iana.org/assignments/cose ; https://developer.android.com/privacy-and-security/keystore ; https://developer.android.com/reference/android/hardware/biometrics/BiometricPrompt.CryptoObject

## Contrato de recepção da API

LOCAL-07: aceitar o formato emitido por PasskeyClient/LocalWebAuthnEncoding em HTTP, incluindo chave COSE RSA com módulo sem sinal e algoritmo -37, AAGUID zero, transports=[internal], contador zero e origin Android configurada explicitamente. Cadastro usa POST /fido/register com transactionId, username, id/rawId/type e response={clientDataJSON,attestationObject,transports}. Login usa POST /fido/auth/verify com transactionId, username opcional, id/rawId/type e response={clientDataJSON,authenticatorData,signature,userHandle}. Campos binários são base64url sem padding. Preservar a estrutura recebida para verificação criptográfica; não aceitar PEM isolado como cadastro WebAuthn.

Aceite LOCAL-07: opções, confirmação de email simulada, cadastro no banco, login discoverable e GET /fido/session funcionam por HTTP real com a fixture copiada do codificador Android. Origin indevida/assinatura adulterada retornam 401; payload truncado, userHandle divergente e replay retornam 400. Payload de JSON/CBOR inválido não deve escapar como erro 500 nem expor conteúdo do parser.
