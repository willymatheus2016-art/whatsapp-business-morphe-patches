# Business Companion Patches

Pacote experimental para o WhatsApp Business 2.26.49.1, compatível com a infraestrutura do Morphe. A prioridade é vincular `com.whatsapp.w4a` como aparelho adicional de uma conta autorizada pelo Business oficial. O [roteiro de vinculação no POCO](docs/vinculacao.md) descreve como testar a exibição do QR e a sincronização. O fluxo ainda está em validação.

[Baixar o pacote experimental 0.1.0](dist/0.1.0/patches-0.1.0.mpp) · [Build verificado no GitHub Actions](https://github.com/willymatheus2016-art/whatsapp-business-morphe-patches/actions/runs/47698204014)

| Patch | Efeito |
| --- | --- |
| Segunda instalação | Ajusta a identidade Android, permissões próprias, provedores, tipo de conta e contratos de contatos. |
| Nome no launcher | Define o nome da aplicação e das entradas do launcher. O padrão é WhatsApp Business 2. |
| Ícone alternativo | Permite escolher entre 14 ícones existentes no APK. Opcional. |
| Fundo claro | Define a cor de fundo usada pelo tema claro. |
| Fundo escuro e AMOLED | Define o fundo noturno, com preto puro por padrão. |
| Cor de destaque | Configura a cor de destaque de cada modo. |

Aplique a um conjunto completo de APKs da mesma versão. A compilação usa JDK 21, o wrapper Gradle e o plugin do template oficial. Para uso local com GitHub Packages, configure as propriedades pessoais `gpr.user` e `gpr.key` conforme o template. Use `gradlew.bat :patches:buildAndroid :patches:generatePatchesList` no Windows. O arquivo fica em `patches/build/libs/`. A integração contínua disponibiliza o pacote como artefato privado. O fluxo Release depende de acionamento manual.

Consulte a [matriz e pesquisa](docs/pesquisa.md) e o [roteiro de validação e assinatura](docs/validacao.md). O histórico fica no [changelog](CHANGELOG.md). A infraestrutura provém do template Morphe, revisão 4373175. A licença GPL e o aviso de marca estão em [LICENSE](LICENSE) e [NOTICE](NOTICE).

<!-- PATCHES_START -->
<!-- PATCHES_END -->
