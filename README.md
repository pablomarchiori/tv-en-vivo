# TV en Vivo

Lanzador de canales en vivo para Android TV. No reproduce ni retransmite video: abre YouTube o el navegador con los enlaces oficiales.

- 28 canales en la grilla; las fuentes se mantienen en `app/src/main/assets/canales.txt`.
- Los enlaces de YouTube usan /live. La disponibilidad depende de cada emisor y de cómo YouTube resuelva ese enlace.
- TN fue probado previamente como acceso directo independiente en el Flow Sound Box; la aplicación completa todavía requiere pruebas.
- TRU, Canal C y los Telefe regionales abren sus sitios; Telered, Canal U y Alpha TV quedan pendientes de una fuente confirmada.

## Compilación

Actions → Build APK → Run workflow. Descargar el artifact, descomprimir e instalar:

```
adb install tv-en-vivo.apk
```

El APK de prueba se firma con la clave debug del runner; futuras compilaciones pueden requerir desinstalar la versión anterior si cambia la firma.
