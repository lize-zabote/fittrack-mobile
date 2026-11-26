#!/usr/bin/env python3
"""Cria uma conta de teste com poucos dados: bom para mostrar o app do zero.

Uso:  python3 scripts/popular_simples.py [URL_BASE]      (padrão: http://localhost:8080/api/v1)

Conta: teste@fittrack.demo, senha teste2026 (se já existir, o script não faz nada).
Dados: 2 treinos realizados nesta semana, 1 treino planejado e 1 meta com um progresso.
"""
from api_fittrack import chamar, exigir, dia, criar_conta, carregar_catalogo

EMAIL = "teste@fittrack.demo"
SENHA = "teste2026"

token = criar_conta("Usuário Teste", EMAIL, SENHA)
if token is None:
    print(f"A conta {EMAIL} já existe; nada a fazer.")
    raise SystemExit(0)
catalogo = carregar_catalogo(token)
mus, ex_mus = catalogo["Musculação"]
cam, ex_cam = catalogo["Caminhada"]

exigir(201, chamar("POST", "/treinos", {
    "titulo": "Treino A - Pernas", "data": dia(-1), "modalidadeId": mus, "duracaoMin": 45,
    "intensidade": "MODERADA", "exercicios": [
        {"exercicioId": ex_mus["Agachamento livre"], "ordem": 1, "series": 3, "repeticoes": 12, "cargaKg": 20},
        {"exercicioId": ex_mus["Leg press 45°"], "ordem": 2, "series": 3, "repeticoes": 12, "cargaKg": 60}]},
    token), "criar treino")
exigir(201, chamar("POST", "/treinos", {
    "titulo": "Caminhada no parque", "data": dia(0), "modalidadeId": cam, "duracaoMin": 30,
    "intensidade": "LEVE", "exercicios": [
        {"exercicioId": ex_cam["Caminhada leve"], "ordem": 1, "distanciaKm": 2.5, "tempoSeg": 1800}]},
    token), "criar treino")
exigir(201, chamar("POST", "/treinos", {
    "titulo": "Treino B - Superiores", "data": dia(2), "modalidadeId": mus, "duracaoMin": 45,
    "intensidade": "MODERADA", "exercicios": [
        {"exercicioId": ex_mus["Supino reto"], "ordem": 1, "series": 3, "repeticoes": 10, "cargaKg": 15}]},
    token), "criar treino")

meta = exigir(201, chamar("POST", "/metas", {
    "titulo": "Caminhar 5 km", "tipo": "DISTANCIA", "valorInicial": 2.0, "valorAlvo": 5.0,
    "unidade": "km", "dataInicio": dia(-7), "dataLimite": dia(30)}, token), "criar meta")
exigir(201, chamar("POST", f"/metas/{meta['id']}/progresso", {"data": dia(0), "valor": 2.5}, token),
       "registrar progresso")

print(f"Pronto. Entre com {EMAIL} e a senha {SENHA}.")
