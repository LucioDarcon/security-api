# Plano técnico — 001

Estado: implementação local executada; comandos de testes e limites registrados em tasks.md. As seções abaixo preservam o plano original; as decisões finais estão em spec.md.

## Estratégia

Preservar controllers finos e separar orquestração de cerimônias, validação WebAuthn e ciclo de vida do challenge. Usar a versão de WebAuthn4J declarada no build após conferir sua API; não atualizar dependências sem motivo verificado. Configuração tipada deve validar RP/origins/política no ambiente correto e permitir perfil local explícito.

| Requisitos | Componentes e mudança proposta | Evidência esperada |
| --- | --- | --- |
| 01 | FidoChallenge, repositório e FidoService: Clock injetável, vínculo ao fluxo e bloqueio ou atualização condicional para consumo atômico; avaliar isolamento do banco real | AC-01/02 em sequencial e concorrente |
| 02/03 | Serviço dedicado de verificação via WebAuthn4J; eliminar parsing manual como autoridade de segurança; configuração de RP/origins | AC-03/04/05 |
| 04/05 | FidoCredential/User e repositórios: algoritmo, handle opaco, contador, flags de backup quando usadas, unicidade da credencial e titular | AC-05/06/07 |
| 06 | Estado de email no fluxo; confirmação persistida, verificador protegido, limite de tentativas e autorização de vinculação | AC-02/08 |
| 07 | UserService, DTOs e tratamento de exceções: encoder ou retirada versionada da senha; mensagens externas genéricas | AC-09 e testes de contrato |
| 08 | FidoControllerTest, testes de serviços/repositórios e fixtures WebAuthn; SMTP substituído por fake/mock | AC-01 a AC-10 |

## Compatibilidade e persistência

Antes de mudar DTOs, capture contrato esperado pelo Android e resolva `user.name/displayName`, campos extras de usuário e `rawId`. Email não deve ser novo handle; migração de credenciais antigas exige manter associação sem invalidar credenciais silenciosamente. Adicionar algoritmo/backup demanda estratégia para registros existentes; não adivinhar algoritmo apenas pela assinatura.

Definir banco e ferramenta de migração antes de alterar schema de produção. Unicidade de credential ID e vínculo do challenge devem existir no armazenamento. Consumo e atualização da credencial precisam ocorrer na mesma transação com controle de concorrência; falha não pode deixar credencial parcialmente criada. Documentar separadamente como tentativas inválidas são contabilizadas sem rollback apagar o limite. H2 não comprova comportamento de concorrência do banco de produção.

## Validação

Primeiro corrigir os testes incompatíveis com DTOs sem enfraquecer a validação. Criar attestation/assertion reais e fixtures para os algoritmos anunciados. Usar Clock fixo para expiração, barreira de concorrência para replay e fake de email para registrar somente chamadas locais.

Rodar `.\gradlew.bat test` na raiz após alterações executáveis. Validar concorrência no banco de destino quando definido. Integração Android exige teste com RP/origins/certificados reais autorizados; não declarar interoperabilidade apenas com fixtures de JVM. Registrar falhas de build preexistentes separadamente de regressões introduzidas.

## Ordem e limites

Contrato e política → restauração de fixtures/testes → challenge/contexto → verificação completa → persistência/algoritmos → email/vinculação/senha → revisão final. Resolver decisões de produto antes dos incrementos dependentes; os demais podem avançar. Não fazer deploy ou executar migração externa como parte de uma edição local de documentação.
