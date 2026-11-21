# Wrestlers in BOTH VPW2 and King of Colosseum II — 47 shared

VPW2 (2000, N64) has 98 real wrestlers. KoC2 (2004, PS2) has 363. **47 appear in both** — nearly half of VPW2's roster.

Counted 2026-11-20 from the games' own data: VPW2's roster taken straight from the ROM's name file (file 0x006C, Beta 3 English), matched against KoC2's 363-name roster by Japanese name + romanized name, with machine-romanization errors corrected by hand (Taue was listed as "Tagami Mei", Liger as "Jyushin", Otani as "Ohtani", Takahashi as "Takahashi Yoshio").

## The 47

- Jun Akiyama
- Mike Barton
- Masahiro Chono
- Riki Choshu
- El Samurai
- Tatsumi Fujinami
- Masakatsu Funaki
- Gedo
- Jado
- The Gladiator (Mike Awesome)
- Great Muta
- Hiroshi Hase
- Shinya Hashimoto
- Hiro Saito
- Hiroyoshi Tenzan
- Daisuke Ikeda
- Jun Izumida
- Masahito Kakihara
- Koji Kanemoto
- Kendo Kashin
- Toshiaki Kawada
- Kenta Kobashi
- Satoshi Kojima
- Shiro Koshinaka
- Jushin Thunder Liger
- Mitsuharu Misawa
- Keiji Mutoh
- Yuji Nagata
- Manabu Nakanishi
- Scott Norton
- Yoshinari Ogawa
- Takao Omori
- Shinjiro Otani
- Kensuke Sasaki
- Kentaro Shiga
- Minoru Suzuki
- Masato Tanaka
- Minoru Tanaka
- Yoshiki Takahashi
- Akira Taue
- Tatsuhito Takaiwa
- Yoshihiro Takayama
- Taiyo Kea (Maunakea Mossman in VPW2)
- Genichiro Tenryu
- Kiyoshi Tamura
- Kazuo Yamazaki
- Tadao Yasuda

## Who's NOT shared (the other 51 in VPW2)

Mostly legends who had died or retired by 2004 (Giant Baba, Jumbo Tsuruta, Stan Hansen, Bruiser Brody, Terry Gordy, Andre the Giant), gaijin who'd moved on (Vader, Johnny Ace, Steve Williams), and guys from promotions KoC2 doesn't cover — MMA (Maeda, Takada, Sakuraba, Rutten), lucha/Toryumon (Ultimo Dragon, Dr. Wagner Jr., Dragon Kid), FMW/Michinoku Pro (Onita, Sasuke, Shinzaki, Hayabusa). Tiger Mask, Antonio Inoki, and Naoya Ogawa are also VPW2-only.

## Note for the Bannon lanes

The VPW2 roster files in `bannon-verify-and-complete` (`moves-m1/.../vpw2_roster.json`, `naming-n1/.../vpw2_roster.json`, `model-coverage/work/vpw2_roster.json`) are WRONG for slots 11+ — they list fictional nobodies where the ROM has the NJPW stars (Chono is slot 39, Tenzan 40, Hashimoto 26). The ROM's own file 0x006C is authoritative and matches the hidden25 slot mapping exactly. Any work built on those roster files should be re-checked against 006C.
