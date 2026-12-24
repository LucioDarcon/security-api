---
name: secure-fido2
description: Desenvolver e revisar segurança de cadastro e autenticação FIDO2/WebAuthn nesta API Kotlin e Spring Boot, incluindo passkeys, challenges, credenciais e integração Android.
---

# Desenvolvimento seguro com FIDO2

Leia `AGENTS.md` e `specs/001-fido2-security/spec.md` a partir da raiz do projeto. Confira o código atual antes de assumir que os requisitos estão implementados. Use `references/webauthn.md` quando modificar cerimônias ou validação criptográfica.

## Contexto e execução

- A aplicação está em `src/main/kotlin/com/lldslizsb/droiddetective/api`; controllers, serviços, DTOs, modelos e repositórios de autenticação estão em `fido/`.
- O build declara Java 17, Kotlin, Spring Boot, JPA, H2, SMTP e WebAuthn4J. Consulte `build.gradle.kts` para as versões reais e APIs compatíveis antes de alterar dependências.
- Antes de editar, verifique o diff e preserve mudanças do usuário. Não exponha valores de `local.properties`, credenciais SMTP ou dados pessoais em logs e respostas.
- Para mudanças em autenticação, identifique a ameaça, associe critérios da spec e implemente testes negativos além do fluxo válido. Não declare conformidade ou segurança apenas por uma assinatura válida.

## Invariantes

- O servidor decide RP ID, origins permitidas, algoritmo, política de verificação de usuário e expiração. Não derive essas configurações de campos controlados pelo cliente ou cabeçalhos de proxy não confiáveis.
- Gere challenges com CSPRNG e pelo menos 32 bytes nesta API. Vincule-os à cerimônia, usuário e contexto iniciador; valide prazo no servidor e garanta consumo único atomicamente, inclusive em requisições concorrentes. Não presuma que `@Transactional` sozinho impede replay.
- Valide o tipo de cerimônia, challenge, origin exata, RP ID hash, presença do usuário e verificação do usuário conforme política. Rejeite payload malformado, configuração obrigatória ausente e algoritmo incompatível.
- Prefira WebAuthn4J para parsing e verificação completos. Não substitua attestation por PEM enviado pelo cliente, não aceite attestation fictícia e não tente algoritmos alternativos após uma assinatura inválida.
- Vincule a credencial ao titular e compare `id`, `rawId` e dados atestados conforme a cerimônia. Use user handle opaco e estável, sem email. Não guarde chaves privadas no servidor.
- Armazene algoritmo COSE e contador real da credencial. Não incremente artificialmente `signCount=0`; considere contadores sem suporte e passkeys sincronizadas na política de risco.
- Cadastro em conta existente exige autorização para vincular uma nova credencial. Confirmação de email é estado persistido, com expiração, limites de tentativas e vínculo ao fluxo; não equivale à autenticação FIDO2.
- Se houver senha, use um password encoder apropriado; nomear um campo `passwordHash` não transforma texto puro em hash. Evite ecoar senha, código de email ou challenge em erros.
- Sucesso de `/auth/verify` comprova uma cerimônia; sessão e autorização de recursos exigem contrato próprio. Mudanças em CORS, CSRF e sessão dependem do cliente e transporte reais.

## Verificação e entrega

Execute testes com SMTP simulado e banco isolado; nunca envie emails reais em testes. Use `.\gradlew.bat test` na raiz quando houver alteração executável. Relate resultado real, bloqueios de ambiente e testes preexistentes incompatíveis separadamente. Atualize spec e tarefas com a evidência, sem marcar controles planejados como implementados.
