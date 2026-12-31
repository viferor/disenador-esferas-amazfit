#!/bin/bash
set -uo pipefail
cd "$(dirname "$0")"
P=io.github.viferor.avisos; O=sal/prueba; mkdir -p $O; mal=0
foto(){ adb exec-out screencap -p > $O/$1.png; }
arriba(){ adb shell dumpsys activity activities | grep -E 'mResumedActivity|ResumedActivity:' | head -3; }
hay(){ if arriba | grep -q "$P/.Pantalla"; then echo "BIEN $1"; else echo "MAL $1"; arriba; mal=1; fi; }
nohay(){ if arriba | grep -q "$P/.Pantalla"; then echo "MAL $1"; mal=1; else echo "BIEN $1"; fi; }
sue(){ adb shell dumpsys audio | grep -E "usage=USAGE_ALARM" | grep -c 'state:started'; }
ini(){ adb shell am start -W -n $P/.Inicio >/dev/null; sleep 4; }
evento(){ adb shell "content insert --uri content://com.android.calendar/events --bind calendar_id:i:$CAL --bind title:s:'$1' --bind dtstart:l:$2 --bind dtend:l:$(($2+600000)) --bind eventTimezone:s:UTC --bind description:s:'$3'"; }
ahora(){ echo $(($(adb shell date +%s)*1000)); }
mantener(){ toca 'text="Parar"'; sleep 1; toca 'Quitar, sin'; sleep 2; }
toca(){ adb shell uiautomator dump /sdcard/u.xml >/dev/null; set -- $(adb shell cat /sdcard/u.xml | tr '>' '\n' | grep "$1" | grep -oE '\[[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+\]' | head -1 | tr '[],' '   '); adb shell input tap $((($1+$3)/2)) $((($2+$4)/2)); }
ve(){ adb shell uiautomator dump /sdcard/u.xml >/dev/null; adb shell cat /sdcard/u.xml; }
adb install -r sal/avisos-debug.apk
ini; foto 1-inicio
adb shell pm grant $P android.permission.READ_CALENDAR
adb shell pm grant $P android.permission.POST_NOTIFICATIONS 2>/dev/null
adb shell appops set $P SYSTEM_ALERT_WINDOW allow
adb shell appops write-settings
adb shell dumpsys deviceidle whitelist +$P >/dev/null
adb shell cmd notification allow_dnd $P
adb shell content insert --uri "'content://com.android.calendar/calendars?caller_is_syncadapter=true&account_name=p&account_type=LOCAL'" --bind account_name:s:p --bind account_type:s:LOCAL --bind name:s:p --bind calendar_displayName:s:p --bind calendar_access_level:i:700 --bind ownerAccount:s:p --bind visible:i:1 --bind sync_events:i:1 --bind calendar_timezone:s:UTC
CAL=$(adb shell content query --uri content://com.android.calendar/calendars --projection _id | grep -oE '_id=[0-9]+' | tail -1 | cut -d= -f2); echo cal $CAL
ini
M='Creado por Recordatorios del reloj. Se actualiza solo.'
if [ "${1:-}" = lista ]; then
N=$(ahora)
for i in 1 2 3 4 5 6; do evento 'Beber agua' $((N+i*3600000)) "$M"; done
evento 'Llamar al dentista' $((N+86400000)) "$M"
sleep 5; ini; foto 2-lista
[ "$(ve | grep -o 'text="Beber agua"' | wc -l)" = 1 ] && echo "BIEN sale una vez" || { echo "MAL sale una vez"; mal=1; }
toca 'Ver 5 fechas'; sleep 18; foto 3-abierto
ve | grep -q 'Ocultar fechas' && echo "BIEN se despliega y sigue abierto" || { echo "MAL se despliega"; mal=1; }
toca 'Ocultar fechas'; sleep 1
ve | grep -q 'Ver 5 fechas' && echo "BIEN se pliega" || { echo "MAL se pliega"; mal=1; }
elif [ "${1:-}" = posponer ]; then
N=$(ahora); evento 'Tomar la pastilla' $((N+30000)) "$M"; adb shell input keyevent HOME; sleep 40; hay "salta"
toca 'text="Parar"'; sleep 1; toca '30 minutos'; sleep 2; nohay "pospuesto 30 min"; adb logcat -d -s Avisos | tail -1
N=$(ahora); evento 'Beber agua' $((N+30000)) "$M"; sleep 40; hay "salta otro"
toca 'text="Parar"'; sleep 1; toca '5 minutos'; sleep 2; nohay "pospuesto 5 min"; adb logcat -d -s Avisos | tail -1
sleep 280; nohay "no vuelve antes"; sleep 25; hay "vuelve a los 5 min"
ve | grep -q 'text="Parar"' && echo "BIEN vuelve con Parar" || { echo "MAL vuelve con Parar"; mal=1; }
mantener; nohay "se quita"
elif [ "${1:-}" = nota ]; then
N=$(ahora)
evento 'Cita médica' $((N+40000)) "$M

Llevar el volante
example.com/cita
Planta 2"
sleep 5; ini; adb shell locksettings set-pin 1234; adb shell input keyevent HOME; adb shell input keyevent SLEEP
sleep 45; hay "salta bloqueado con PIN"; foto 3-nota
ve | grep -q 'Llevar el volante' && echo "BIEN enseña la nota" || { echo "MAL enseña la nota"; mal=1; }
ve | grep -q 'Creado por' && { echo "MAL enseña la marca"; mal=1; } || echo "BIEN no enseña la marca"
toca 'Llevar el volante'; sleep 4; foto 4-pin
adb shell input text 1234; adb shell input keyevent ENTER; sleep 12
nohay "abre el enlace y no lo interrumpe"; arriba; foto 5-enlace
sleep 300; hay "vuelve a los 5 min"
mantener; nohay "se quita"
elif [ "${1:-}" != reinicio ]; then
N=$(ahora)
adb shell input keyevent HOME
evento 'Tomar la pastilla' $((N+75000)) "$M"
evento 'Evento ajeno' $((N+45000)) 'otra cosa'
evento 'Llamar al dentista' $((N+86400000)) "$M"
sleep 15
adb shell dumpsys alarm | grep -A3 "$P" | head -12
ini; foto 2-lista
adb shell cmd notification set_dnd priority
adb shell input keyevent HOME; adb shell input keyevent SLEEP
sleep 35; nohay "evento ajeno no salta"
sleep 25; hay "salta con pantalla apagada y No molestar"
adb shell dumpsys power | grep -E 'mWakefulness='; echo "sonando: $(sue)"; foto 3-aviso
adb shell input keyevent BACK; sleep 2; hay "sigue tras Atrás"
adb shell wm dismiss-keyguard; adb shell input keyevent HOME; sleep 9; hay "vuelve tras Inicio"
toca 'text="Parar"'; sleep 2; hay "al parar sigue la pantalla"; echo "sonando: $(sue)"; foto 4-opciones
[ "$(ve | grep -oE 'text="(5 minutos|30 minutos|1 hora|6 horas|Quitar, sin posponer)"' | wc -l)" = 5 ] && echo "BIEN salen las opciones" || { echo "MAL opciones"; mal=1; }
sleep 330; hay "sigue a los 5 min"; echo "sonando: $(sue)"
mantener; nohay "se quita al mantener"; echo "sonando: $(sue)"
adb shell dumpsys notification --noredact | grep -c "NotificationRecord.*$P"
N=$(ahora); evento 'Usando el móvil' $((N+30000)) "$M"
adb shell am start -a android.settings.SETTINGS >/dev/null; sleep 40; hay "salta usando otra app"; foto 4-usando
mantener; nohay "se quita otra vez"
else
toca 'Probar en 10'; adb shell input keyevent SLEEP; sleep 16; hay "botón de prueba"
toca 'text="Parar"'; sleep 1; toca '6 horas'; sleep 2; nohay "posponer lo aparta"
adb shell wm dismiss-keyguard; ini; foto 2-pospuesto
ve | grep -q 'Pospuestos' && echo "BIEN sale en Pospuestos" || { echo "MAL Pospuestos"; mal=1; }
adb logcat -d -s Avisos | tail -2
N=$(ahora); evento 'Tras reiniciar' $((N+240000)) "$M"; sleep 12
adb reboot; adb wait-for-device; until [ "$(adb shell getprop sys.boot_completed)" = 1 ]; do sleep 3; done
while [ $(ahora) -lt $((N+255000)) ]; do sleep 3; done
hay "salta tras reiniciar sin abrir la app"; foto 5-reinicio
adb shell input keyevent HOME
if [ $mal = 1 ]; then adb shell content query --uri content://com.android.calendar/events --projection title:dtstart; adb shell dumpsys alarm | grep -B1 -A5 "$P" | head -30; adb shell appops get $P SYSTEM_ALERT_WINDOW; adb shell dumpsys notification | grep -A4 "NotificationRecord.*$P" | head; date +%s; fi
adb logcat -d -s Avisos | tail -20
fi
adb logcat -d -s Avisos AndroidRuntime ActivityTaskManager:W | tail -40
for f in $O/*.png; do convert $f -resize 25% -strip -colors 64 png8:/tmp/f.png; echo "FOTO $(basename $f) $(base64 -w0 /tmp/f.png)"; done
echo "RESULTADO $mal"
exit $mal
