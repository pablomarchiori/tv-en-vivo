# TV en Vivo

Lanzador de canales para Android TV, sin API ni servidor. Abre las transmisiones con la aplicación oficial de YouTube o VLC, sin abrir navegadores.

- Lista vertical compacta de 28 canales por región y categoría.
- Las fuentes se mantienen en `app/src/main/assets/canales.txt`.
- Los 23 enlaces de YouTube usan /live. El lanzador y la apertura de YouTube fueron probados en un Flow Sound Box; cada señal depende de la disponibilidad del emisor.
- TRU utiliza una señal HLS publicada en [una lista IPTV pública](https://gist.github.com/josezambrana/9e2a41580df9a92a82e903e37c53c956), confirmada en VLC por el usuario.
- Alpha TV: HLS de una lista pública (iptv-org), pendiente de verificar en el Flow. Canal U y Canal C: enlaces a sus canales oficiales de YouTube; no se garantiza una emisión permanente.
- Telered, Telefe Córdoba y Telefe Rosario permanecen pendientes de una fuente directa pública estable. No se abren navegadores.
- Los logos se incluyen en el APK. `logos-sources.json` documenta las fuentes; `scripts/package-logos.py` los descarga y valida al compilar. Si un logo no está disponible se muestran iniciales. No hay descargas de logos durante el uso.
- El artifact `respaldo-tv-en-vivo` contiene el APK, el código y los logos empaquetados, junto con un informe de los logos obtenidos.
- Créditos de imágenes: marcas y logos pertenecen a sus titulares; fuentes de consulta: IPTV-org database, repositorios de logos de CINECITY2023/reynaldo1311, avatares de canales de YouTube (referencias La Nueva Tele) y Wikimedia Commons. Eltres RGB-grad (positivo).png: EdicionSeptiembre, CC BY-SA 4.0; Radio El Observador 107.9.png: AutónomoDigital, CC BY-SA 4.0. Se redimensionan a PNG para su identificación en el lanzador.
- Se conserva el último canal seleccionado. El botón Atrás dentro de YouTube depende de esa aplicación; no se garantiza el retorno al lanzador en una pulsación.

## Compilación e instalación

Actions → Build APK. Descargar el artifact, descomprimir e instalar:

```
adb install -r tv-en-vivo.apk
```

El APK de prueba se firma con la clave debug del runner. Si Android rechaza la actualización por diferencia de firma, desinstalar la versión anterior con `adb uninstall ar.marchiori.tvenvivo` e instalar el nuevo APK. No se desinstala YouTube ni VLC.
