# TV en Vivo

Lanzador de canales para Android TV, sin API ni servidor. Abre las transmisiones con la aplicación oficial de YouTube o VLC, sin abrir navegadores.

- Lista vertical compacta de 28 canales por región y categoría.
- Las fuentes se mantienen en `app/src/main/assets/canales.txt`.
- Los 21 enlaces de YouTube usan /live. El lanzador y la apertura de YouTube fueron probados en un Flow Sound Box; cada señal depende de la disponibilidad del emisor.
- TRU utiliza una señal HLS publicada en [una lista IPTV pública](https://gist.github.com/josezambrana/9e2a41580df9a92a82e903e37c53c956), pendiente de probar en VLC.
- Telered, Canal U, Canal C, Telefe Córdoba, Telefe Rosario y Alpha TV se conservan en la grilla como pendientes, sin abrir navegadores.
- Se conserva el último canal seleccionado. El botón Atrás dentro de YouTube depende de esa aplicación; no se garantiza el retorno al lanzador en una pulsación.

## Compilación e instalación

Actions → Build APK. Descargar el artifact, descomprimir e instalar:

```
adb install -r tv-en-vivo.apk
```

El APK de prueba se firma con la clave debug del runner. Si Android rechaza la actualización por diferencia de firma, desinstalar la versión anterior con `adb uninstall ar.marchiori.tvenvivo` e instalar el nuevo APK. No se desinstala YouTube ni VLC.
