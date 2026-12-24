# Tarefas — 001

Estado: implementação local e testes concluídos; configuração de RP/certificados, teste em aparelho real e banco de produção pendentes.

- [ ] T01 — Resolver RP/origins, UV, email, vinculação, contador/backup e contrato Android; registrar decisões na spec. Requisitos: 02, 04–07. Evidência: decisões e contrato revisados.
- [ ] T02 — Restaurar compatibilidade dos testes com DTOs e substituir attestation fictícia por fixtures WebAuthn válidas; isolar SMTP/banco. Requisito: 08. Evidência: compilação e AC-10.
- [ ] T03 — Implementar Clock, expiração e consumo atômico de challenge vinculado ao fluxo. Requisito: 01. Evidência: AC-01/02, incluindo requisições concorrentes.
- [ ] T04 — Integrar verificação completa de registro/assertion com WebAuthn4J e configuração validada. Requisitos: 02/03. Evidência: AC-03/04/05.
- [ ] T05 — Persistir algoritmo, handle opaco e contador real; adicionar unicidade e política de backup/contador com migração definida. Requisitos: 04/05. Evidência: AC-05/06/07 e teste de migração quando aplicável.
- [ ] T06 — Persistir confirmação de email, prazo/tentativas e exigir autorização de vinculação em conta existente. Requisitos: 04/06. Evidência: AC-06/08.
- [ ] T07 — Corrigir tratamento de senha se mantida, mensagens externas e exposição de dados; versionar mudanças de DTO. Requisito: 07. Evidência: AC-09 e testes de contrato.
- [ ] T08 — Executar suíte completa isolada e validar integração Android e concorrência no banco definido. Requisito: 08. Evidência: comandos/resultados reais e limitações registradas.
- [ ] T09 — Conferir rastreabilidade de requisitos/AC/testes e atualizar estado da spec. Requisitos: 01–08. Evidência: revisão documentada, sem itens concluídos sem prova.

## Evidência da entrega documental inicial (histórico)

Foram criadas as duas skills locais, as instruções do projeto e os documentos spec/plan/tasks. Nenhum endpoint, modelo ou teste foi alterado. A suíte Gradle não foi executada porque a entrega é documental; incompatibilidades dos testes foram identificadas por leitura.

## Evidência da implementação

| Requisitos / tarefa original | Código | Evidência / estado |
| --- | --- | --- |
| FIDO-01 / T03 | FidoService, FidoChallengeRepository, FidoConfiguration | Prazo, consumo e bloqueio pessimista; teste de replay sequencial/concorrente e expiração aprovado em H2 |
| FIDO-02/03 / T04 | WebAuthnManager em FidoService | Origin exata, RP hash, challenge, UV/UP, parsing e assinatura; casos negativos aprovados |
| FIDO-04/05 / T05 | User/FidoCredential e repositórios | Handle opaco, dados COSE, algoritmo e backup persistidos; ES256/RS256 e contador zero testados. Migração do banco real pendente |
| FIDO-06 / T06 | validateEmailCode/resendEmail e EmailService | Confirmação persistida, tentativas e prazo; prova exigida antes do cadastro. Conta completa não admite credencial via cadastro público |
| FIDO-07 / T07 | DTOs, BCrypt, EmailService e RetrofitClient Android | Senha verificável por encoder; códigos/payloads não registrados; contrato Android ajustado |
| FIDO-08 / T02/T08 | FidoControllerTest, testes Android | Fixtures de attestation/assertion reais, SMTP fake, H2 isolado. Testes em dispositivo e banco de destino pendentes |
| Sessão / Android | SessionService, PasskeyClient, PasskeyRepository, Activities | Token de 15 minutos, validação e revogação; login demonstrativo removido; navegação exige confirmação remota |

Comandos aprovados em 2026-10-02:

- API: `.\gradlew.bat test` — sucesso, com SMTP substituído por fake e banco de testes isolado.
- Android: `.\gradlew.bat :app:testDebugUnitTest :droiddetective_protector:testDebugUnitTest :app:lintDebug :droiddetective_protector:lintDebug` — sucesso. Lint ainda relata avisos de UI/estilo; nenhum erro bloqueante.
- Contagem final: 10 testes JVM na API e 18 testes nos módulos Android, sem falhas.
- Android: `:app:assembleDebug` — APK debug gerado com sucesso.
- Android: `:app:preReleaseBuild` sem `RELEASE_BASE_URL` — falha esperada com mensagem de configuração HTTPS; evita empacotar release sem endpoint válido.

T01 depende ainda de domínio/certificados de ambiente. T05 depende de migração definida para o banco escolhido. T08 não está completo no sentido de interoperabilidade com aparelho/provedor reais. Os checkboxes originais permanecem como backlog amplo; a tabela explicita as partes entregues sem declarar validação externa.
