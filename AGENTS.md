# secret-santa

Aplicación de Java Quarkus para crear sorteos del amigo invisible.

## Reglas

Código en inglés: carpetas, ficheros, funciones y variables.

Se usa Flyway. Los datos se guardan en base de datos Postgres. Quiero guardar:
- Información del sorteo: lugar, fecha e importe máximo
- Información de cada uno de los participantes: nombre, apellidos y correo
- Relación sorteo-participantes
- Excepciones: persona 1 no regala a persona 2
- Histórico de sorteos
Patrón repository para el acceso a datos con PanacheRepository.

Se creará el sorteo via API Rest.

Al crear un nuevo sorteo del amigo invisible se pasará la información del sorteo, la información de los participantes y las excepciones, por id de participante. Como por ejemplo:
```javascript
{
    "raffle": {
        "name": "Amigo invisible familia García",
            "date": "2026/01/06",
            "place": "Residencial América",
            "maxAmount": 60.0
    },
    "participants": [
        {
            "id": 1,
            "name": "Iván",
            "email": "ivan@email.es"
        },
        {
            "id": 2,
            "name": "Lourdes",
            "email": "lourdes@email.es"
        },
        {
            "id": 3,
            "name": "Mario",
            "email": "mario@email.es"
        },
        {
            "id": 4,
            "name": "Javi",
            "email": "javi@email.es"
        }
    ],
        "exceptions": [
        [1,2], [2,1], [3,4], [4,3]
    ]
}
```

Test unitarios con JUnit: mvn test tiene que pasar antes de dar nada por terminado.

No hagas commit ni push.
