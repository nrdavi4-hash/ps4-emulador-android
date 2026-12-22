
# PS4 Emulator Android

Projeto experimental de pesquisa para desenvolver uma arquitetura de emulação de PlayStation 4 no Android.

## Estado atual — v0.2.0

- Aplicativo Android em Kotlin.
- Núcleo nativo em C++17.
- Seleção de arquivos pelo Android Storage Access Framework.
- Reconhecimento básico de arquivos PKG.
- Inspeção de cabeçalhos ELF64.
- Pipeline de compilação Android.

## Limitações

Esta versão NÃO executa jogos de PS4.

Ainda não implementa:
- CPU x86-64 completa.
- Kernel e serviços do PS4.
- Firmware.
- GPU e APIs gráficas do PS4.
- Descriptografia e instalação de PKG.
- Compatibilidade com jogos comerciais.

## Requisitos

- Android Studio.
- Android SDK 35.
- NDK com suporte a C++17.
- JDK 17.
- Gradle 8.9.

## Arquitetura

O projeto usa Kotlin para a interface Android e C++ para componentes nativos.

## Aviso

Projeto independente, sem afiliação com a Sony.
