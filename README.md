# Brazil Weather Alerts Monitor

Aplicação Spring Boot que consulta a [Google Weather API](https://developers.google.com/maps/documentation/weather) a cada 10 minutos, coletando alertas climáticos severos para as 27 capitais brasileiras, e armazena os resultados em PostgreSQL. Inclui Metabase para visualização.

## Pré-requisitos

- Docker e Docker Compose
- Chave de API do Google Cloud com a Weather API habilitada

## Como rodar

```bash
export GOOGLE_WEATHER_API_KEY=sua_chave_aqui
docker compose up --build -d
```

## Acessar

| Serviço  | URL                          |
|----------|------------------------------|
| Metabase | http://localhost:3000         |
| Postgres | localhost:5432 (user/pass: weather/weather123) |

## Configuração do Metabase

No primeiro acesso, complete o wizard e adicione o banco de dados de alertas:

| Campo    | Valor              |
|----------|--------------------|
| Type     | PostgreSQL         |
| Host     | postgres           |
| Port     | 5432               |
| Database | weather_alerts     |
| Username | weather            |
| Password | weather123         |

### Queries sugeridas

**Quantidade de alertas por hora (série temporal):**

```sql
SELECT date_trunc('hour', collected_at) AS hora,
       COUNT(*) AS total
FROM weather_alerts
GROUP BY hora ORDER BY hora;
```

**Dados brutos:**

```sql
SELECT alert_title, event_type, severity, area_description,
       source_name, start_time, expire_time, collected_at
FROM weather_alerts
ORDER BY collected_at DESC LIMIT 100;
```

## Arquitetura

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│ Google       │     │ Spring Boot  │     │  PostgreSQL  │
│ Weather API  │────>│ (Scheduler)  │────>│              │
└──────────────┘     └──────────────┘     └──────┬───────┘
                                                 │
                                          ┌──────┴───────┐
                                          │   Metabase   │
                                          │   :3000      │
                                          └──────────────┘
```

## Estrutura do projeto

```
src/main/java/com/weather/alerts/
├── WeatherAlertApplication.java     # @SpringBootApplication
├── domain/
│   └── WeatherAlert.java            # Entidade JPA
├── client/
│   ├── WeatherApiClient.java        # Consulta a Google Weather API
│   └── dto/                         # DTOs da resposta da API
├── repository/
│   └── WeatherAlertRepository.java  # Spring Data JPA
├── service/
│   └── AlertCollectorService.java   # Lógica de coleta e persistência
├── scheduler/
│   └── AlertScheduler.java          # @Scheduled a cada 10 min
└── config/
    ├── BrazilCapitals.java           # Coordenadas das 27 capitais
    └── AppConfig.java                # Beans (RestTemplate)
```

## Variáveis de ambiente

| Variável                  | Padrão                                          | Descrição                     |
|---------------------------|--------------------------------------------------|-------------------------------|
| GOOGLE_WEATHER_API_KEY    | (obrigatória)                                    | Chave da Google Weather API   |
| POLL_INTERVAL_MINUTES     | 10                                               | Intervalo entre coletas (min) |
| DB_URL                    | jdbc:postgresql://postgres:5432/weather_alerts   | URL JDBC do PostgreSQL        |
| DB_USER                   | weather                                          | Usuário do banco              |
| DB_PASS                   | weather123                                       | Senha do banco                |

## Parar

```bash
docker compose down       # mantém dados
docker compose down -v    # remove dados
```
