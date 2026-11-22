using System.Collections.Generic;
using Cpp2IlInjected;
using GB.Networking.Objects;
using UnityEngine;
using UnityEngine.UI;

namespace GB.Core.UI;

[Cpp2IlInjected.Token(Token = "0x20007A3")]
public class CoinboardEntry : BoardEntry
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40026DE")]
	[SerializeField]
	private RectTransform HeadSection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40026DF")]
	[SerializeField]
	private RectTransform ScoreSection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40026E0")]
	[SerializeField]
	private GameObject BeastHeadRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40026E1")]
	[SerializeField]
	private GameObject ScoreRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40026E2")]
	private List<RawImage> _headObjects;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40026E3")]
	private List<RawImage> _ScoreObjects;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x40026E4")]
	private Color filledScoreColour;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x40026E5")]
	private int previousScore;

	[Cpp2IlInjected.Token(Token = "0x6002EB2")]
	[Cpp2IlInjected.Address(RVA = "0x694690", Offset = "0x693690", VA = "0x180694690", Slot = "4")]
	public override void Initialise(int connId, int contId)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EB3")]
	[Cpp2IlInjected.Address(RVA = "0x6946A0", Offset = "0x6936A0", VA = "0x1806946A0", Slot = "5")]
	public override void UpdateUI(NetBeast beast, NetPlatform platform, bool forceImageReload = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EB4")]
	[Cpp2IlInjected.Address(RVA = "0x6947F0", Offset = "0x6937F0", VA = "0x1806947F0")]
	private void SpawnNewEntry(NetBeast beast, NetPlatform platform)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EB5")]
	[Cpp2IlInjected.Address(RVA = "0x694920", Offset = "0x693920", VA = "0x180694920")]
	private void UpdateExistingEntry(NetBeast beast, NetPlatform platform)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EB6")]
	[Cpp2IlInjected.Address(RVA = "0x694E30", Offset = "0x693E30", VA = "0x180694E30")]
	private void FlushPreviousSprites()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EB7")]
	[Cpp2IlInjected.Address(RVA = "0x695180", Offset = "0x694180", VA = "0x180695180")]
	private void AddBeastHead(NetBeast beast, bool spectating)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EB8")]
	[Cpp2IlInjected.Address(RVA = "0x6957E0", Offset = "0x6947E0", VA = "0x1806957E0")]
	private void AddScoreCounter(bool spectating)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002EB9")]
	[Cpp2IlInjected.Address(RVA = "0x695CA0", Offset = "0x694CA0", VA = "0x180695CA0")]
	public CoinboardEntry()
	{
	}
}
