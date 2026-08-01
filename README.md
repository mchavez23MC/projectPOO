Estructura de archivo json para la persistencia de datos:

```json
  {
    "granja1": {
      "nombre" : "Granja de Sapo",
      "jugador" : {
            "nombre": "Name",
            "monedas": 100
      },
      "parcelas": {
            "Parcela1" : {
              "id": 2,
              "precio": 100,
              "cultivo" : {
                  "nombre": "Trigo",
                  "diasCosecha": 10,
                  "diasTranscurridos": 1
              }
            },
            "Parcela2" : {
              "id": 2,
              "precio": 100,
              "cultivo" : {
                  "nombre": "Trigo",
                  "diasCosecha": 10,
                  "diasTranscurridos": 5
              }
            }
      },
      "animales": {
            "Animal1": {
                "nombre": "Vaca",
                "producto": "Leche",
                "alimentado": false,
                "Cultivo": "Trigo" 
            }
      }
    }
}
```

Mejoras:
