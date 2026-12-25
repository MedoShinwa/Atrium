#!/bin/bash
# Renders the film about Atrium into out/Atrium-Film.mp4, in pieces, as many at once as there are
# processor cores. Pieces that are finished are kept, so it can be stopped and started again.
set -e
cd "$(dirname "$0")/.."
export PATH="$HOME/.blood/bin:$PATH" BLOOD_CC=${BLOOD_CC:-$(command -v clang-20)}
W=out/film-work; mkdir -p $W
blood pkg fetch
blood build film.main.main -o $W/film --opt=3
piece() {
    o=$W/$(printf %05d "$1").mp4; [ -f "$o" ] && return
    $W/film reel "$1" "$2" 60 | ffmpeg -y -loglevel error -f rawvideo -pix_fmt rgb24 -s 1920x1080 -r 60 -i - \
        -vf "scale=out_color_matrix=bt709:out_range=tv" -c:v libx264 -preset veryfast -crf 11 -threads 1 \
        -pix_fmt yuv420p -colorspace bt709 -color_primaries bt709 -color_trc bt709 "$o.part.mp4"
    mv "$o.part.mp4" "$o"
}
export -f piece; export W
N=$($W/film length 60)
for ((f = 0; f < N; f += 150)); do echo $f $((f + 150 < N ? f + 150 : N)); done | xargs -P "$(nproc)" -L1 bash -c 'piece $0 $1'
$W/film sound $W/film.wav
for p in $W/[0-9]*.mp4; do echo "file '$PWD/$p'"; done > $W/list.txt
ffmpeg -y -loglevel error -f concat -safe 0 -i $W/list.txt -i $W/film.wav -c:v libx264 -preset medium -crf 19 -x264-params aq-mode=3 -pix_fmt yuv420p \
    -c:a aac -b:a 256k -movflags +faststart out/Atrium-Film.mp4
ls -l out/Atrium-Film.mp4
