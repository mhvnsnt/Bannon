using System.Collections.Generic;
using Cpp2IlInjected;

namespace Costumes;

[Cpp2IlInjected.Token(Token = "0x20004DC")]
public class CostumeSaveDatabase
{
	[Cpp2IlInjected.Token(Token = "0x400195B")]
	public static readonly int MAX_SAVES;

	[Cpp2IlInjected.Token(Token = "0x400195C")]
	public static readonly int MAX_CLOUD_SAVES;

	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400195D")]
	public List<string> RecycledCloudIDs;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400195E")]
	public List<CostumeSaveEntry> CostumeSaveList;

	[Cpp2IlInjected.Token(Token = "0x6001B6D")]
	[Cpp2IlInjected.Address(RVA = "0x4FEC20", Offset = "0x4FDC20", VA = "0x1804FEC20")]
	public CostumeSaveDatabase()
	{
	}
}
