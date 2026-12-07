# Validação e instalação de teste

## Evidência obtida

Entrada Business 2.26.49.1, versionCode 264900103. Foram encontrados os três arquivos já enviados, com o mesmo pacote, versionCode e certificado correspondente para Android 13 ou superior. A assinatura dos três foi conferida pelo apksigner.

| Entrada | SHA-256 |
| --- | --- |
| Base | d762bb510f23efc9fd54177dca7c9378f7485f0f7e0ce1d7cf026c954de074d4 |
| config.arm64_v8a | 836dbcff35c2c03f6cb9fc928d3f36dc27f53d9ccead5d3ca1d4d4b946c819c5 |
| config.xxhdpi | 02b5461eb6966cf0451ba9ad7829596b82abe3d80835d2fa6df3ddd33202677f |

O Morphe Desktop 2.6.3 reuniu os três módulos e reconstruiu o APK com os seis patches. Uma leitura independente do manifesto binário e de resources.arsc confirmou as alterações na versão testada. Os três XMLs de contas e contatos passaram a usar o pacote novo ou os MIME novos. O launcher passou a usar WhatsApp Business 2 e a opção de ícone 01 resolveu para 0x7f080317. Os 11 provedores declarados e seis permissões próprias passaram para a identidade do clone.

As duas entradas de fundo resultaram em #FFF5F7F6 no modo padrão e #FF000000 em night. A entrada de destaque resultou em #FF006B60 e #FF6AE0C8. Telas desenhadas diretamente pelo app podem usar outras cores. O pacote de patches foi conferido quanto à integridade ZIP, DEX, classes JVM e metadados dos seis patches.

| Teste | Situação |
| --- | --- |
| Compilar, carregar o pacote no Desktop e aplicar os patches | Verificado com os arquivos acima. |
| Alinhamento e assinatura usando chave temporária de laboratório | Verificados com Android Build Tools 36. A chave definitiva pertence ao usuário. |
| Ler o pacote de patches e gerar o aplicativo no Morphe | Confirmado pelo usuário em 06/12/2026. Seleção de patches ainda não informada. |
| Instalação e primeira abertura | O usuário conseguiu abrir o app e ver a tela inicial. Observou um ícone preto. |
| Avançar no cadastro | Ao tocar em “Concordar e continuar”, o app fecha. Log recebido em 07/12/2026: RegisterPhone.onCreate falha com IllegalArgumentException e a mensagem `Please set reporter for SecurePendingIntent library`. A biblioteca informa que seu reporter não foi configurado. A origem dessa condição ainda não foi determinada. Autenticação ainda não avaliada. |
| Coexistência e atualização por cima | Pendentes de verificação no aparelho. |
| Catálogo, etiquetas, respostas rápidas, saudação, ausência e perfil | Pendentes de sessão autenticada. |
| Conversas, envio de mídia, documentos, áudio, chamadas e vídeo | Pendentes de teste de envio e recebimento com outro participante. |
| Status, comunidades, notificações, links, contatos e dispositivos conectados | Pendentes. Testar também após reiniciar o aparelho e com o outro Business aberto. |
| Backup, restauração, persistência após atualização | Pendentes. Usar dados descartáveis de uma conta secundária. |

## Windows 11

Use JDK 21 e uma versão do Morphe Desktop que aceite APKS. Para reproduzir a configuração verificada, use 2.6.3. No Manager, importe o .mpp como fonte local e selecione o pacote de entrada completo. Para reproduzir pelo Desktop, salve o bundle de patches e o JAR do Desktop junto aos três APKs. O bloco abaixo usa PowerShell, parte de C:\WhatsAppBusiness e produz um APK sem assinatura.

```powershell
Set-Location C:\WhatsAppBusiness
$parts = 'base.apk', 'split_config.arm64_v8a.apk', 'split_config.xxhdpi.apk'
foreach ($part in $parts) { if (!(Test-Path $part)) { throw "Arquivo ausente: $part" } }
Compress-Archive -LiteralPath $parts -DestinationPath 'business-input.zip' -Force
Copy-Item 'business-input.zip' 'business-input.apks' -Force
java -jar morphe-desktop-2.6.3-all.jar patch -p patches-0.1.0.mpp --exclusive -e 'Segunda instalação' -e 'Nome no launcher' --unsigned -o business2-unsigned.apk business-input.apks
if ($LASTEXITCODE -ne 0) { throw 'Falha ao aplicar patches' }
```

### Chave permanente

Escolha um diretório privado para as chaves. Crie uma chave de produção apenas no primeiro uso. Guarde o arquivo e a senha em cópias protegidas e independentes. Registre também o alias e a impressão digital pública SHA-256. Para recuperar a identidade de assinatura, restaure a mesma keystore com a senha e confira essa impressão antes da atualização. Gerar outra chave com o mesmo alias não recupera a identidade.

```powershell
$keyDir = Join-Path $env:USERPROFILE 'Business2-Keys'
$key = Join-Path $keyDir 'business2.p12'
New-Item -ItemType Directory -Path $keyDir -Force | Out-Null
if (!(Test-Path $key)) {
    keytool -genkeypair -storetype PKCS12 -keystore $key -alias business2 -keyalg RSA -keysize 3072 -validity 10000
    if ($LASTEXITCODE -ne 0) { throw 'Falha ao criar a chave' }
}
keytool -list -v -keystore $key -alias business2
```

Ajuste a pasta de Build Tools à sua instalação. Alinhe antes de assinar. A verificação é feita no arquivo final. V1 assina entradas do JAR, v2 e v3 protegem a estrutura do APK, e v3 também permite informar histórico de chaves. V4 utiliza um arquivo auxiliar para instalação incremental. O .idsig é dispensável para o fluxo comum abaixo.

```powershell
$bt = Join-Path $env:LOCALAPPDATA 'Android\Sdk\build-tools\36.0.0'
& "$bt\zipalign.exe" -P 16 -f 4 business2-unsigned.apk business2-aligned.apk
if ($LASTEXITCODE -ne 0) { throw 'Falha no alinhamento' }
& "$bt\apksigner.bat" sign --ks $key --ks-key-alias business2 --out business2.apk business2-aligned.apk
if ($LASTEXITCODE -ne 0) { throw 'Falha na assinatura' }
& "$bt\apksigner.bat" verify --verbose --print-certs business2.apk
if ($LASTEXITCODE -ne 0) { throw 'Assinatura inválida' }
$package = & "$bt\aapt2.exe" dump packagename business2.apk
if ($LASTEXITCODE -ne 0 -or "$package".Trim() -ne 'com.whatsapp.w4a') { throw 'Pacote inesperado' }
```

### Teste em aparelho

Use um Android de teste ARM64 com o Business original e um número secundário para testar o registro. Ao instalar uma atualização, confira antes o mesmo pacote, o certificado registrado e versionCode igual ou superior. A persistência também depende da compatibilidade da base de dados. Perda da chave não deve ser resolvida desinstalando uma instalação que contenha conversas importantes.

```powershell
$adb = 'C:\Android\platform-tools\adb.exe'
& $adb devices
& $adb shell pm path com.whatsapp.w4b
& $adb install -r business2.apk
if ($LASTEXITCODE -ne 0) { throw 'Instalação falhou' }
& $adb shell pm path com.whatsapp.w4a
& $adb shell pm path com.whatsapp.w4b
& $adb shell am start -W -n com.whatsapp.w4a/com.whatsapp.Main
```

Registre se o launcher abre, se permanece aberto, se o cadastro aceita o número e se a troca de mensagens funciona. Para testar atualização, crie uma conversa descartável, assine a compilação seguinte com a mesma chave, instale com -r e verifique conversa, catálogo e preferências. Se o serviço recusar o cliente modificado, registre a mensagem exibida e encerre o teste de registro. O app oficial e a conta principal não foram usados neste projeto.

[Documentação do Morphe Desktop](https://github.com/MorpheApp/morphe-desktop/blob/v2.6.3/docs/documentation.md) · [Assinatura no Android](https://developer.android.com/studio/publish/app-signing) · [apksigner](https://developer.android.com/tools/apksigner)

Para repetir a conferência dos seis patches, use Python com androguard 4.x e execute `python tests/verify_business.py base.apk business2.apk` com os seis patches habilitados e suas opções padrão. O APK assinado no laboratório passou nesse teste. As versões com três e seis patches foram assinadas pela mesma chave de laboratório. A atualização instalada e a preservação de conversas ainda precisam de teste.

O pacote em `dist/0.1.0/` é o .mpp extraído da execução 47698204014 do GitHub Actions. O SHA-256 do .mpp é `50b1600cd7206bc0f076a817d30552cca37b9d000eb4ecc186ea18c2f658a62d`. Esse arquivo específico foi aplicado aos três módulos no Desktop, com os seis patches habilitados, e a saída assinada passou pelo verificador.

### Segundo relato no POCO, 07/12/2026

O processo identificado desta vez foi `com.whatsapp.w4b.morphe`. O primeiro era `com.whatsapp.w4a`. Nos dois, `RegisterPhone.onCreate` terminou com `Please set reporter for SecurePendingIntent library`. O relato atual confirma a abertura de uma instalação com outro identificador. A seleção de patches que a gerou e o resultado de um teste isolado da versão `.w4a` continuam desconhecidos. O erro ocorre antes da entrada do número. Nenhum dos dois registros demonstra falha de leitura do QR ou rejeição do número pelo serviço.
