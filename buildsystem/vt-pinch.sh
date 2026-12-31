# Runs on the emulator: a two-finger spread and slide through the raw touch screen.
set -x
dev=""
for e in /dev/input/event*; do
    # one touch screen per display; _1 is the main one
    if getevent -lp $e | grep -q 'virtio_input_multi_touch_1"'; then dev=$e; break; fi
done
[ -n "$dev" ] || { echo "no touch device"; exit 1; }
maxx=$(getevent -lp $dev | grep ABS_MT_POSITION_X | sed 's/.*max \([0-9]*\).*/\1/')
maxy=$(getevent -lp $dev | grep ABS_MT_POSITION_Y | sed 's/.*max \([0-9]*\).*/\1/')
size=$(wm size | sed 's/.*: //' | head -1)
w=${size%x*}; h=${size#*x}
put() { # slot id x y
    sendevent $dev 3 47 $1
    sendevent $dev 3 57 $2
    sendevent $dev 3 53 $(($3 * maxx / w))
    sendevent $dev 3 54 $(($4 * maxy / h))
    sendevent $dev 3 58 50
}
move() { # slot x y
    sendevent $dev 3 47 $1
    sendevent $dev 3 53 $(($2 * maxx / w))
    sendevent $dev 3 54 $(($3 * maxy / h))
}
syn() { sendevent $dev 0 0 0; }
put 0 11 440 1200; sendevent $dev 1 330 1; syn
put 1 12 640 1200; syn
i=1
while [ $i -le 10 ]; do
    move 0 $((440 - i * 14)) $((1200 - i * 20))
    move 1 $((640 + i * 22)) $((1200 - i * 20))
    syn
    i=$((i + 1))
done
sendevent $dev 3 47 1; sendevent $dev 3 57 -1; syn
sendevent $dev 3 47 0; sendevent $dev 3 57 -1; sendevent $dev 1 330 0; syn
