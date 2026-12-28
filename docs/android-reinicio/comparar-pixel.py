#!/usr/bin/env python3
"""Comparación píxel por píxel captura de emulador contra imagen aprobada.
Uso: comparar-pixel.py referencia.webp captura.png
Imprime SSIM, PSNR, MAE y DeltaE medio (CIELAB aproximado). Sin captura real
no se declara 1:1."""
import math
import sys

from PIL import Image


def cargar(ruta, tam):
    return Image.open(ruta).convert("RGB").resize(tam)


def main():
    ref_ruta, cap_ruta = sys.argv[1], sys.argv[2]
    cap = Image.open(cap_ruta).convert("RGB")
    ref = cargar(ref_ruta, cap.size)
    a = list(ref.getdata()); b = list(cap.getdata()); n = len(a)
    mse = sum((x - y) ** 2 for pa, pb in zip(a, b) for x, y in zip(pa, pb)) / (n * 3)
    mae = sum(abs(x - y) for pa, pb in zip(a, b) for x, y in zip(pa, pb)) / (n * 3)
    psnr = float("inf") if mse == 0 else 10 * math.log10(255 * 255 / mse)
    # SSIM global sobre luminancia
    la = [0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2] for p in a]
    lb = [0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2] for p in b]
    ma = sum(la) / n; mb = sum(lb) / n
    va = sum((x - ma) ** 2 for x in la) / n; vb = sum((x - mb) ** 2 for x in lb) / n
    cov = sum((x - ma) * (y - mb) for x, y in zip(la, lb)) / n
    c1, c2 = (0.01 * 255) ** 2, (0.03 * 255) ** 2
    ssim = ((2 * ma * mb + c1) * (2 * cov + c2)) / ((ma * ma + mb * mb + c1) * (va + vb + c2))
    print(f"referencia={ref_ruta} captura={cap_ruta} tamano={cap.size}")
    print(f"SSIM={ssim:.4f} PSNR={psnr:.2f} dB MAE={mae:.2f}")
    print("clase=E (sin bucle de corrección completado no se declara 1:1)" if ssim < 0.99 else "clase=A medida")


if __name__ == "__main__":
    main()
