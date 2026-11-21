// Minimal headless harness around AnimIT's K26 decoder (MIT, isMrSUL/AnimIT).
// Modes:
//   --clipbankcheck <in.clips> <out.json>   decode every entry, check finite samples
//   --decodeclip <in.clip> <out.json>       decode one single-entry .clip payload
//   --decodebank <in.clips> <outdir>        decode every entry to <hash16>.json + manifest.json
using System;
using System.Collections.Generic;
using System.IO;
using System.Linq;
using System.Text.Json;
using AnimIT.Core.K26;

internal static class Program
{
    private static int Main(string[] args)
    {
        if (args.Length == 3 && args[0] == "--clipbankcheck") return ClipBridge.CheckBank(args[1], args[2]);
        if (args.Length == 3 && args[0] == "--decodeclip") return ClipBridge.Run(args[1], args[2]);
        if (args.Length == 3 && args[0] == "--decodebank") return DecodeBank(args[1], args[2], null);
        if (args.Length == 4 && args[0] == "--decodebank-select") return DecodeBank(args[1], args[2],
            args[3].Split(',').Select(s => int.Parse(s.Trim())).ToHashSet());
        Console.Error.WriteLine("Usage: K26Decode --clipbankcheck|--decodeclip|--decodebank <input> <output> [--decodebank-select <input> <output> <motionIds>]");
        return 2;
    }

    private static int DecodeBank(string input, string outDir, HashSet<int>? onlyMotions)
    {
        try
        {
            var bank = ClipBank.Load(input);
            Directory.CreateDirectory(outDir);
            var manifest = new List<object>();
            int skipped = 0;
            foreach (var entry in bank.Entries)
            {
                if (onlyMotions is not null && !onlyMotions.Contains(entry.AnimationId)) { skipped++; continue; }
                var decoded = ClipDecoder.Decode(entry);
                bool finite = true;
                foreach (var track in decoded.Tracks)
                    foreach (var s in track.Samples)
                        if (!float.IsFinite(s.TranslationX) || !float.IsFinite(s.TranslationY) || !float.IsFinite(s.TranslationZ)
                            || !float.IsFinite(s.RotationX) || !float.IsFinite(s.RotationY) || !float.IsFinite(s.RotationZ))
                            finite = false;
                var bones = decoded.Tracks.Select(track => new
                {
                    hash = track.HashHex,
                    t = track.Samples.Select(s => new[] { s.TranslationX, s.TranslationY, s.TranslationZ }).ToArray(),
                    q = track.Samples.Select(s => Quaternion(s.RotationX, s.RotationY, s.RotationZ)).ToArray(),
                }).ToArray();
                var doc = new
                {
                    ok = true,
                    clip_hash = entry.HashHex,
                    motion_id = entry.AnimationId,
                    frames = decoded.SampleCount,
                    fps = decoded.FrameRate,
                    duration_s = decoded.SampleCount / (decoded.FrameRate <= 0 ? 60 : decoded.FrameRate),
                    tracks = decoded.Tracks.Count,
                    reduced = decoded.IsReduced,
                    used_bits = decoded.UsedBitCount,
                    finite,
                    bones,
                };
                string name = entry.HashHex + ".json";
                File.WriteAllText(Path.Combine(outDir, name), JsonSerializer.Serialize(doc));
                manifest.Add(new
                {
                    clip_hash = entry.HashHex,
                    motion_id = entry.AnimationId,
                    frames = decoded.SampleCount,
                    fps = decoded.FrameRate,
                    tracks = decoded.Tracks.Count,
                    reduced = decoded.IsReduced,
                    finite,
                    file = name,
                });
            }
            File.WriteAllText(Path.Combine(outDir, "manifest.json"), JsonSerializer.Serialize(new
            {
                ok = true,
                source = Path.GetFileName(input),
                entries = bank.Entries.Count,
                decoded = manifest.Count,
                skipped,
                clips = manifest,
            }, new JsonSerializerOptions { WriteIndented = true }));
            Console.WriteLine($"decoded {manifest.Count} entries ({skipped} skipped) from {input} -> {outDir}");
            return 0;
        }
        catch (Exception e)
        {
            Console.Error.WriteLine("decodebank failed: " + e);
            return 1;
        }
    }

    // The source stores the logarithm of a unit quaternion (half-angle vector).
    // Same conversion as AnimIT's ClipBridge.
    private static double[] Quaternion(double x, double y, double z)
    {
        double n = Math.Sqrt(x * x + y * y + z * z);
        double factor = n < 1e-10 ? 1 : Math.Sin(n) / n;
        return new[] { Math.Cos(n), x * factor, y * factor, z * factor };
    }
}
