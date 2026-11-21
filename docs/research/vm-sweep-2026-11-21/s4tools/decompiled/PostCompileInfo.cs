using System;
using CoreNet.Objects;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.Networking;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x2000074")]
public class PostCompileInfo : NetObject
{
	[Cpp2IlInjected.Token(Token = "0x4000184")]
	public static readonly string FILE_NAME;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x4000185")]
	[SerializeField]
	public string _gitBranch;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000186")]
	[SerializeField]
	public string _gitHash;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000187")]
	[SerializeField]
	public string _buildDate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000188")]
	[SerializeField]
	public double _netVersion;

	[Cpp2IlInjected.Token(Token = "0x4000189")]
	public static PostCompileInfo _instance;

	[Cpp2IlInjected.Token(Token = "0x17000028")]
	public static string GitBranch
	{
		[Cpp2IlInjected.Token(Token = "0x6000233")]
		[Cpp2IlInjected.Address(RVA = "0x3DC360", Offset = "0x3DB360", VA = "0x1803DC360")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000029")]
	public static string GitHash
	{
		[Cpp2IlInjected.Token(Token = "0x6000234")]
		[Cpp2IlInjected.Address(RVA = "0x3DC3C0", Offset = "0x3DB3C0", VA = "0x1803DC3C0")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700002A")]
	public static string BuildDate
	{
		[Cpp2IlInjected.Token(Token = "0x6000235")]
		[Cpp2IlInjected.Address(RVA = "0x3DC420", Offset = "0x3DB420", VA = "0x1803DC420")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700002B")]
	public static double NetVersion
	{
		[Cpp2IlInjected.Token(Token = "0x6000236")]
		[Cpp2IlInjected.Address(RVA = "0x3DC480", Offset = "0x3DB480", VA = "0x1803DC480")]
		get
		{
			return default(double);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000237")]
	[Cpp2IlInjected.Address(RVA = "0x3DC4F0", Offset = "0x3DB4F0", VA = "0x1803DC4F0")]
	public void Set(string branch, string hash, string date, double netversion)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000238")]
	[Cpp2IlInjected.Address(RVA = "0x3DC510", Offset = "0x3DB510", VA = "0x1803DC510")]
	[RuntimeInitializeOnLoadMethod]
	private static void Init()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000239")]
	[Cpp2IlInjected.Address(RVA = "0x3DC750", Offset = "0x3DB750", VA = "0x1803DC750")]
	public bool Equals(PostCompileInfo compileInfo, bool ignoreDate)
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x600023A")]
	[Cpp2IlInjected.Address(RVA = "0x3DC880", Offset = "0x3DB880", VA = "0x1803DC880", Slot = "6")]
	public override string ToString()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600023B")]
	[Cpp2IlInjected.Address(RVA = "0x3DCB30", Offset = "0x3DBB30", VA = "0x1803DCB30", Slot = "5")]
	public override void Serialize(NetworkWriter writer)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600023C")]
	[Cpp2IlInjected.Address(RVA = "0x3DCBA0", Offset = "0x3DBBA0", VA = "0x1803DCBA0", Slot = "4")]
	public override void Deserialize(NetworkReader reader)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600023D")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public PostCompileInfo()
	{
	}
}
