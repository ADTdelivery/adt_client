# Ejemplos reales — servicios GET de reportes (API móvil)

Capturas reales del backend en vivo (no inventadas). Ambos bajo `/api/mobile/**`, header `X-App-Api-Key` obligatorio.

---

## GET /api/mobile/reportes

`http://localhost:8080/api/mobile/reportes?page=0&size=2`

```json
{
  "contenido": [
    {
      "id": 87,
      "codigoSeguimiento": "MFDED2YX",
      "categoriaId": 1,
      "prioridad": "ALTA",
      "estado": "ASIGNADO",
      "latitud": -12.14126,
      "longitud": -76.963457,
      "departamentoDetectado": "Lima",
      "provinciaDetectado": "Lima",
      "distritoDetectado": "San Juan de Miraflores",
      "flujoOrigen": "RAPIDO",
      "multimediaConfirmada": true,
      "requiereRevisionOperador": false,
      "fechaCreacion": "2026-08-12T16:17:02.512978Z",
      "fechaActualizacion": "2026-08-12T16:17:03.081166Z",
      "multimedia": [
        {
          "id": 61,
          "tipo": "FOTO",
          "claveS3": "reportes/87/foto/0-capture_8337030937276057153.jpg",
          "duracionSegundos": null,
          "tamanoBytes": 63414,
          "orden": 0,
          "urlDescarga": "https://amzn-3-league.s3.us-east-2.amazonaws.com/reportes/87/foto/0-capture_8337030937276057153.jpg?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Date=20260812T161848Z&X-Amz-SignedHeaders=host&X-Amz-Credential=AKIA5INS5TWQQRHDAHGE%2F20260812%2Fus-east-2%2Fs3%2Faws4_request&X-Amz-Expires=900&X-Amz-Signature=5b8ceea76d40aa978e354bf1ecc0aced2b7336ae6f4bbe00ff0f33278aa5e742"
        }
      ]
    },
    {
      "id": 84,
      "codigoSeguimiento": "QGMZPAPT",
      "categoriaId": 1,
      "prioridad": "ALTA",
      "estado": "REASIGNADO",
      "latitud": -12.14126,
      "longitud": -76.963457,
      "departamentoDetectado": "Lima",
      "provinciaDetectado": "Lima",
      "distritoDetectado": "San Juan de Miraflores",
      "flujoOrigen": "RAPIDO",
      "multimediaConfirmada": true,
      "requiereRevisionOperador": false,
      "fechaCreacion": "2026-08-12T15:33:03.285824Z",
      "fechaActualizacion": "2026-08-12T15:48:33.449009Z",
      "multimedia": [
        {
          "id": 59,
          "tipo": "FOTO",
          "claveS3": "reportes/84/foto/0-capture_3280460283925801599.jpg",
          "duracionSegundos": null,
          "tamanoBytes": 64045,
          "orden": 0,
          "urlDescarga": "https://amzn-3-league.s3.us-east-2.amazonaws.com/reportes/84/foto/0-capture_3280460283925801599.jpg?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Date=20260812T161848Z&X-Amz-SignedHeaders=host&X-Amz-Credential=AKIA5INS5TWQQRHDAHGE%2F20260812%2Fus-east-2%2Fs3%2Faws4_request&X-Amz-Expires=900&X-Amz-Signature=b2579b2abb7b9baf129a457d365a4ee9b81ce4e145105a85065334d5a3296fa2"
        },
        {
          "id": 60,
          "tipo": "VIDEO",
          "claveS3": "reportes/84/video/1-capture_video_47655516547428655.mp4",
          "duracionSegundos": 2,
          "tamanoBytes": 603753,
          "orden": 1,
          "urlDescarga": "https://amzn-3-league.s3.us-east-2.amazonaws.com/reportes/84/video/1-capture_video_47655516547428655.mp4?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Date=20260812T161848Z&X-Amz-SignedHeaders=host&X-Amz-Credential=AKIA5INS5TWQQRHDAHGE%2F20260812%2Fus-east-2%2Fs3%2Faws4_request&X-Amz-Expires=900&X-Amz-Signature=8866fc73911d84333b10eb850aeb87161a71905066060bb4ada7ac33ff0e631f"
        }
      ]
    }
  ],
  "pagina": 0,
  "tamano": 2,
  "totalElementos": 29,
  "totalPaginas": 15
}
```

Ejemplo del segundo reporte (`id: 84`) con dos archivos en `multimedia` (foto + video) para mostrar el caso de varios items por reporte.

---

## GET /api/mobile/reportes/cercanos

`http://localhost:8080/api/mobile/reportes/cercanos?latitud=-12.14126&longitud=-76.963457&radioKm=5&page=0&size=2`

```json
{
  "contenido": [
    {
      "id": 74,
      "codigoSeguimiento": "DBRVUFVY",
      "categoriaId": 2,
      "prioridad": "ALTA",
      "estado": "REASIGNADO",
      "latitud": -12.14126,
      "longitud": -76.963457,
      "departamentoDetectado": "Lima",
      "provinciaDetectado": "Lima",
      "distritoDetectado": "San Juan de Miraflores",
      "flujoOrigen": "RAPIDO",
      "multimediaConfirmada": true,
      "requiereRevisionOperador": false,
      "fechaCreacion": "2026-08-10T17:39:01.087865Z",
      "fechaActualizacion": "2026-08-10T17:54:54.954641Z",
      "distanciaKm": 0.0,
      "multimedia": [
        {
          "id": 51,
          "tipo": "VIDEO",
          "claveS3": "reportes/74/video/0-capture_video_8007724773946353967.mp4",
          "duracionSegundos": 26,
          "tamanoBytes": 2587989,
          "orden": 0,
          "urlDescarga": "https://amzn-3-league.s3.us-east-2.amazonaws.com/reportes/74/video/0-capture_video_8007724773946353967.mp4?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Date=20260812T161857Z&X-Amz-SignedHeaders=host&X-Amz-Credential=AKIA5INS5TWQQRHDAHGE%2F20260812%2Fus-east-2%2Fs3%2Faws4_request&X-Amz-Expires=900&X-Amz-Signature=c6c0d960458702a90830eab353a12f6600cd7546d09e4be947775763ef033338"
        }
      ]
    },
    {
      "id": 73,
      "codigoSeguimiento": "BB9JSFAW",
      "categoriaId": 1,
      "prioridad": "ALTA",
      "estado": "REASIGNADO",
      "latitud": -12.14126,
      "longitud": -76.963457,
      "departamentoDetectado": "Lima",
      "provinciaDetectado": "Lima",
      "distritoDetectado": "San Juan de Miraflores",
      "flujoOrigen": "RAPIDO",
      "multimediaConfirmada": true,
      "requiereRevisionOperador": false,
      "fechaCreacion": "2026-08-10T17:34:15.399614Z",
      "fechaActualizacion": "2026-08-10T17:49:54.764026Z",
      "distanciaKm": 0.0,
      "multimedia": [
        {
          "id": 50,
          "tipo": "FOTO",
          "claveS3": "reportes/73/foto/0-capture_9186252717694905063.jpg",
          "duracionSegundos": null,
          "tamanoBytes": 64664,
          "orden": 0,
          "urlDescarga": "https://amzn-3-league.s3.us-east-2.amazonaws.com/reportes/73/foto/0-capture_9186252717694905063.jpg?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Date=20260812T161857Z&X-Amz-SignedHeaders=host&X-Amz-Credential=AKIA5INS5TWQQRHDAHGE%2F20260812%2Fus-east-2%2Fs3%2Faws4_request&X-Amz-Expires=900&X-Amz-Signature=38fb77b642e1897ea756cb8b201b3209c53acd91fe7323efaf4dba7972c04f89"
        }
      ]
    }
  ],
  "pagina": 0,
  "tamano": 2,
  "totalElementos": 8,
  "totalPaginas": 4
}
```

`distanciaKm: 0.0` en ambos porque la búsqueda se pidió exactamente sobre esa coordenada — con otro punto de búsqueda, cada item trae su propia distancia real (Haversine), y vienen ordenados de menor a mayor.

---

## POST /api/mobile/reportes (referencia — no es GET, se incluye por completitud)

**Con matching inmediato:**
```json
{
  "reporteId": 85,
  "codigoSeguimiento": "Z64H3YUA",
  "estado": "ASIGNADO",
  "requiereRevisionOperador": false,
  "requiereMultimedia": false,
  "puntoAtencionAsignado": {
    "id": 1,
    "tipo": "COMISARIA",
    "nombre": "Comisaría Central (dev)",
    "latitud": -12.046374,
    "longitud": -77.042793
  }
}
```

**Sin matching todavía:**
```json
{
  "reporteId": 86,
  "codigoSeguimiento": "PPL7EMYG",
  "estado": "PENDIENTE",
  "requiereRevisionOperador": false,
  "requiereMultimedia": false,
  "puntoAtencionAsignado": null
}
```
