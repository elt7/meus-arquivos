# Meus Arquivos

Gerenciador de arquivos nativo, ultraleve e **100% offline** para Android, com visual inspirado no Samsung My Files (One UI).

Versão: **1.0.2** (`versionCode` 3)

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

## Publicação assinada (GitHub Actions)

O workflow `.github/workflows/build-release.yml` executa testes e gera APKs de teste em pull requests e pushes em `main`. Para publicar uma nova release, execute manualmente o workflow em `main` com `publish=true`. A publicação exige a chave de produção correspondente ao certificado verificado, confere pacote e versões e recusa tags ou releases existentes.

| Secret | Conteúdo |
| --- | --- |
| `MEUS_ARQUIVOS_KEYSTORE_BASE64` | Keystore PKCS12 em Base64 |
| `MEUS_ARQUIVOS_KEYSTORE_PASSWORD` | Senha do keystore |
| `MEUS_ARQUIVOS_KEY_ALIAS` | Alias da chave |
| `MEUS_ARQUIVOS_KEY_PASSWORD` | Senha da chave |

Os quatro secrets são exigidos para publicar. Nos builds de teste, o CI cria um keystore PKCS12 efêmero sem acessar esses secrets. Não use APKs de teste para atualizar uma instalação de produção.

## Changelog

### 1.0.2

- Publicação manual protegida, com validação de identidade e assinatura do APK.
- Preserva tags e releases existentes; nenhum novo recurso de interface.

## Licença

Uso pessoal / código do repositório `elt7/meus-arquivos`.
