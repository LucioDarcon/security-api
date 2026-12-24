---
name: spec-driven
description: Especificar e implementar funcionalidades desta API Kotlin e Spring Boot com requisitos rastreáveis, contratos HTTP, critérios de aceitação, plano e tarefas em specs.
---

# Desenvolvimento orientado por especificação

Leia `AGENTS.md`, `specs/README.md` e a spec relevante antes de alterar comportamento. Inspecione código, testes e diff para separar comportamento observado de requisito proposto.

## Fluxo

1. Para uma funcionalidade nova, crie `specs/NNN-nome/spec.md`, `plan.md` e `tasks.md`. Use o próximo número disponível. Para ajuste de funcionalidade já especificada, atualize seus documentos.
2. Na spec, registre objetivo, escopo, estado atual com caminhos de evidência, requisitos identificados, contrato HTTP, critérios Given/When/Then, riscos e decisões pendentes. Não invente respostas de produto ou marque requisito futuro como comportamento atual.
3. No plano, associe requisitos a componentes Kotlin, persistência, transações, migrações, compatibilidade de DTOs/clientes e estratégia de testes. Registre escolhas relevantes e alternativas apenas quando ajudam a avaliar a decisão.
4. Nas tarefas, associe cada item a requisitos e evidência de conclusão. Implemente incrementos verificáveis quando o pedido autorizar implementação. Um pedido de documentação não autoriza automaticamente executar todo o backlog.
5. Execute verificações proporcionais à mudança. Para código, use o Gradle wrapper na raiz; isole banco e email nos testes. Registre falhas reais e limitações sem fabricar resultados.
6. Revise spec, implementação e testes juntos. Marque tarefas concluídas somente com evidência. Na entrega, informe comportamento alterado, validação e decisões que ainda impedem conclusão.

Use a skill `secure-fido2` em mudanças nas cerimônias de autenticação. Se não estiver carregada, leia `../secure-fido2/SKILL.md`. Para correções pequenas, mantenha documentação proporcional; não crie um pacote de specs para formatação ou manutenção sem mudança de comportamento. Peça esclarecimento somente quando a decisão afeta produto, segurança ou compatibilidade e não pode ser inferida; continue o trabalho independente.
