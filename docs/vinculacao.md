# Vincular o Business 2 como aparelho adicional

O objetivo é que o aplicativo oficial registre o número e autorize a sessão do segundo app. O Business 2 acessará a conta que aprovar o QR. Para testar com outro número, use a instalação oficial que já tem esse número registrado.

## No Morphe e no POCO

1. No Morphe, selecione os arquivos da versão 2.26.49.1 e habilite somente **Segunda instalação**. Essa combinação mantém as telas e recursos visuais de origem. Para atualizar o clone existente, use a mesma chave de assinatura.
2. Abra o Business 2. Para identificar o app certo quando ambos têm o mesmo ícone, use o script abaixo.
3. Na configuração inicial, procure no menu a opção de conectar como aparelho adicional. O texto pode variar. Se aparecer um QR, autorize com o WhatsApp Business oficial da conta de teste em **Dispositivos conectados**. Como o POCO não consegue apontar a câmera para a própria tela, use outro aparelho como principal ou mostre a tela do clone em um monitor local durante a leitura. Mantenha o QR privado.
4. Confirme no principal que um dispositivo apareceu. No clone, confira a sincronização e teste envio e recebimento com um contato de teste. O aparecimento da tela de vinculação, sozinho, não confirma uma sessão funcional.

## Evidência da versão examinada

No manifesto do Business 2.26.49.1, RegisterAsCompanionActivity e CompanionBootstrapActivity são telas internas, sem filtro de intent nem exportação explícita. O launcher público é com.whatsapp.Main. O teste usa esse launcher e a navegação normal oferecida pelo app. O patch 0.1.0 já publicado não foi modificado.

No aparelho examinado anteriormente, “Concordar e continuar” levou a RegisterPhone e ao erro “Please set reporter for SecurePendingIntent library”. Caso o app feche antes de oferecer a vinculação, registre **bloqueado antes do QR**. A seleção mínima ainda precisa ser testada. A falha de inicialização, a exibição do QR e a aceitação do cliente pelo serviço são verificações distintas.

## Acompanhar pelo Windows

Com Python 3, depuração USB autorizada e o POCO conectado, execute a partir da raiz do repositório:

```cmd
py -3 tools\testar_vinculacao.py
```

O script abre somente com.whatsapp.w4a e, por um minuto, mostra os nomes das telas que o Android informa como ativas. Não lê QR, SMS nem conversas. Uma tela muito breve pode escapar da amostragem. Se o app fechar, confira o registro de crash logo após o toque:

```cmd
C:\Android\platform-tools\adb.exe logcat -b crash -d -t 150
```

[Como vincular um dispositivo pelo WhatsApp Business](https://faq.whatsapp.com/878854700132604/?cms_platform=android&locale=pt_BR)
