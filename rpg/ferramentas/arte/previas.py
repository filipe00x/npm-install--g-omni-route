"""Pasta das prévias em PNG (não vão para o repositório)."""
import os

PASTA = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'previas')


def caminho_previa(nome):
    os.makedirs(PASTA, exist_ok=True)
    return os.path.join(PASTA, nome)
