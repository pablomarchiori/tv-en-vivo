# TV en Vivo 1.4

Lanzador para Android TV de Mirada Nerd — https://www.marchiori.ar

Lista vertical de 24 canales, con logos incluidos en el APK. Abre YouTube o VLC, sin servidor ni API de resolución. El enlace del pie abre el navegador únicamente si se selecciona.

- `app/src/main/assets/canales.txt`: 23 accesos a YouTube y TRU por HLS.
- `app/src/main/assets/alternativas.txt`: 7 alternativas IPTV conservadas tras las pruebas del usuario (eltrece, Net TV, TN, Canal 26 y Canal E). Si hay varias fuentes, OK abre el selector.
- Se retiraron las direcciones que fallaron y los canales sin acceso útil. Canal U y Canal C conservan sus accesos a YouTube aunque no emitan en directo permanentemente.
- Los resultados de las pruebas corresponden al Flow Sound Box del usuario, no garantizan disponibilidad futura.
- El botón Atrás en YouTube lo controla esa aplicación. Se recuerda el último canal seleccionado.
- Logos de canales: pertenecen a sus respectivos titulares. Fuentes documentadas en `logos-sources.json`. Eltres RGB-grad (positivo).png: EdicionSeptiembre, CC BY-SA 4.0; Radio El Observador 107.9.png: AutónomoDigital, CC BY-SA 4.0. Se redimensionan para identificarlos en el lanzador.

## Compilación e instalación

GitHub Actions → Build APK → artifact `tv-en-vivo` (únicamente el APK).

```
adb install -r tv-en-vivo.apk
```

APK firmado con clave debug. Si Android rechaza la actualización por diferencia de firma, ejecutar `adb uninstall ar.marchiori.tvenvivo` e instalar nuevamente. El código queda versionado en GitHub y las versiones funcionales se respaldan en Apoyo, fuera del repositorio del sitio.
