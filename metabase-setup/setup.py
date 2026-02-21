#!/usr/bin/env python3
import json
import time
import urllib.request
import urllib.error
import sys
import os

METABASE_URL = os.environ.get("METABASE_URL", "http://metabase:3000")
ADMIN_EMAIL = "admin@weather.local"
ADMIN_PASSWORD = "Weather123!"


def api(method, path, data=None, token=None):
    url = f"{METABASE_URL}{path}"
    headers = {"Content-Type": "application/json"}
    if token:
        headers["X-Metabase-Session"] = token
    body = json.dumps(data).encode() if data else None
    req = urllib.request.Request(url, data=body, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            return json.loads(resp.read().decode())
    except urllib.error.HTTPError as e:
        err = e.read().decode() if e.fp else ""
        print(f"  HTTP {e.code} em {method} {path}: {err[:200]}")
        raise
    except urllib.error.URLError as e:
        print(f"  Erro de conexão em {method} {path}: {e.reason}")
        raise


def wait_for_metabase():
    print("Aguardando Metabase inicializar...")
    for i in range(120):
        try:
            req = urllib.request.Request(f"{METABASE_URL}/api/health")
            with urllib.request.urlopen(req, timeout=5) as resp:
                body = json.loads(resp.read().decode())
                if body.get("status") == "ok":
                    print("Metabase pronto!")
                    return True
        except Exception:
            pass
        time.sleep(5)
    print("Timeout aguardando Metabase (10 min)")
    return False


def login():
    print("Fazendo login no Metabase...")
    result = api("POST", "/api/session", {
        "username": ADMIN_EMAIL,
        "password": ADMIN_PASSWORD
    })
    return result.get("id") if result else None


def setup_or_login():
    props = api("GET", "/api/session/properties")
    setup_token = props.get("setup-token")

    if not setup_token:
        print("Metabase já configurado.")
        return login()

    print("Executando setup inicial do Metabase...")
    try:
        result = api("POST", "/api/setup", {
            "token": setup_token,
            "user": {
                "email": ADMIN_EMAIL,
                "password": ADMIN_PASSWORD,
                "first_name": "Admin",
                "last_name": "Weather",
                "site_name": "Weather Alerts Monitor"
            },
            "database": {
                "engine": "postgres",
                "name": "Weather Alerts DB",
                "details": {
                    "host": "postgres",
                    "port": 5432,
                    "dbname": "weather_alerts",
                    "user": "weather",
                    "password": "weather123"
                }
            },
            "prefs": {
                "site_name": "Weather Alerts Monitor",
                "site_locale": "pt_BR",
                "allow_tracking": False
            }
        })
        if result and "id" in result:
            print("Setup concluído!")
            return result["id"]
    except urllib.error.HTTPError:
        print("Setup já realizado anteriormente.")

    return login()


def ensure_database(token):
    databases = api("GET", "/api/database", token=token)
    if databases and "data" in databases:
        for db in databases["data"]:
            if db.get("name") == "Weather Alerts DB":
                return db["id"]

    print("Adicionando banco 'Weather Alerts DB' ao Metabase...")
    result = api("POST", "/api/database", {
        "engine": "postgres",
        "name": "Weather Alerts DB",
        "details": {
            "host": "postgres",
            "port": 5432,
            "dbname": "weather_alerts",
            "user": "weather",
            "password": "weather123"
        }
    }, token=token)
    if result and "id" in result:
        db_id = result["id"]
        print(f"Banco adicionado (id={db_id})")
        time.sleep(5)
        return db_id
    return None


def dashboard_exists(token):
    dashboards = api("GET", "/api/dashboard", token=token)
    if dashboards:
        for d in dashboards:
            if d.get("name") == "Weather Alerts - Brasil":
                print(f"Dashboard já existe (id={d['id']}). Pulando criação.")
                return True
    return False


def create_dashboard(token, db_id):
    print("Criando gráficos e dashboard...")

    card1 = api("POST", "/api/card", {
        "name": "Alertas ao Longo do Tempo",
        "dataset_query": {
            "type": "native",
            "native": {
                "query": (
                    "SELECT date_trunc('hour', collected_at) AS hora, "
                    "severity AS severidade, "
                    "COUNT(*) AS total_alertas "
                    "FROM weather_alerts "
                    "GROUP BY hora, severidade ORDER BY hora"
                )
            },
            "database": db_id
        },
        "display": "line",
        "visualization_settings": {
            "graph.x_axis.title_text": "Hora",
            "graph.y_axis.title_text": "Quantidade de Alertas"
        }
    }, token=token)
    card1_id = card1["id"]
    print(f"  Gráfico 'Alertas ao Longo do Tempo' criado (id={card1_id})")

    card2 = api("POST", "/api/card", {
        "name": "Dados Brutos dos Alertas",
        "dataset_query": {
            "type": "native",
            "native": {
                "query": (
                    "SELECT alert_title AS titulo, "
                    "event_type AS tipo, "
                    "severity AS severidade, "
                    "certainty AS certeza, "
                    "urgency AS urgencia, "
                    "area_name AS area, "
                    "description AS descricao, "
                    "source_name AS fonte, "
                    "start_time AS inicio, "
                    "expiration_time AS expiracao, "
                    "collected_at AS coletado_em "
                    "FROM weather_alerts "
                    "ORDER BY collected_at DESC LIMIT 100"
                )
            },
            "database": db_id
        },
        "display": "table",
        "visualization_settings": {}
    }, token=token)
    card2_id = card2["id"]
    print(f"  Tabela 'Dados Brutos dos Alertas' criada (id={card2_id})")

    dash = api("POST", "/api/dashboard", {
        "name": "Weather Alerts - Brasil",
        "description": "Monitoramento de alertas climáticos severos nas capitais brasileiras"
    }, token=token)
    dash_id = dash["id"]
    print(f"  Dashboard criado (id={dash_id})")

    api("PUT", f"/api/dashboard/{dash_id}", {
        "dashcards": [
            {
                "id": -1,
                "card_id": card1_id,
                "row": 0, "col": 0,
                "size_x": 18, "size_y": 8
            },
            {
                "id": -2,
                "card_id": card2_id,
                "row": 8, "col": 0,
                "size_x": 18, "size_y": 10
            }
        ]
    }, token=token)
    print(f"  Cards adicionados ao dashboard")
    print(f"\n  Dashboard: {METABASE_URL}/dashboard/{dash_id}")


def main():
    if not wait_for_metabase():
        sys.exit(1)

    time.sleep(5)

    token = setup_or_login()
    if not token:
        print("Falha na autenticação do Metabase")
        sys.exit(1)

    db_id = ensure_database(token)
    if not db_id:
        print("Falha ao configurar banco de dados no Metabase")
        sys.exit(1)
    print(f"Database pronto (id={db_id})")

    if not dashboard_exists(token):
        create_dashboard(token, db_id)

    print("\nSetup do Metabase concluído!")


if __name__ == "__main__":
    main()
