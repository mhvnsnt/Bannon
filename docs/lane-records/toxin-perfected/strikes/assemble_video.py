#!/usr/bin/env python3
"""assemble_video.py — assemble the Sting STRIKE SHOWCASE video + contact sheet.

- Title cards via PIL (DejaVu Sans Bold): main title + one per strike.
- Video via ffmpeg: main title (2 s) + per strike [title card (1 s) + segment
  at 30 fps, real-time] — 960x540, libx264, yuv420p.
- Contact sheet: the contact frames in a 2-col grid with labels.

CUT (parent-lane look-check 2026-11-22 ~00:15 EST): the Mid Kick
(05-kick-mid, motion 825) was CUT after the first assembly — world-space
FK shows the foot is 63 cm BEHIND the hips at the "contact" frame
(f32), never forward (max +13.7 cm over the window); the 0.83 m
"forward" was a chest-frame measurement on a twisted torso, the same
class of error as the hips-frame lesson in RETARGET_REPORT.md §8. The
renders show a small foot lift, not a kick. The 05 frames + segment
stay on disk as cut evidence; the showcase ships 5 strikes.

Usage: python3 assemble_video.py
Outputs: video/sting_strike_showcase.mp4, frames/contact_sheet.jpg
"""
import json
import os
import subprocess

from PIL import Image, ImageDraw, ImageFont

WORK = '/home/hatch/workspace/bannon-toxin-perfected/strikes'
W, H = 960, 540
BG = (26, 26, 31)
FG = (235, 235, 240)
MUTED = (150, 150, 160)
ACCENT = (255, 210, 63)  # Sting-gold

FONT_BIG = '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
FONT = '/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf'

STRIKES = [
    ('01-punch-left', 'STRIKE 1', 'Left Hook',
     '2K26 AnimIT  •  Punch reversal  •  motion 40  •  clip 5D92D84640BB2601'),
    ('02-punch-right', 'STRIKE 2', 'Right Overhand Punch',
     '2K26 AnimIT  •  Punch reversal  •  motion 40  •  clip A872E43D4D8E115D'),
    ('03-chop', 'STRIKE 3', 'Overhand Chop',
     '2K26 AnimIT  •  Reach – Chop  •  motion 4662  •  clip 17926A6CD2694320'),
    ('04-back-elbow', 'STRIKE 4', 'Back Elbow to Gut',
     '2K26 AnimIT  •  Rear Kneeling Breaker  •  motion 133  •  clip A4ABFD99BAB14590'),
    # 05-kick-mid CUT (see docstring) — Mid Kick does not read as a kick
    # in world space; frames + segment kept on disk as cut evidence.
    ('06-clothesline', 'STRIKE 5', 'Sliding Clothesline',
     '2K26 AnimIT  •  Sliding Clothesline 1 (11704a000)  •  clip 650300B75FD7102D'),
]


def text_center(draw, y, s, font, fill):
    bbox = draw.textbbox((0, 0), s, font=font)
    w = bbox[2] - bbox[0]
    draw.text(((W - w) / 2, y), s, font=font, fill=fill)
    return bbox[3] - bbox[1]


def title_card(path, kicker, title, sub):
    im = Image.new('RGB', (W, H), BG)
    d = ImageDraw.Draw(im)
    f_kick = ImageFont.truetype(FONT_BIG, 30)
    f_title = ImageFont.truetype(FONT_BIG, 62)
    f_sub = ImageFont.truetype(FONT, 24)
    y = 170
    y += text_center(d, y, kicker, f_kick, ACCENT) + 18
    y += text_center(d, y, title, f_title, FG) + 22
    text_center(d, y, sub, f_sub, MUTED)
    im.save(path)
    return path


def main():
    os.makedirs(f'{WORK}/video', exist_ok=True)
    os.makedirs(f'{WORK}/titles', exist_ok=True)
    parts = []
    # main title (2 s)
    main_title = title_card(
        f'{WORK}/titles/00-main.png', 'BANNON  •  TOXIN-PERFECTED',
        'STING: STRIKE SHOWCASE',
        "Sting (Halloween Havoc '89)  •  2K26 AnimIT clips  •  universal 175-joint rig")
    parts.append((main_title, 2.0))
    for sid, kick, title, sub in STRIKES:
        man = json.load(open(f'{WORK}/frames/{sid}/manifest.json'))
        card = title_card(f'{WORK}/titles/{sid}.png', kick, title, sub)
        parts.append((card, 1.0))
        seg = f'{WORK}/video/seg_{sid}.mp4'
        subprocess.run(['ffmpeg', '-y', '-v', 'error', '-framerate', '30',
                        '-i', f'{WORK}/frames/{sid}/f_%04d.jpg',
                        '-c:v', 'libx264', '-pix_fmt', 'yuv420p', seg],
                       check=True)
        parts.append((seg, None))
        print(f'segment {sid}: {man["video_frames"]} frames '
              f'({man["video_frames"] / 30:.2f} s)')
    # concat list: stills via -loop 1 -t, segments direct
    list_path = f'{WORK}/video/concat.txt'
    with open(list_path, 'w') as f:
        for path, dur in parts:
            if dur is not None:
                still = path.replace('.png', '.mp4')
                subprocess.run(['ffmpeg', '-y', '-v', 'error', '-loop', '1',
                                '-i', path, '-t', str(dur), '-c:v', 'libx264',
                                '-pix_fmt', 'yuv420p', '-r', '30', still],
                               check=True)
                f.write(f"file '{still}'\n")
            else:
                f.write(f"file '{path}'\n")
    out = f'{WORK}/video/sting_strike_showcase.mp4'
    subprocess.run(['ffmpeg', '-y', '-v', 'error', '-f', 'concat', '-safe', '0',
                    '-i', list_path, '-c', 'copy', out], check=True)
    print(f'video: {out}')
    # contact sheet: 2 cols x ceil(n/2) rows, each 480x270 + label bar
    import math
    rows = math.ceil(len(STRIKES) / 2)
    cw, ch, bar = 480, 270, 34
    sheet = Image.new('RGB', (cw * 2, (ch + bar) * rows), BG)
    d = ImageDraw.Draw(sheet)
    f_lab = ImageFont.truetype(FONT_BIG, 20)
    for i, (sid, kick, title, sub) in enumerate(STRIKES):
        im = Image.open(f'{WORK}/frames/{sid}/contact.jpg').resize((cw, ch))
        x, y = (i % 2) * cw, (i // 2) * (ch + bar)
        sheet.paste(im, (x, y))
        d.text((x + 10, y + ch + 6), f'{kick}: {title}', font=f_lab, fill=FG)
    sheet.save(f'{WORK}/frames/contact_sheet.jpg', quality=92)
    print(f'contact sheet: {WORK}/frames/contact_sheet.jpg')
    # probe the final video
    r = subprocess.run(['ffprobe', '-v', 'error', '-show_entries',
                        'format=duration,size', '-of', 'csv=p=0', out],
                       capture_output=True, text=True, check=True)
    print(f'final: {r.stdout.strip()}')
    return out


if __name__ == '__main__':
    main()
