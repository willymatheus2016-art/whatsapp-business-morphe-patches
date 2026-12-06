# Pesquisa técnica, 6 de dezembro de 2026

## Morphe

O template 4373175 define o plugin de settings `app.morphe.patches` 2.1.2, o patcher 2.8.2 no catálogo, Gradle 9.9.3 e JDK 21. O módulo patches expõe propriedades Kotlin de nível superior. Cada patch declara alvo, versões, seleção padrão, opções e um bloco de execução. Dependências entre patches usam `dependsOn`. O carregador lê os patches do bundle. O build Android acrescenta DEX para o Manager. O Desktop carrega as classes JVM. O catálogo público de metadados e a assinatura do bundle têm finalidades distintas da assinatura do APK instalado.

O patcher disponibiliza fingerprints por strings, tipos, formas de método e instruções. Uma correspondência precisa identificar a rotina e o tipo de retorno corretos em cada versão. O nosso pacote usa operações em XML do manifesto e em recursos identificados na tabela da versão examinada. O Desktop 2.6.3 reúne os splits, escolhe os patches, aplica as mudanças e reconstrói o APK, com opção de assinatura separada. O Manager também aceita bundles de splits. Para repositórios privados, a importação do arquivo local evita depender do acesso remoto autenticado do telefone.

[Template](https://github.com/MorpheApp/morphe-patches-template/tree/4373175558b018152dc68025bfde0f9fa3f63da5) · [Patcher](https://github.com/MorpheApp/morphe-patcher/tree/b3ec1e5994373d952c22a72942fab29b100cf672) · [Desktop](https://github.com/MorpheApp/morphe-desktop/blob/v2.6.3/docs/documentation.md) · [Manager](https://github.com/MorpheApp/morphe-manager/tree/main/docs)

## Fontes e portabilidade

A consulta ao catálogo para com.whatsapp encontrou os bundles BOPBOP-glitch e MightyMich. A pesquisa direta no GitHub acrescentou chirag127 e o clone genérico do Morphe, que cita sua origem no ReVanced. A árvore de ReVanced/revanced-patches respondeu HTTP 451 nesta consulta. O fork wizzwuz/WhatsApp-share tinha branch main e nenhuma release própria na consulta. Também foram consultados branches, releases, issues e pull requests desses projetos. O inventário abaixo cobre as revisões consultadas. Forks ou ramos não revisados podem conter trabalho adicional.

### BOPBOP-glitch

O alvo declarado é com.whatsapp 2.26.27.4 experimental. Os oito arquivos contêm código executável em Kotlin, com seleção de métodos no DEX. A licença do repositório é GPLv3. Os resultados abaixo descrevem o código. O uso no aplicativo Messenger não foi testado aqui.

| Arquivo e patch | O que se encontrou | Decisão para Business |
| --- | --- | --- |
| MediaQuality, HD Media | Busca uma string de diagnóstico de vídeo e injeta um retorno inteiro. No Business examinado essa string ocorre em classes13.dex, no método ofuscado QTU.toString(), cujo retorno é String. | A adaptação direta tem tipo incompatível. A preferência nativa de envio é o caminho disponível até validar uma rotina de seleção de qualidade. |
| HideReadReceipts | Modifica o caminho de envio de confirmações. | A preferência oficial de privacidade é a alternativa disponível. O comportamento de grupos e o estado local requerem testes próprios. |
| HideTypingIndicator | Intervém na presença de digitação por fingerprint. | A equivalência de método e o efeito em gravações e notificações do Business permanecem em aberto. |
| FreezeLastSeen | Modifica a emissão de presença. | Examinar as opções oficiais de visto por último e online. Congelamento não validado. |
| AntiRevoke | Altera o processamento da exclusão solicitada pelo remetente. | Fora da condição de preservar as proteções de terceiros. |
| AntiViewOnce | Altera a semântica de mídia temporária. | Mantida a visualização única oficial. |
| LoginFix | Modifica verificações relacionadas ao login do cliente reassinado. | O teste previsto usa autenticação original. |
| AntiDetector | Modifica verificações de ambiente. | Preservadas as verificações de integridade. |

[Código na revisão examinada](https://github.com/BOPBOP-glitch/WhatsApp-share/tree/41d88355fe6eead6f3d7008d76bbecd9e5ba2ba1/patches/src/main/kotlin/app/whatsappmorphe/patches/whatsapp) · [Pull request de publicação](https://github.com/BOPBOP-glitch/WhatsApp-share/pull/1)

### MightyMich

A versão 1.19.0 lista treze patches para o Messenger e versões que incluem 2.26.47.82. Os arquivos de compatibilidade, preferências e imagens também foram identificados. A licença do repositório é GPLv3. As versões publicadas se referem ao Messenger.

| Patch | Arquivo Kotlin | Observação para o Business |
| --- | --- | --- |
| App icon | ChangeAppIcon, WhatsAppIconAssets | Modifica recursos. Foi escrita uma implementação própria que usa os 14 aliases de ícone presentes no Business. |
| Mods settings resources | AddModsSettingsEntry | Acrescenta strings em inglês. Isoladamente não cria uma tela. |
| Mods settings entry | AddModsSettingsEntry | O próprio código descreve a entrada como placeholder e declara dependência do patch de recursos. |
| Enable local backup (manifest) | EnableLocalBackup | Define allowBackup. O manifesto Business já traz true e declara um agente de backup próprio. |
| Enable local backup (gates) | EnableLocalBackup | Depende do patch de manifesto e altera controles do cliente. Backup, chave, nuvem e restauração entre pacotes continuam sem validação. |
| Read receipts | DisableReadReceipts | Localiza candidatos em classes que contêm marcadores de confirmação. O código filtra métodos em tempo de patch. Usar as configurações oficiais enquanto não houver validação. |
| Typing indicator | HideTyping | Modifica candidatos a emitir estado de digitação. Falta confirmar equivalência no Business. |
| Usage data | DisableTelemetry | Modifica rotinas de telemetria. Não há validação de isolamento em relação aos eventos comerciais ou diagnósticos no Business. |
| Remove Meta AI | RemoveMetaAI | Usa várias strings e heurísticas, com modo mais abrangente. Uma aplicação sem erro pode não produzir efeito. |
| Keep deleted messages | KeepDeletedMessages | Afeta a exclusão determinada pelo remetente. Fora do escopo autorizado. |
| View once media | ViewOnceUnlock | Afeta mídia temporária do remetente. Fora do escopo autorizado. |
| MicroG compatibility | MicroGCompatibility | Altera verificações de serviços. O pacote próprio preserva o caminho oficial. |
| Bypass software expired / force update | BypassSoftwareExpired | Atua em restrições de versão e registro. Fora do escopo autorizado. |

[Código por arquivo](https://github.com/mich111discord/MightyMichs-Patches/tree/ae26c394516f3b61519d9096f360478fb391decd/patches/src/main/kotlin/mightymich/morphe/patches/com.whatsapp) · [Release](https://github.com/mich111discord/MightyMichs-Patches/releases/tag/v1.19.0) · [Correção de ícone e comportamento do clone](https://github.com/mich111discord/MightyMichs-Patches/pull/75) · [Relato de erro de registro](https://github.com/mich111discord/MightyMichs-Patches/issues/79)

### chirag127 e clone genérico

Na revisão 7552f29, WhatsAppDualAccountPatch e WhatsAppReadReceiptSpoofPatch declaram STUB, têm TODO de fingerprint e não implementam a transformação prometida. O código do clone genérico do Morphe altera identificadores de manifesto e declara limitações de compatibilidade. O projeto próprio trata separadamente os providers declarados e aqueles que o Business apenas consulta. Ele também trata os três XMLs específicos de contas e contatos. O código de patches dos autores comunitários não foi copiado.

[Arquivos de chirag127](https://github.com/chirag127/morphe-patches/tree/7552f294f2da498eaa671f91787e15ebfa5982df/patches/src/main/kotlin/app/chirag127/morphe/patches/targets/whatsapp) · [Clone genérico e histórico ReVanced](https://github.com/MorpheApp/morphe-patches/blob/49488bb3cdfca4b87a72edac553f19eec1c5bf82/patches/src/main/kotlin/app/morphe/patches/all/misc/clone/CloneAppPatch.kt)

## Alvo Business

| Componente | Observação no 2.26.49.1 |
| --- | --- |
| Entrada | App SmbAppShell, fábrica WaAppComponentFactory, launcher Main e 14 aliases alternativos. Existem classes com prefixo com.whatsapp fora do identificador do produto. |
| Provedores | 11 declarados no application. Outros três aparecem em queries e continuam com a identidade externa. |
| Permissões | Seis declarações próprias, incluindo duas com prefixo com.whatsapp comum. O clone preserva o nível signature em todas. |
| Conta e contatos | A inspeção identificou res/nct.xml, res/nc-.xml e res/ncw.xml. O clone ajusta o tipo de conta e MIME próprios. A authority pública de contatos do Android permanece com o valor original. |
| Código e bibliotecas | 16 DEX, com o nome original presente em 14. Três bibliotecas .so no split ARM64. A busca literal nessas três não encontrou o nome do pacote. Há também payloads e módulos empacotados. Referências construídas em execução continuam possíveis. |
| Recursos de tema | Os nomes de 3.581 cores foram removidos. A inspeção da herança dos estilos identificou as entradas 0x7f060999 e 0x7f0609c7 para fundos, e 0x7f06098b para destaque, em configurações padrão e night. |
| Integrações | Intents públicos, verificação de links, serviços da Meta, sincronização, backup e notificações podem depender da assinatura ou do nome original em código. Isolamento de manifesto não garante isolamento de integrações externas. |

A comparação com o Messenger se baseou no código dos patches e nos alvos documentados pelos autores. Uma comparação binária completa entre duas versões equivalentes dos aplicativos continua pendente.

O leitor de media_upload_quality em Bca.A01 consulta SharedPreferences. A tela converte índices e apresenta mais de dois valores sob configurações diferentes. A relação entre esse valor e a qualidade efetiva do arquivo transmitido permanece pendente de um teste comparativo com uma conta secundária.
