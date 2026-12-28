# Meus Arquivos

Gerenciador de arquivos nativo, ultraleve e **100% offline** para Android, com visual inspirado no Samsung My Files (One UI).

Versão: **1.0.0** (`versionCode` 1)

## Recursos

- Tela inicial com pesquisa, arquivos recentes, categorias, armazenamento interno e favoritos
- Navegação por pastas com breadcrumbs, ordenação, arquivos ocultos e tema (Sistema / Claro / Escuro)
- Seleção múltipla: mover, copiar, compartilhar, excluir, renomear, compactar/extrair ZIP, detalhes com SHA-256
- Área de transferência com **Colar aqui**, tratando conflitos de nome (`arquivo (1).txt`)
- Abertura via `FileProvider` e opção **Abrir com…**, inclusive para o **Leitor PDF & TXT**
- Extração ZIP com proteção contra Zip Slip

## Privacidade

O aplicativo é 100% offline:

- sem `INTERNET`
- sem `ACCESS_NETWORK_STATE`
- apenas permissões de armazenamento (`MANAGE_EXTERNAL_STORAGE` no Android 11+; `READ`/`WRITE_EXTERNAL_STORAGE` até o Android 10)

## Requisitos

- Android 8.0 (API 26) ou superior
- JDK 17 para compilar

## Compilar

```bash
./gradlew testDebugUnitTest assembleDebug assembleRelease
```

Os APKs saem em:

- `app/build/outputs/apk/debug/`
- `app/build/outputs/apk/release/`

O build `release` usa R8 (`minifyEnabled` + `shrinkResources`).

## Assinatura opcional (GitHub Actions)

O workflow `.github/workflows/build-release.yml` testa, gera APKs e, no push em `main`, publica a release `v1.0.0` com `meus-arquivos-v1.0.0.apk`.

| Secret | Conteúdo |
| --- | --- |
| `MEUS_ARQUIVOS_KEYSTORE_BASE64` | Keystore PKCS12 em Base64 |
| `MEUS_ARQUIVOS_KEYSTORE_PASSWORD` | Senha do keystore |
| `MEUS_ARQUIVOS_KEY_ALIAS` | Alias da chave |
| `MEUS_ARQUIVOS_KEY_PASSWORD` | Senha da chave |

Se os secrets não existirem, o CI cria um keystore PKCS12 efêmero só para aquele job.

## Licença

Uso pessoal / código do repositório `elt7/meus-arquivos`.
