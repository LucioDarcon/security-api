# Plano

1. DTOs e FidoService aceitam cerimônia sem conta pré-selecionada; a credencial e o userHandle identificam o titular após validação.
2. Android separa o pedido ao provedor da orquestração de login, permitindo teste sem hardware. O app só guarda a sessão após confirmação remota.
3. LoginActivity permite seleção da conta no Credential Manager e mostra erro específico por etapa. MainActivity mantém a verificação de sessão.
4. H2 local em arquivo para evitar perda das chaves públicas. Mudança exige reinício manual e eventual migração/recadastro de dados em memória.
5. Testes de contrato HTTP, discoverable login, rejeição de identidade/handle e sessão; testes Android com provedor fake, sem criar passkey real nem enviar e-mail.
