# The film

Fifty seconds, 1920 by 1080, 60 pictures a second. Every picture is computed on the processor by the program in this folder, and every sound is made from numbers: there is no recording, no 3D file and no video editor. ffmpeg only packs the result into a file.

| File | What it does |
| --- | --- |
| `script.blood` | When the heart beats, what each beat shows, where the camera is. Picture and sound both read it. |
| `stage.blood` | The sea of blood, the sky with the line of the heart, light from below, boards |
| `needle.blood` | The syringe |
| `splash.blood` | The crown, the column and the drops |
| `mark.blood` | The logo as a solid thing, and the blood that runs off it |
| `boards.blood`, `plate.blood` | Everything that is written, including the last line |
| `lens.blood` | Shafts of light, dust, glow, and the look of film |
| `sound.blood` | Heartbeats, air, splash, brass, keys, and the flat line |

```sh
blood build film.main.main -o out/film --opt=3
out/film still /tmp 9.3 21.5 38        # single pictures, by second
tools/film.sh                          # the whole film; about three quarters of an hour on two cores
```

It uses `audio`, `noise`, `motion` and `image` from Blood's own packages. The typeface is DM Serif Display.
