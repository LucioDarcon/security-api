# Especificações da API

Fluxo: requisito e critério de aceitação → plano técnico → tarefas → implementação autorizada → verificação e atualização da spec.

Cada diretório numerado contém `spec.md` (comportamento), `plan.md` (solução proposta) e `tasks.md` (execução e evidência). Identificadores de requisito permanecem estáveis; alterações de contrato devem declarar impacto no cliente Android. Documento proposto não significa funcionalidade entregue.

| Spec | Estado | Objetivo |
| --- | --- | --- |
| [001-fido2-security](001-fido2-security/spec.md) | Proposta; implementação pendente | Validar cerimônias FIDO2, reduzir replay e proteger vinculação de credenciais |
| [002-passkey-login](002-passkey-login/spec.md) | Implementação local testada; confirmação em aparelho pendente | Selecionar passkey, autenticar no servidor e confirmar sessão antes da MainActivity |

Uso das skills: `$secure-fido2` para segurança de FIDO2 e `$spec-driven` para especificar e implementar funcionalidades. As instruções estão em `.agents/skills/` e também são apontadas por `AGENTS.md`.

[003-local-webauthn](003-local-webauthn/spec.md): autenticador local CryptoLocal PS256, sem Credential Manager; testes locais e Keystore no aparelho aprovados, cerimônia humana pendente.
