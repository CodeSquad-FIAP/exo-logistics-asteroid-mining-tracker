# Simulador de Telemetria Espacial — Global Solution 2026/1
# Simula sensores do módulo de carga durante reentrada atmosférica

import argparse
import json
import math
import random
import time
from dataclasses import dataclass, asdict
from datetime import datetime, timezone


@dataclass
class SensorPayload:
    lote_id: str
    missao_id: str
    timestamp: str
    temperatura_celsius: float
    integridade_estrutural_pct: float
    altitude_km: float
    status: str
    coordenadas: dict


def generate_reading(t: int, lote_id: str = "GS-2026-01") -> SensorPayload:
    temperatura = 800 + 1000 * math.sin(t * math.pi / 70) + random.gauss(0, 50)
    temperatura = max(800, min(1800, temperatura))

    if temperatura > 1200:
        integridade = 100.0 - (temperatura - 1200) * 0.3
    else:
        integridade = 100.0
    integridade = max(0, min(100, integridade))

    altitude = max(0, 400 - (t * 3.33))

    if integridade < 15:
        status = "PERDA_TOTAL"
    elif temperatura > 1650:
        status = "CRITICO"
    elif temperatura > 1000:
        status = "ATENCAO"
    else:
        status = "NOMINAL"

    return SensorPayload(
        lote_id=lote_id,
        missao_id="EXO-LOG-MINING-01",
        timestamp=datetime.now(timezone.utc).isoformat(),
        temperatura_celsius=round(temperatura, 2),
        integridade_estrutural_pct=round(integridade, 2),
        altitude_km=round(altitude, 2),
        status=status,
        coordenadas={
            "latitude": round(random.uniform(-90, 90), 4),
            "longitude": round(random.uniform(-180, 180), 4)
        }
    )


def send_to_api(payload: SensorPayload, api_url: str) -> bool:
    try:
        import requests
        response = requests.post(
            api_url.rstrip("/") + "/api/telemetria",
            json=asdict(payload), timeout=5
        )
        sucesso = 200 <= response.status_code < 300
    except (ConnectionError, ImportError, Exception):
        sucesso = False

    try:
        with open("leituras.json", "a+", encoding="utf-8") as f:
            f.seek(0)
            conteudo = f.read().strip()
            dados = json.loads(conteudo) if conteudo else []
            dados.append(asdict(payload))
            f.seek(0)
            f.truncate()
            json.dump(dados, f, indent=2, ensure_ascii=False)
    except Exception:
        pass

    return sucesso


def main():
    parser = argparse.ArgumentParser(description="Simulador de Telemetria Espacial")
    parser.add_argument("--api-url", default="http://localhost:5000",
                        help="URL base da API de telemetria")
    parser.add_argument("--lote-id", default="GS-2026-01",
                        help="Identificador do lote de sensores")
    parser.add_argument("--fast", action="store_true",
                        help="Pula o sleep entre leituras para testes")
    args = parser.parse_args()

    print(f"{'Tempo(s)':<10} {'Temp(°C)':<12} {'Integridade(%)':<15} {'Altitude(km)':<12} {'Status':<15}")
    print("=" * 64)

    for t in range(0, 121, 5):
        payload = generate_reading(t, lote_id=args.lote_id)
        print(f"{t:<10} {payload.temperatura_celsius:<12} {payload.integridade_estrutural_pct:<15} {payload.altitude_km:<12} {payload.status:<15}")

        online = send_to_api(payload, args.api_url)
        if not online:
            print(f"  [OFFLINE] dado salvo localmente (t={t}s)")

        if not args.fast and t < 120:
            time.sleep(5)

    print("\nSimulação concluída.")


if __name__ == "__main__":
    main()
