# Testing

## Teststrategie

### Frontend

Vitest und React Testing Library prüfen das Frontend ohne laufendes Backend. `fetch`, die Order-API oder das Keycloak-Modul sind je nach Test ersetzt.

| Testdatei | Was geprüft wird |
|---|---|
| `apiClient.test.ts` | Token im Header, Fehlerantworten mit und ohne Inhalt |
| `cartApi.test.ts` | Pfad, Methode und Inhalt beim Hinzufügen zum Warenkorb |
| `useOrderStatus.test.ts` | Statusabfrage stoppt bei `BESTAETIGT`, `ABGELEHNT`, Zeitlimit und Verlassen der Seite |
| `ProductList.test.tsx` | Menge wird übergeben, Menge 0 oder negativ ist gesperrt |
| `CartView.test.tsx` | Positionen, Total, leerer Warenkorb, Entfernen |
| `App.test.tsx` | Katalog ohne Login, bestätigte und abgelehnte Bestellung, Ausfall des Warenkorb-Service |

Der Login bei Keycloak ist nicht automatisch getestet und muss von Hand im Browser geprüft werden.

## Bestelldurchlauf als Testfall

### Eingabe

### Erwarteter Endzustand pro Service

## Tests ausführen

### Frontend

```bash
npm --prefix frontend ci
npm --prefix frontend test
```

In der CI baut und testet der Job `frontend` in `.github/workflows/build.yml` das Frontend bei jedem Pull Request.

## Mit KI erstellte Teile

| Teil | Mit KI erstellt | Geprüft mit |
|---|---|---|
| Frontend (`frontend/`) | Konfiguration, Code und Tests | Tests aus der Tabelle unter [Frontend](#frontend). Gegenprobe: Eine falsche Menge in `cartApi.ts` macht `cartApi.test.ts` rot. |

## Testabdeckung (JaCoCo)
