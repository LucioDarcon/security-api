# 002 — Login por passkey e abertura da MainActivity

Pedido: concluir a autenticação após salvar uma passkey. Sintoma informado: mensagem genérica no login. A causa no aparelho ainda não foi observada; não presumir que cadastro no provedor equivale a cadastro concluído na API.

- LOGIN-01: login pode iniciar sem e-mail, permitindo selecionar uma credencial discoverable no provedor. O servidor identifica o usuário pela credencial persistida, exige userHandle correspondente e verifica a assertion completa; e-mail nunca autoriza por si só.
- LOGIN-02: navegar à MainActivity somente após verificação da assertion, recebimento de sessão válida e confirmação de `/fido/session`.
- LOGIN-03: diferenciar falha de conexão, opções, Credential Manager, verificação e sessão; mensagens não incluem payloads, tokens ou dados privados.
- LOGIN-04: banco local guarda cadastros/chaves públicas em arquivo, fora do Git, para sobreviver a reinícios. Dados já perdidos do H2 em memória não são recuperáveis pela passkey; cadastro precisa ser refeito com validação de e-mail.

Contrato: `/fido/auth/options` aceita `{}` ou e-mail opcional; sem e-mail retorna allowCredentials vazio. `/fido/auth/verify` aceita transação e assertion com username opcional. Em transação discoverable, userHandle é obrigatório. Os demais controles de RP, origin, flags, assinatura, expiração e consumo único permanecem.

H2 local passa a `./data/fido2db`. Não reiniciar ou apagar banco ativo automaticamente. Para preservar dados da instância antiga em memória, exportar via H2 console antes do reinício (`SCRIPT TO ...`) e importar no banco novo; não registrar o conteúdo exportado no Git. Banco/SMTP de testes permanecem isolados.

Aceite: assertion correta abre sessão; sem userHandle no modo discoverable, outro titular, assinatura inválida e falha de sessão não permitem navegação. Erros de configuração/RP devem ser apresentados, sem contornar a associação do domínio Android.

Conclusão de cadastro: ao receber confirmação de e-mail válida, o app inicia automaticamente a criação da passkey, finaliza o registro na API e realiza a cerimônia de login. Abre MainActivity e limpa a pilha de cadastro somente após confirmação remota da sessão. Se o login falha após registrar a passkey, a ação Continuar retoma somente autenticação, sem reutilizar a transação de cadastro consumida. O estado de registro é preservado na recriação da Activity. Biometria/PIN e consentimento do provedor continuam exigidos.
