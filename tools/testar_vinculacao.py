"""Observe o fluxo nativo do segundo Business no Android, sem ler o conteúdo da tela."""
import argparse
import re
import shutil
import subprocess
import sys
import time
from pathlib import Path

PACOTE = "com.whatsapp.w4a"
PRINCIPAL = "com.whatsapp.Main"
TELAS = {
    "RegisterPhone": "cadastro do telefone",
    "RegisterAsCompanionActivity": "vinculação como aparelho adicional",
    "CompanionBootstrapActivity": "preparação da sessão adicional",
}


def observar(adb, serial, segundos):
    prefixo = [adb] + (["-s", serial] if serial else [])

    def executar(*args):
        result = subprocess.run(prefixo + list(args), capture_output=True, text=True,
                                errors="replace", timeout=20)
        if result.returncode:
            raise RuntimeError(result.stderr.strip() or "ADB falhou")
        return result.stdout

    if "package:" not in executar("shell", "pm", "path", PACOTE):
        raise RuntimeError("Instale a segunda instalação antes de iniciar o teste.")
    inicio = executar("shell", "am", "start", "-W", "-a", "android.intent.action.MAIN",
                      "-c", "android.intent.category.LAUNCHER", "-n", PACOTE + "/" + PRINCIPAL)
    if "Error:" in inicio or "Status: timeout" in inicio:
        raise RuntimeError("O Android não confirmou a abertura do segundo app.")
    print("No POCO, procure a opção nativa de conectar como aparelho adicional.", flush=True)
    ultimo = None
    fim = time.monotonic() + segundos
    while time.monotonic() < fim:
        for linha in executar("shell", "dumpsys", "activity", "activities").splitlines():
            if not re.search(r"\b(?:topResumedActivity|mResumedActivity|ResumedActivity)\b", linha):
                continue
            match = re.search(r"\b" + re.escape(PACOTE) + r"/([\w.$]+)", linha)
            if match:
                tela = match[1].rsplit(".", 1)[-1]
                if tela != ultimo:
                    print("Tela observada:", TELAS.get(tela, tela), flush=True)
                    ultimo = tela
                break
        time.sleep(1)
    print("Teste encerrado. Confirme visualmente se o QR apareceu e se houve sincronização.")


if __name__ == "__main__":
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--adb", default=shutil.which("adb") or str(Path("C:/Android/platform-tools/adb.exe")))
    p.add_argument("--serial", help="Dispositivo quando houver mais de um conectado")
    p.add_argument("--segundos", type=int, default=60)
    args = p.parse_args()
    if args.segundos <= 0:
        p.error("--segundos deve ser positivo")
    try:
        observar(args.adb, args.serial, args.segundos)
    except (OSError, RuntimeError, subprocess.TimeoutExpired) as erro:
        sys.exit(str(erro))
