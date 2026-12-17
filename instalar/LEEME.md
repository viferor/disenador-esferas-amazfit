# Instalar en el reloj sin PC

Sube aquí el .zip exportado (Add file > Upload files). GitHub Actions ejecuta `zeus preview` para el Amazfit Active 3 Premium y publica el QR en la rama [qr](../../../tree/qr) y en el resumen de la ejecución (pestaña Actions). El zip se borra después. El QR caduca a los 7 días.

Escanéalo en Zepp > Perfil > reloj > Modo desarrollador > + > Scan. Tiene que verse en otra pantalla (PC, tablet u otro móvil).

## Una sola vez: secreto ZEPP_SESION

Opción A (PC):
1. `zeus login`
2. Abre `%USERPROFILE%\.zepp\.zeus` (Windows) o `~/.zepp/.zeus` (Mac/Linux) con un editor y copia todo.
3. GitHub > Settings > Secrets and variables > Actions > New repository secret. Nombre `ZEPP_SESION`, valor lo copiado.

Opción B (solo móvil, sin probar):
1. Abre https://user.zepp.com/universalLogin/index.html#/login?project_name=zeppos_zeus_cli&platform_app=com.huami.webapp&project_redirect_uri=http%3A%2F%2Flocalhost%3A8888%2Flogin%2Fcallback e inicia sesión.
2. La página final no carga (localhost). Copia la URL completa de la barra de direcciones (contiene `apptoken=`).
3. Guárdala como secreto `ZEPP_SESION`.

Si la ejecución falla por login, la sesión caducó: repite este paso.
