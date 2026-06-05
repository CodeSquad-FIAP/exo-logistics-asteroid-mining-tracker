#!/usr/bin/env python3
"""
Simulador de Telemetria Espacial — Modo Streaming
Global Solution 2026/1 — FIAP

Uso:
    python sensor_simulator.py                       # modo unico
    python sensor_simulator.py --stream --lote 1     # modo continuo
    python sensor_simulator.py --stream --lote 1 --api http://localhost:5198
"""

import argparse
import json
import math
import random
import time
import sys
from dataclasses import dataclass, asdict
from datetime import datetime, timezone
from urllib import request, error


@dataclass
class SensorPayload:
    idLote: int
    temperaturaCelsius: float
    integridadeEstruturalPct: float
    altitudeKm: float


def gerar_leitura(t: int, lote_id: int = 1) -> SensorPayload:
    """
    Gera uma leitura realista de reentrada atmosferica.
    t = passo da simulacao (0, 1, 2, ...)
    """
    # Temperatura: sobe ate ~1700°C no meio e depois cai
    temperatura = 800 + 1000 * math.sin(t * math.pi / 70) + random.gauss(0, 30)
    temperatura = max(800, min(1800, temperatura))

    # Integridade: cai quando temperatura > 1200
    if temperatura > 1200:
        integridade = 100.0 - (temperatura - 1200) * 0.25
    else:
        integridade = 100.0
    integridade = max(0, min(100, integridade))

    # Altitude: 400km -> 0km
    altitude = max(0, 400 - (t * 3.33))

    return SensorPayload(
        idLote=lote_id,
        temperaturaCelsius=round(temperatura, 2),
        integridadeEstruturalPct=round(integridade, 2),
        altitudeKm=round(altitude, 2),
    )


def enviar_para_api(payload: SensorPayload, api_url: str) -> bool:
    """Envia leitura para a API via POST."""
    url = f"{api_url}/api/telemetria"
    data = json.dumps(asdict(payload)).encode("utf-8")
    req = request.Request(url, data=data, headers={"Content-Type": "application/json"})
    try:
        resp = request.urlopen(req, timeout=5)
        return resp.status == 201
    except (error.URLError, error.HTTPError, ConnectionError) as e:
        print(f"  [!] API offline: {e}")
        return False


def modo_unico():
    """Gera e exibe uma unica leitura."""
    payload = gerar_leitura(0, 1)
    print(json.dumps(asdict(payload), indent=2))


def modo_stream(lote_id: int, api_url: str, intervalo: float = 2.0):
    """Gera leituras continuamente para TODOS os lotes (1 a 4)."""
    lotes = [1, 2, 3, 4]
    print(f"[STREAM] Telemetria para TODOS os lotes: {lotes}")
    print(f"   API: {api_url}")
    print(f"   Intervalo: {intervalo}s")
    print(f"   Pressione Ctrl+C para parar\n")

    t = 0
    ciclo = 0
    try:
        while True:
            for lote_atual in lotes:
                payload = gerar_leitura(t + ciclo, lote_atual)
            timestamp = datetime.now(timezone.utc).isoformat()

            # Determina status visual
            temp = payload.temperaturaCelsius
            if temp > 1650:
                status_icon = "CRITICO"
            elif temp > 1200:
                status_icon = "ATENCAO"
            else:
                status_icon = "NOMINAL"

            # Envia para API
            ok = enviar_para_api(payload, api_url)

            # Exibe
            print(f"[{timestamp[11:19]}] {status_icon} | "
                  f"Temp: {payload.temperaturaCelsius:>7.1f}°C | "
                  f"Integ: {payload.integridadeEstruturalPct:>5.1f}% | "
                  f"Alt: {payload.altitudeKm:>6.1f}km | "
                  f"{'OK' if ok else 'FAIL'}")

            t += 1
            time.sleep(intervalo)

    except KeyboardInterrupt:
        print(f"\n[STOP]  Streaming encerrado. Total de leituras: {t}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Simulador de Telemetria Espacial")
    parser.add_argument("--stream", action="store_true", help="Modo continuo (streaming)")
    parser.add_argument("--lote", type=int, default=1, help="ID do lote para simular")
    parser.add_argument("--api", type=str, default="http://localhost:5198", help="URL base da API")
    parser.add_argument("--intervalo", type=float, default=2.0, help="Intervalo entre leituras (segundos)")

    args = parser.parse_args()

    if args.stream:
        modo_stream(args.lote, args.api, args.intervalo)
    else:
        modo_unico()
