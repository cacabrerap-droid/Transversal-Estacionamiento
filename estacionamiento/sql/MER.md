```mermaid
erDiagram
  tipo_vehiculo ||--o{ vehiculo : clasifica
  tipo_vehiculo { int id PK
    string nombre }
  vehiculo { bigint id PK
    int id_tipo FK
    string codigo
    string patente
    int puertas
    int cilindrada_cc }
```
