# Instruções do projeto

Esta raiz contém a API Kotlin/Spring Boot DroidDetective. Execute o Gradle wrapper aqui, não na pasta externa `api`.

## Skills locais

- `.agents/skills/secure-fido2/SKILL.md`: use para desenvolver ou revisar cadastro, autenticação, credenciais, challenges e integração FIDO2/WebAuthn.
- `.agents/skills/spec-driven/SKILL.md`: use para novas funcionalidades ou mudanças de comportamento com requisitos e critérios rastreáveis.

Leia somente as skills relevantes ao pedido. As specs ficam em `specs/`; a primeira trata do endurecimento de FIDO2 e descreve requisitos ainda não implementados.

Preserve alterações preexistentes. Nunca registre segredos de configuração nem envie email real em testes. Ao alterar código executável, rode `.\gradlew.bat test` com ambiente isolado e relate bloqueios reais. Documentação e skills podem ser verificadas sem executar a aplicação.
