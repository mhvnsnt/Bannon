using System;
using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.Core.Loading;

[Cpp2IlInjected.Token(Token = "0x20007B7")]
public class LoadingScreenArchive : ScriptableObject, ISerializationCallbackReceiver
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20007B8")]
	public class MapImageLinker
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002749")]
		public Texture[] basicImage;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400274A")]
		public SortedDictionary<string, Texture[]> modeSpecial;

		[Cpp2IlInjected.Token(Token = "0x6002F43")]
		[Cpp2IlInjected.Address(RVA = "0x6C1F10", Offset = "0x6C0F10", VA = "0x1806C1F10")]
		public Texture GetRandomImage(string gamemode)
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x6002F44")]
		[Cpp2IlInjected.Address(RVA = "0x6C20B0", Offset = "0x6C10B0", VA = "0x1806C20B0")]
		public MapImageLinker()
		{
		}
	}

	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20007B9")]
	public class Hint
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400274B")]
		public int probablility;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400274C")]
		public string key;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400274D")]
		public Texture mainImage;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400274E")]
		public LoadScreenLayoutManager layoutStyle;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x400274F")]
		public string[] textKeys;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x4002750")]
		public Texture[] images;

		[Cpp2IlInjected.Token(Token = "0x6002F45")]
		[Cpp2IlInjected.Address(RVA = "0x6C2130", Offset = "0x6C1130", VA = "0x1806C2130")]
		public Hint()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002F46")]
		[Cpp2IlInjected.Address(RVA = "0x6C2190", Offset = "0x6C1190", VA = "0x1806C2190")]
		public Hint(Hint copy)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002F47")]
		[Cpp2IlInjected.Address(RVA = "0x6C21F0", Offset = "0x6C11F0", VA = "0x1806C21F0")]
		public void Copy(Hint copy)
		{
		}
	}

	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20007BA")]
	public class HintLinker
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002751")]
		private int _probablility;

		[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
		[Cpp2IlInjected.Token(Token = "0x4002752")]
		private int _totalProbablilities;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002753")]
		public List<Hint> hints;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4002754")]
		public List<Hint> vrhints;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4002755")]
		public List<Hint> nonevrhints;

		[Cpp2IlInjected.Token(Token = "0x170004B9")]
		public int Probablility
		{
			[Cpp2IlInjected.Token(Token = "0x6002F48")]
			[Cpp2IlInjected.Address(RVA = "0x6C24C0", Offset = "0x6C14C0", VA = "0x1806C24C0")]
			get
			{
				return default(int);
			}
			[Cpp2IlInjected.Token(Token = "0x6002F49")]
			[Cpp2IlInjected.Address(RVA = "0x3862D0", Offset = "0x3852D0", VA = "0x1803862D0")]
			set
			{
			}
		}

		[Cpp2IlInjected.Token(Token = "0x170004BA")]
		public int TotalProbablilities
		{
			[Cpp2IlInjected.Token(Token = "0x6002F4A")]
			[Cpp2IlInjected.Address(RVA = "0x6C2510", Offset = "0x6C1510", VA = "0x1806C2510")]
			get
			{
				return default(int);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x6002F4B")]
		[Cpp2IlInjected.Address(RVA = "0x6C2680", Offset = "0x6C1680", VA = "0x1806C2680")]
		public void ResetTotalProbablilities()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6002F4C")]
		[Cpp2IlInjected.Address(RVA = "0x6C2690", Offset = "0x6C1690", VA = "0x1806C2690")]
		public Hint GetRandomHint()
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x6002F4D")]
		[Cpp2IlInjected.Address(RVA = "0x6C2900", Offset = "0x6C1900", VA = "0x1806C2900")]
		public HintLinker()
		{
		}
	}

	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20007BB")]
	public class HintArchive
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x4002756")]
		public HintLinker hints;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x4002757")]
		public SortedDictionary<string, HintLinker> gameModeHints;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x4002758")]
		public SortedDictionary<string, HintLinker> mapHints;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x4002759")]
		public HintLinker[] platform;

		[Cpp2IlInjected.Token(Token = "0x6002F4E")]
		[Cpp2IlInjected.Address(RVA = "0x6C29D0", Offset = "0x6C19D0", VA = "0x1806C29D0")]
		public Hint GetHint(string level, string gameMode)
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x6002F4F")]
		[Cpp2IlInjected.Address(RVA = "0x6C2EA0", Offset = "0x6C1EA0", VA = "0x1806C2EA0")]
		public HintArchive()
		{
		}
	}

	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x20007BC")]
	private class ManuallySerializedData
	{
		[Serializable]
		[Cpp2IlInjected.Token(Token = "0x20007BD")]
		public class ImageCarrier
		{
			[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
			[Cpp2IlInjected.Token(Token = "0x4002762")]
			public string key;

			[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
			[Cpp2IlInjected.Token(Token = "0x4002763")]
			public Texture[] value;

			[Cpp2IlInjected.Token(Token = "0x6002F51")]
			[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
			public ImageCarrier()
			{
			}
		}

		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x400275A")]
		public string[] mapDictionaryKeys;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x400275B")]
		public MapImageLinker[] mapDictionaryData;

		[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
		[Cpp2IlInjected.Token(Token = "0x400275C")]
		public int[] mapmodecounter;

		[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
		[Cpp2IlInjected.Token(Token = "0x400275D")]
		public ImageCarrier[] mapmodeDictionaryData;

		[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
		[Cpp2IlInjected.Token(Token = "0x400275E")]
		public string[] hintmodeDictionaryKeys;

		[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
		[Cpp2IlInjected.Token(Token = "0x400275F")]
		public HintLinker[] hintmodeDictionaryData;

		[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
		[Cpp2IlInjected.Token(Token = "0x4002760")]
		public string[] hintmapDictionaryKeys;

		[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
		[Cpp2IlInjected.Token(Token = "0x4002761")]
		public HintLinker[] hintmapDictionaryData;

		[Cpp2IlInjected.Token(Token = "0x6002F50")]
		[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
		public ManuallySerializedData()
		{
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002744")]
	public SortedDictionary<string, MapImageLinker> mapUniqueBackgrounds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002745")]
	[SerializeField]
	public Texture[] fallbackBackgrounds;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4002746")]
	public Color[] fallbackBackgroundColours;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002747")]
	[SerializeField]
	public HintArchive hintArchive;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x4002748")]
	[SerializeField]
	[HideInInspector]
	private ManuallySerializedData _derializedData;

	[Cpp2IlInjected.Token(Token = "0x6002F40")]
	[Cpp2IlInjected.Address(RVA = "0x6C00E0", Offset = "0x6BF0E0", VA = "0x1806C00E0", Slot = "4")]
	public void OnBeforeSerialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F41")]
	[Cpp2IlInjected.Address(RVA = "0x6C17F0", Offset = "0x6C07F0", VA = "0x1806C17F0", Slot = "5")]
	public void OnAfterDeserialize()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002F42")]
	[Cpp2IlInjected.Address(RVA = "0x6C1D90", Offset = "0x6C0D90", VA = "0x1806C1D90")]
	public LoadingScreenArchive()
	{
	}
}
