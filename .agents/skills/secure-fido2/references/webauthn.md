# Referências e decisões de verificação

Fontes primárias consultadas em 2026-10-02:

- [W3C WebAuthn Level 2, registro](https://www.w3.org/TR/webauthn-2/#sctn-registering-a-new-credential)
- [W3C WebAuthn Level 2, autenticação](https://www.w3.org/TR/webauthn-2/#sctn-verifying-assertion)
- [W3C WebAuthn Level 3](https://www.w3.org/TR/webauthn-3/), para comportamento de backup e passkeys sincronizadas; confirme o status da versão antes de adotá-la como norma.

## Registro

Verifique `webauthn.create`, challenge, origin, política de cross-origin, RP ID hash, UP e UV quando exigido. Valide dados atestados, chave COSE, algoritmo anunciado, ID da credencial e a política de attestation. `attestation=none` dispensa prova de fabricante conforme política; não dispensa os demais controles. Persista chave pública, algoritmo e contador apenas após todas as verificações e autorização da vinculação.

## Autenticação

Verifique `webauthn.get`, challenge, origin, política de cross-origin, RP ID hash, UP e UV conforme política. A chave pública deve vir do cadastro confiável e pertencer à conta/contexto correto. Verifique a assinatura sobre os bytes originais de `authenticatorData || SHA-256(clientDataJSON)`; não reserialize JSON antes do hash. Trate user handle, flags de backup e contador segundo a versão e política escolhidas.

## Android e algoritmos

RP ID é um domínio, não uma URL. Origin web inclui esquema e porta quando aplicável. Integração Android pode usar origin `android:apk-key-hash:...`; confira a documentação oficial do cliente, certificados de assinatura e associação de domínio antes de configurar. Aceite apenas valores completos em allowlist explícita, sem prefixos, substrings ou curingas.

Algoritmos são identificados por COSE: ES256=-7, RS256=-257 e PS256=-37. Anuncie somente algoritmos efetivamente suportados pelo verificador. Guarde o algoritmo associado à chave e nunca escolha o verificador por tentativa de assinaturas.

## Testes relevantes

Use fixtures de WebAuthn válidas ou autenticador virtual; altere uma propriedade por teste. Inclua origin maliciosa com prefixo semelhante, RP ID errado, challenge expirado/reutilizado, replay simultâneo, usuário divergente, UP/UV ausente, assinatura alterada, CBOR/base64url truncado, algoritmo incompatível e cadastro sem autorização. Cubra contador zero e política de passkeys sincronizadas. Não aceite um fluxo com RP ID hash zerado como evidência de interoperabilidade.
