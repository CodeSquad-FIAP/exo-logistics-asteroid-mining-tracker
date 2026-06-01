# Analisador de Telemetria Espacial — Global Solution 2026/1
# Lê leituras.json e gera relatório de análise

import json
from pathlib import Path


def carregar_leituras(caminho: str = "leituras.json") -> list:
    with open(caminho, "r", encoding="utf-8") as f:
        return json.load(f)


def analisar(leituras: list) -> dict:
    if not leituras:
        return {"erro": "Nenhuma leitura encontrada"}

    temperaturas = [l["temperatura_celsius"] for l in leituras]
    integridades = [l["integridade_estrutural_pct"] for l in leituras]
    integridade_final = integridades[-1] if integridades else 0

    temperatura_media = sum(temperaturas) / len(temperaturas)
    temperatura_pico = max(temperaturas)

    tempo_critico = sum(5 for l in leituras if l["status"] == "CRITICO")

    indice_maior_risco = min(range(len(integridades)),
                             key=lambda i: integridades[i]) if integridades else 0
    leitura_maior_risco = leituras[indice_maior_risco]

    return {
        "temperatura_media_celsius": round(temperatura_media, 2),
        "temperatura_pico_celsius": round(temperatura_pico, 2),
        "tempo_total_critico_s": tempo_critico,
        "integridade_estrutural_final_pct": round(integridade_final, 2),
        "leitura_maior_risco": leitura_maior_risco,
        "total_leituras": len(leituras)
    }


def exportar_relatorio(analise: dict, caminho: str = "relatorio_telemetria.txt"):
    lr = analise.get("leitura_maior_risco", {})
    linhas = [
        "=" * 50,
        "RELATORIO DE TELEMETRIA ESPACIAL",
        "Global Solution 2026/1 - Exo-Logistics",
        "=" * 50,
        "",
        f"Total de leituras:            {analise.get('total_leituras', 'N/A')}",
        f"Temperatura media:            {analise.get('temperatura_media_celsius', 'N/A')} C",
        f"Temperatura de pico maximo:   {analise.get('temperatura_pico_celsius', 'N/A')} C",
        f"Tempo total em CRITICO:       {analise.get('tempo_total_critico_s', 'N/A')} s",
        f"Integridade estrutural final: {analise.get('integridade_estrutural_final_pct', 'N/A')} %",
        "",
        "--- Leitura de Maior Risco ---",
        f"  Timestamp:           {lr.get('timestamp', 'N/A')}",
        f"  Temperatura:         {lr.get('temperatura_celsius', 'N/A')} C",
        f"  Integridade:         {lr.get('integridade_estrutural_pct', 'N/A')} %",
        f"  Altitude:            {lr.get('altitude_km', 'N/A')} km",
        f"  Status:              {lr.get('status', 'N/A')}",
        "",
        "=" * 50,
        "Relatorio gerado automaticamente por data_analysis.py",
        "=" * 50,
    ]

    texto = "\n".join(linhas)
    with open(caminho, "w", encoding="utf-8") as f:
        f.write(texto)
    print(f"Relatorio exportado para: {caminho}")
    for linha in linhas:
        print(linha)


def main():
    caminho = Path(__file__).parent / "leituras.json"
    if not caminho.exists():
        print(f"Arquivo nao encontrado: {caminho}")
        print("Execute primeiro o sensor_simulator.py para gerar leituras.json")
        return

    leituras = carregar_leituras(str(caminho))
    analise = analisar(leituras)

    if "erro" in analise:
        print(analise["erro"])
        return

    caminho_relatorio = Path(__file__).parent / "relatorio_telemetria.txt"
    exportar_relatorio(analise, str(caminho_relatorio))


if __name__ == "__main__":
    main()
