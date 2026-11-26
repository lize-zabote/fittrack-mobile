"""Funções usadas pelos scripts de população (só biblioteca padrão do Python)."""
import json
import sys
import urllib.error
import urllib.request
from datetime import date, timedelta

BASE = (sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080/api/v1").rstrip("/")
HOJE = date.today()


def chamar(metodo, caminho, corpo=None, token=None):
    """Faz a requisição e devolve (status, json da resposta)."""
    pedido = urllib.request.Request(BASE + caminho, method=metodo)
    pedido.add_header("Content-Type", "application/json")
    if token:
        pedido.add_header("Authorization", "Bearer " + token)
    dados = json.dumps(corpo).encode() if corpo is not None else None
    try:
        with urllib.request.urlopen(pedido, dados) as r:
            texto = r.read().decode()
            return r.status, (json.loads(texto) if texto else None)
    except urllib.error.HTTPError as e:
        return e.code, json.loads(e.read().decode() or "null")
    except urllib.error.URLError:
        sys.exit(f"Não foi possível acessar {BASE}. A API está rodando?")


def exigir(status_esperado, resposta, oque):
    status, corpo = resposta
    if status != status_esperado:
        sys.exit(f"Erro ao {oque}: {status} {corpo}")
    return corpo


def dia(delta):
    """Data de hoje deslocada em dias, no formato da API (aaaa-mm-dd)."""
    return (HOJE + timedelta(days=delta)).isoformat()


def criar_conta(nome, email, senha):
    """Cria a conta e devolve o token; se o e-mail já existir, devolve None."""
    status, resp = chamar("POST", "/auth/cadastro", {
        "nome": nome, "email": email, "senha": senha, "confirmacaoSenha": senha,
        "aceiteTermos": True, "consentimentoDadosSaude": True})
    if status == 409:
        return None
    if status != 201:
        sys.exit(f"Erro ao criar a conta: {status} {resp}")
    return resp["token"]


def carregar_catalogo(token):
    """nome da modalidade -> (id, {nome do exercício: id})"""
    _, modalidades = chamar("GET", "/modalidades", token=token)
    catalogo = {}
    for m in modalidades:
        _, exercicios = chamar("GET", f"/modalidades/{m['id']}/exercicios", token=token)
        catalogo[m["nome"]] = (m["id"], {e["nome"]: e["id"] for e in exercicios})
    return catalogo
