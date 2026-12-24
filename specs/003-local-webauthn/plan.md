# Plano

LOCAL-01/02: acrescentar métodos WebAuthn à CryptoLocal, sem mudar API legada; usar BiometricPrompt de plataforma e parâmetros PSS explícitos. LOCAL-03: codificador CBOR restrito, sem primitivas criptográficas próprias; LocalWebAuthnEncoding testável em JVM. LOCAL-04: anunciar PS256 no FidoService, validar com WebAuthn4J e testes positivos/negativos, sem migração de schema. LOCAL-05/06: PasskeyClient local, índice privado por credencial e seleção de conta, exclusão de backup, BuildConfig RP e UI contextual. SessionStore, repository e controle de navegação permanecem responsáveis por aceitar sessão remota confirmada.

Validar API com SMTP falso/H2 isolado, testes unitários Android dos dois módulos, assembleDebug e lintDebug. Teste instrumentado comprova chave auth-per-use e parâmetros sem pedir código/email real; prompt requer ação humana. Não reiniciar servidor/banco ativo, apagar contas nem reutilizar transações antigas.

LOCAL-07: LocalAuthenticatorHttpTest inicia servidor em porta aleatória, usa HttpClient JDK e o codificador Android copiado como fixture independente dos serializadores WebAuthn4J. O teste verifica persistência e sessão, além dos casos de rejeição. FidoService converte JacksonException (incluindo EOF em CBOR/JSON) em erro de entrada inválida; a verificação criptográfica permanece na biblioteca.
