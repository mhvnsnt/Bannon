using System;
using System.Runtime.InteropServices;
using Cpp2IlInjected;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x200012C")]
public class GameModeOption
{
	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x200012D")]
	public class BoolOption
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40004BB")]
		public bool Value;

		[Cpp2IlInjected.FieldOffset(Offset = "0x11")]
		[Cpp2IlInjected.Token(Token = "0x40004BC")]
		public bool UseOverride;

		[Cpp2IlInjected.FieldOffset(Offset = "0x12")]
		[Cpp2IlInjected.Token(Token = "0x40004BD")]
		public bool OverrideWhen;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40004BE")]
		public string OverrideOptionName;

		[Cpp2IlInjected.Token(Token = "0x6000626")]
		[Cpp2IlInjected.Address(RVA = "0x6ABF70", Offset = "0x6AAF70", VA = "0x1806ABF70")]
		public BoolOption(bool value, bool useOverride = false, bool overrideWhen = false, [Optional] string overrideOptionName)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000627")]
		[Cpp2IlInjected.Address(RVA = "0x6ABF90", Offset = "0x6AAF90", VA = "0x1806ABF90")]
		public bool Override()
		{
			return default(bool);
		}
	}

	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x200012E")]
	public class IntOption
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40004BF")]
		public int Value;

		[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
		[Cpp2IlInjected.Token(Token = "0x40004C0")]
		public bool UseMinMax;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40004C1")]
		public int MinValue;

		[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
		[Cpp2IlInjected.Token(Token = "0x40004C2")]
		public int MaxValue;

		[Cpp2IlInjected.Token(Token = "0x6000628")]
		[Cpp2IlInjected.Address(RVA = "0x6ABFA0", Offset = "0x6AAFA0", VA = "0x1806ABFA0")]
		public IntOption(int value, bool useMinMax = false, int minValue = -1, int maxValue = -1)
		{
		}
	}

	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x200012F")]
	public class FloatOption
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40004C3")]
		public float Value;

		[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
		[Cpp2IlInjected.Token(Token = "0x40004C4")]
		public bool UseMinMax;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40004C5")]
		public float MinValue;

		[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
		[Cpp2IlInjected.Token(Token = "0x40004C6")]
		public float MaxValue;

		[Cpp2IlInjected.Token(Token = "0x6000629")]
		[Cpp2IlInjected.Address(RVA = "0x6ABFC0", Offset = "0x6AAFC0", VA = "0x1806ABFC0")]
		public FloatOption(float value, bool useMinMax = false, float minValue = -1f, float maxValue = -1f)
		{
		}
	}

	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x2000130")]
	public class StringChoiceOption
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40004C7")]
		public int SelectedValueIndex;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40004C8")]
		public string[] ValueArray;

		[Cpp2IlInjected.Token(Token = "0x600062A")]
		[Cpp2IlInjected.Address(RVA = "0x6ABFE0", Offset = "0x6AAFE0", VA = "0x1806ABFE0")]
		public StringChoiceOption(string[] valueArray, int selectedValueIndex = -1)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600062B")]
		[Cpp2IlInjected.Address(RVA = "0x6ABFF0", Offset = "0x6AAFF0", VA = "0x1806ABFF0")]
		public string MoveNext()
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x600062C")]
		[Cpp2IlInjected.Address(RVA = "0x6AC030", Offset = "0x6AB030", VA = "0x1806AC030")]
		public string MovePrevious()
		{
			return null;
		}
	}

	[Serializable]
	[Cpp2IlInjected.Token(Token = "0x2000131")]
	public class LevelsOption
	{
		[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
		[Cpp2IlInjected.Token(Token = "0x40004C9")]
		public bool _init;

		[Cpp2IlInjected.FieldOffset(Offset = "0x14")]
		[Cpp2IlInjected.Token(Token = "0x40004CA")]
		public int SelectedValueIndex;

		[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
		[Cpp2IlInjected.Token(Token = "0x40004CB")]
		public LevelData[] ValueArray;

		[Cpp2IlInjected.Token(Token = "0x17000097")]
		public bool Init
		{
			[Cpp2IlInjected.Token(Token = "0x600062D")]
			[Cpp2IlInjected.Address(RVA = "0x493B40", Offset = "0x492B40", VA = "0x180493B40")]
			get
			{
				return default(bool);
			}
		}

		[Cpp2IlInjected.Token(Token = "0x600062E")]
		[Cpp2IlInjected.Address(RVA = "0x6AC080", Offset = "0x6AB080", VA = "0x1806AC080")]
		public LevelsOption(LevelData[] valueArray, int selectedValueIndex = -1)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x600062F")]
		[Cpp2IlInjected.Address(RVA = "0x6AC090", Offset = "0x6AB090", VA = "0x1806AC090")]
		public void GetLevels(string GameModeID, bool includeUnFinished = false)
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000630")]
		[Cpp2IlInjected.Address(RVA = "0x6AC370", Offset = "0x6AB370", VA = "0x1806AC370")]
		public LevelData MoveNextLevel()
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x6000631")]
		[Cpp2IlInjected.Address(RVA = "0x6AC400", Offset = "0x6AB400", VA = "0x1806AC400")]
		public string MoveNextLevelName()
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x6000632")]
		[Cpp2IlInjected.Address(RVA = "0x6AC490", Offset = "0x6AB490", VA = "0x1806AC490")]
		public LevelData MovePreviousLevel()
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x6000633")]
		[Cpp2IlInjected.Address(RVA = "0x6AC520", Offset = "0x6AB520", VA = "0x1806AC520")]
		public LevelData Random()
		{
			return null;
		}

		[Cpp2IlInjected.Token(Token = "0x6000634")]
		[Cpp2IlInjected.Address(RVA = "0x6AC5F0", Offset = "0x6AB5F0", VA = "0x1806AC5F0")]
		public void RandomizeStartIndex()
		{
		}

		[Cpp2IlInjected.Token(Token = "0x6000635")]
		[Cpp2IlInjected.Address(RVA = "0x3E6970", Offset = "0x3E5970", VA = "0x1803E6970")]
		public int GetNumLevels()
		{
			return default(int);
		}
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x40004B4")]
	public string OptionName;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40004B5")]
	public readonly GameModeOptionType _gameModeOptionType;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40004B6")]
	public BoolOption Bool;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40004B7")]
	public IntOption Int;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40004B8")]
	public FloatOption Float;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40004B9")]
	public StringChoiceOption StringChoice;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40004BA")]
	public LevelsOption Levels;

	[Cpp2IlInjected.Token(Token = "0x17000096")]
	public GameModeOptionType GameModeOptionType
	{
		[Cpp2IlInjected.Token(Token = "0x6000620")]
		[Cpp2IlInjected.Address(RVA = "0x3C0460", Offset = "0x3BF460", VA = "0x1803C0460")]
		get
		{
			return default(GameModeOptionType);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000621")]
	[Cpp2IlInjected.Address(RVA = "0x6ABCA0", Offset = "0x6AACA0", VA = "0x1806ABCA0")]
	public GameModeOption(string optionName, bool value, bool useOverride = false, bool overrideWhen = false, [Optional] string overrideOptionName)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000622")]
	[Cpp2IlInjected.Address(RVA = "0x6ABD40", Offset = "0x6AAD40", VA = "0x1806ABD40")]
	public GameModeOption(string optionName, int value, bool useMinMax = false, int minValue = -1, int maxValue = -1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000623")]
	[Cpp2IlInjected.Address(RVA = "0x6ABDD0", Offset = "0x6AADD0", VA = "0x1806ABDD0")]
	public GameModeOption(string optionName, float value, bool useMinMax = false, float minValue = -1f, float maxValue = -1f)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000624")]
	[Cpp2IlInjected.Address(RVA = "0x6ABE70", Offset = "0x6AAE70", VA = "0x1806ABE70")]
	public GameModeOption(string optionName, string[] valueArray, int selectedValueIndex = -1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000625")]
	[Cpp2IlInjected.Address(RVA = "0x6ABEF0", Offset = "0x6AAEF0", VA = "0x1806ABEF0")]
	public GameModeOption(string optionName, LevelData[] valueArray, int selectedValueIndex = -1)
	{
	}
}
