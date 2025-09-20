
# PulseProbe — Uptime Monitor + Status Page (Java • Spring Boot)

Monitoramento de **uptime/latência** com agendamento interno, histórico e **status page pública** simples. Alternativa auto-hospedada a serviços pagos de monitoramento.

## Recursos
- CRUD de monitores (URL, intervalo, timeout, status esperado).
- Scheduler interno que executa checagens conforme o intervalo de cada monitor.
- Histórico básico de resultados (status code, latência, sucesso/falha).
- Página pública `/status/{slug}` com resumo do estado.
- Alertas por log; suporte opcional a e-mail via SMTP (configurável).

## Como rodar
Requisitos: Java 17+ e Maven

```bash
mvn -q -DskipTests package
java -jar target/pulseprobe-0.1.0.jar

# ou
mvn spring-boot:run
```

## API
### Criar monitor
```
POST /api/monitors
{
  "name": "Site",
  "slug": "site",
  "url": "https://example.com/health",
  "intervalSeconds": 60,
  "timeoutMs": 5000,
  "expectedStatus": 200,
  "enabled": true
}
```

### Listar monitores
```
GET /api/monitors
```

### Status público
```
GET /status/site
```

## Config de e-mail (opcional)
Defina propriedades `spring.mail.*` para enviar alerta simples quando houver falha (log continua presente).

## Licença
MIT.
